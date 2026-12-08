package com.corrodinggames.rts.gameFramework.pathfinding;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.*;

/**
 * 路径开放列表专用的数组列表。
 *
 * <p>与 {@link java.util.ArrayList} 相比，它刻意暴露底层数组、容量增长规则，并提供
 * 不递增修改计数的快速写入/弹出方法，供寻路热路径避免迭代器和装箱开销。
 *
 * <p>它仍然实现 {@link RandomAccess} 和 {@link List}，但直接读写 {@link #size}、
 * {@link #elements} 的调用方必须自行保证并发安全。
 */
public final class DirectAccessPathNodeArrayList extends AbstractList<PathOpenListNode>
        implements Serializable, Cloneable, RandomAccess {

    /** 空表共享的底层数组，避免为每个空列表单独分配。 */
    public static final PathOpenListNode[] EMPTY = new PathOpenListNode[0];

    /** 当前元素数量，同时也是下一个可写入位置。 */
    public int size;

    /** 元素存储；容量可能大于 {@link #size}，尾部空槽为 {@code null}。 */
    transient PathOpenListNode[] elements;

    /** 读取 {@code modCount}，供迭代器做 fail-fast 检查。 */
    static int modCountOf(DirectAccessPathNodeArrayList list) {
        return list.modCount;
    }

    /** 递增并返回 {@code modCount}。 */
    static int incrementModCount(DirectAccessPathNodeArrayList list) {
        int modCount = list.modCount + 1;
        list.modCount = modCount;
        return modCount;
    }

    /** 以指定初始容量创建列表；容量为 0 时共享 {@link #EMPTY}。 */
    public DirectAccessPathNodeArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("capacity < 0: " + initialCapacity);
        }
        this.elements = initialCapacity == 0 ? EMPTY : new PathOpenListNode[initialCapacity];
    }

    /** 创建空列表，初始共享 {@link #EMPTY}。 */
    public DirectAccessPathNodeArrayList() {
        this.elements = EMPTY;
    }

    /** 直接返回底层数组；调用方只能读取前 {@link #size} 个元素。 */
    public PathOpenListNode[] backingArray() {
        return this.elements;
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean add(PathOpenListNode node) {
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (count == array.length) {
            PathOpenListNode[] grown = new PathOpenListNode[count + (count < 6 ? 12 : count >> 1)];
            System.arraycopy(array, 0, grown, 0, count);
            array = grown;
            this.elements = grown;
        }
        array[count] = node;
        this.size = count + 1;
        this.modCount++;
        return true;
    }

    /**
     * 追加元素但不递增 {@code modCount}。
     *
     * <p>供对象池在搬运节点时使用；调用方必须保证此刻没有活跃迭代器，
     * 否则迭代器的 fail-fast 检查会被绕过。
     */
    public void addFast(PathOpenListNode node) {
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (count == array.length) {
            PathOpenListNode[] grown = new PathOpenListNode[count + (count < 6 ? 12 : count >> 1)];
            System.arraycopy(array, 0, grown, 0, count);
            array = grown;
            this.elements = grown;
        }
        array[count] = node;
        this.size = count + 1;
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(int index, PathOpenListNode node) {
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (index > count || index < 0) {
            indexOutOfBounds(index, count);
        }
        if (count < array.length) {
            System.arraycopy(array, index, array, index + 1, count - index);
        } else {
            PathOpenListNode[] grown = new PathOpenListNode[capacityFor(count)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + 1, count - index);
            array = grown;
            this.elements = grown;
        }
        array[index] = node;
        this.size = count + 1;
        this.modCount++;
    }

    /**
     * 计算扩容后的容量：小表一次多加 12 个槽位，大表按 1.5 倍增长。
     */
    private static int capacityFor(int currentSize) {
        return currentSize + (currentSize < 6 ? 12 : currentSize >> 1);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean addAll(Collection collection) {
        PathOpenListNode[] added = (PathOpenListNode[]) collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        int newSize = count + addedCount;
        if (newSize > array.length) {
            PathOpenListNode[] grown = new PathOpenListNode[capacityFor(newSize - 1)];
            System.arraycopy(array, 0, grown, 0, count);
            array = grown;
            this.elements = grown;
        }
        System.arraycopy(added, 0, array, count, addedCount);
        this.size = newSize;
        this.modCount++;
        return true;
    }

    @Override // java.util.AbstractList, java.util.List
    public boolean addAll(int index, Collection collection) {
        int count = this.size;
        if (index > count || index < 0) {
            indexOutOfBounds(index, count);
        }
        PathOpenListNode[] added = (PathOpenListNode[]) collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        PathOpenListNode[] array = this.elements;
        int newSize = count + addedCount;
        if (newSize <= array.length) {
            System.arraycopy(array, index, array, index + addedCount, count - index);
        } else {
            PathOpenListNode[] grown = new PathOpenListNode[capacityFor(newSize - 1)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + addedCount, count - index);
            array = grown;
            this.elements = grown;
        }
        System.arraycopy(added, 0, array, index, addedCount);
        this.size = newSize;
        this.modCount++;
        return true;
    }

    /** 构造并抛出带下标的越界异常。 */
    static IndexOutOfBoundsException indexOutOfBounds(int index, int size) {
        throw new IndexOutOfBoundsException("Invalid index " + index + ", size is " + size);
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public void clear() {
        if (this.size != 0) {
            Arrays.fill(this.elements, 0, this.size, (Object) null);
            this.size = 0;
            this.modCount++;
        }
    }

    @Override
    public Object clone() {
        try {
            DirectAccessPathNodeArrayList copy = (DirectAccessPathNodeArrayList) super.clone();
            copy.elements = (PathOpenListNode[]) this.elements.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override // java.util.AbstractList, java.util.List
    public PathOpenListNode get(int index) {
        if (index >= this.size) {
            indexOutOfBounds(index, this.size);
        }
        return this.elements[index];
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final int size() {
        return this.size;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public final boolean isEmpty() {
        return this.size == 0;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean contains(Object obj) {
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (obj != null) {
            for (int i = 0; i < count; i++) {
                if (obj.equals(array[i])) {
                    return true;
                }
            }
            return false;
        }
        for (int i = 0; i < count; i++) {
            if (array[i] == null) {
                return true;
            }
        }
        return false;
    }

    @Override // java.util.AbstractList, java.util.List
    public int indexOf(Object obj) {
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (obj != null) {
            for (int i = 0; i < count; i++) {
                if (obj.equals(array[i])) {
                    return i;
                }
            }
            return -1;
        }
        for (int i = 0; i < count; i++) {
            if (array[i] == null) {
                return i;
            }
        }
        return -1;
    }

    @Override // java.util.AbstractList, java.util.List
    public int lastIndexOf(Object obj) {
        PathOpenListNode[] array = this.elements;
        if (obj != null) {
            for (int i = this.size - 1; i >= 0; i--) {
                if (obj.equals(array[i])) {
                    return i;
                }
            }
            return -1;
        }
        for (int i = this.size - 1; i >= 0; i--) {
            if (array[i] == null) {
                return i;
            }
        }
        return -1;
    }

    @Override // java.util.AbstractList, java.util.List
    public PathOpenListNode remove(int index) {
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (index >= count) {
            indexOutOfBounds(index, count);
        }
        PathOpenListNode removed = array[index];
        int newSize = count - 1;
        System.arraycopy(array, index + 1, array, index, newSize - index);
        array[newSize] = null;
        this.size = newSize;
        this.modCount++;
        return removed;
    }

    /**
     * 移除并返回最后一个元素，但不递增 {@code modCount}。
     *
     * <p>供对象池回收节点时使用；调用方必须保证此刻没有活跃迭代器。
     */
    public PathOpenListNode removeLast() {
        PathOpenListNode[] array = this.elements;
        int last = this.size - 1;
        PathOpenListNode removed = array[last];
        array[last] = null;
        this.size = last;
        return removed;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean remove(Object obj) {
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (obj != null) {
            for (int i = 0; i < count; i++) {
                if (obj.equals(array[i])) {
                    int newSize = count - 1;
                    System.arraycopy(array, i + 1, array, i, newSize - i);
                    array[newSize] = null;
                    this.size = newSize;
                    this.modCount++;
                    return true;
                }
            }
            return false;
        }
        for (int i = 0; i < count; i++) {
            if (array[i] == null) {
                int newSize = count - 1;
                System.arraycopy(array, i + 1, array, i, newSize - i);
                array[newSize] = null;
                this.size = newSize;
                this.modCount++;
                return true;
            }
        }
        return false;
    }

    @Override // java.util.AbstractList
    protected void removeRange(int fromIndex, int toIndex) {
        if (fromIndex == toIndex) {
            return;
        }
        PathOpenListNode[] array = this.elements;
        int count = this.size;
        if (fromIndex >= count) {
            throw new IndexOutOfBoundsException("fromIndex " + fromIndex + " >= size " + this.size);
        }
        if (toIndex > count) {
            throw new IndexOutOfBoundsException("toIndex " + toIndex + " > size " + this.size);
        }
        if (fromIndex > toIndex) {
            throw new IndexOutOfBoundsException("fromIndex " + fromIndex + " > toIndex " + toIndex);
        }
        System.arraycopy(array, toIndex, array, fromIndex, count - toIndex);
        int removedCount = toIndex - fromIndex;
        Arrays.fill(array, count - removedCount, count, (Object) null);
        this.size = count - removedCount;
        this.modCount++;
    }

    @Override // java.util.AbstractList, java.util.List
    public PathOpenListNode set(int index, PathOpenListNode node) {
        PathOpenListNode[] array = this.elements;
        if (index >= this.size) {
            indexOutOfBounds(index, this.size);
        }
        PathOpenListNode previous = array[index];
        array[index] = node;
        return previous;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public Object[] toArray() {
        int count = this.size;
        Object[] copy = new Object[count];
        System.arraycopy(this.elements, 0, copy, 0, count);
        return copy;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public Object[] toArray(Object[] target) {
        int count = this.size;
        if (target.length < count) {
            target = (Object[]) Array.newInstance(target.getClass().getComponentType(), count);
        }
        System.arraycopy(this.elements, 0, target, 0, count);
        if (target.length > count) {
            target[count] = null;
        }
        return target;
    }

    @Override
    public Iterator iterator() {
        return new DirectAccessPathNodeArrayListIterator(this);
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public int hashCode() {
        PathOpenListNode[] array = this.elements;
        int hash = 1;
        int count = this.size;
        for (int i = 0; i < count; i++) {
            PathOpenListNode node = array[i];
            hash = (31 * hash) + (node == null ? 0 : node.hashCode());
        }
        return hash;
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof List)) {
            return false;
        }
        List other = (List) obj;
        int count = this.size;
        if (other.size() != count) {
            return false;
        }
        PathOpenListNode[] array = this.elements;
        if (other instanceof RandomAccess) {
            for (int i = 0; i < count; i++) {
                PathOpenListNode node = array[i];
                Object otherNode = other.get(i);
                if (node == null) {
                    if (otherNode != null) {
                        return false;
                    }
                } else if (!node.equals(otherNode)) {
                    return false;
                }
            }
            return true;
        }
        Iterator iterator = other.iterator();
        for (int i = 0; i < count; i++) {
            PathOpenListNode node = array[i];
            Object otherNode = iterator.next();
            if (node == null) {
                if (otherNode != null) {
                    return false;
                }
            } else if (!node.equals(otherNode)) {
                return false;
            }
        }
        return true;
    }
}
