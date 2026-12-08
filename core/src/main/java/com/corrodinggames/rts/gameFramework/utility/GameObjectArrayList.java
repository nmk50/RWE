package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.gameFramework.GameObject;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.*;

/**
 * 存放 {@link GameObject} 的数组列表。
 *
 * <p>它是渲染与逻辑热路径上的专用容器：暴露底层数组、容量增长规则，并提供
 * 只重置计数、不清理数组的快速清空方法，避免每帧重复分配和遍历。
 *
 * <p>{@link #name} 只用于迭代器抛出并发修改异常时定位是哪一个列表。
 */
public final class GameObjectArrayList extends AbstractList<GameObject>
        implements Serializable, Cloneable, RandomAccess {

    /** 空表共享的底层数组。 */
    public static final GameObject[] EMPTY = new GameObject[0];

    /** 当前元素数量，同时也是下一个可写入位置。 */
    int size;

    /** 元素存储；容量可能大于 {@link #size}，尾部空槽为 {@code null}。 */
    transient GameObject[] elements = EMPTY;

    /** 列表名称，仅用于迭代器的诊断信息。 */
    String name;

    /** 读取 {@code modCount}，供迭代器做 fail-fast 检查。 */
    static int modCountOf(GameObjectArrayList list) {
        return list.modCount;
    }

    /** 递增并返回 {@code modCount}。 */
    static int incrementModCount(GameObjectArrayList list) {
        int modCount = list.modCount + 1;
        list.modCount = modCount;
        return modCount;
    }

    /** 以指定名称创建空列表。 */
    public GameObjectArrayList(String name) {
        this.name = name;
    }

    /** 直接返回底层数组；调用方只能读取前 {@link #size} 个元素。 */
    public GameObject[] backingArray() {
        return this.elements;
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean add(GameObject gameObject) {
        GameObject[] array = this.elements;
        int count = this.size;
        if (count == array.length) {
            GameObject[] grown = new GameObject[count + (count < 6 ? 12 : count >> 1)];
            System.arraycopy(array, 0, grown, 0, count);
            array = grown;
            this.elements = grown;
        }
        array[count] = gameObject;
        this.size = count + 1;
        this.modCount++;
        return true;
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(int index, GameObject gameObject) {
        GameObject[] array = this.elements;
        int count = this.size;
        if (index > count || index < 0) {
            indexOutOfBounds(index, count);
        }
        if (count < array.length) {
            System.arraycopy(array, index, array, index + 1, count - index);
        } else {
            GameObject[] grown = new GameObject[capacityFor(count)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + 1, count - index);
            array = grown;
            this.elements = grown;
        }
        array[index] = gameObject;
        this.size = count + 1;
        this.modCount++;
    }

    /** 计算扩容后的容量：小表一次多加 12 个槽位，大表按 1.5 倍增长。 */
    private static int capacityFor(int currentSize) {
        return currentSize + (currentSize < 6 ? 12 : currentSize >> 1);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean addAll(Collection collection) {
        GameObject[] added = (GameObject[]) collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        GameObject[] array = this.elements;
        int count = this.size;
        int newSize = count + addedCount;
        if (newSize > array.length) {
            GameObject[] grown = new GameObject[capacityFor(newSize - 1)];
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
        GameObject[] added = (GameObject[]) collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        GameObject[] array = this.elements;
        int newSize = count + addedCount;
        if (newSize <= array.length) {
            System.arraycopy(array, index, array, index + addedCount, count - index);
        } else {
            GameObject[] grown = new GameObject[capacityFor(newSize - 1)];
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

    /**
     * 只把元素计数清零，不清理底层数组中的引用。
     *
     * <p>用于每帧重建的缓冲区：保留旧引用可以避免写屏障与额外的空指针存储，
     * 但数组仍持有对象，调用方应确保这些对象本身会被复用或不再需要释放。
     */
    public void clearFast() {
        if (this.size != 0) {
            this.size = 0;
            this.modCount++;
        }
    }

    @Override
    public Object clone() {
        try {
            GameObjectArrayList copy = (GameObjectArrayList) super.clone();
            copy.elements = (GameObject[]) this.elements.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override // java.util.AbstractList, java.util.List
    public GameObject get(int index) {
        if (index >= this.size) {
            indexOutOfBounds(index, this.size);
        }
        return this.elements[index];
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public int size() {
        return this.size;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean isEmpty() {
        return this.size == 0;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean contains(Object target) {
        GameObject[] array = this.elements;
        int count = this.size;
        if (target != null) {
            for (int i = 0; i < count; i++) {
                if (target.equals(array[i])) {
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
    public int indexOf(Object target) {
        GameObject[] array = this.elements;
        int count = this.size;
        if (target != null) {
            for (int i = 0; i < count; i++) {
                if (target.equals(array[i])) {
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
    public int lastIndexOf(Object target) {
        GameObject[] array = this.elements;
        if (target != null) {
            for (int i = this.size - 1; i >= 0; i--) {
                if (target.equals(array[i])) {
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
    public GameObject remove(int index) {
        GameObject[] array = this.elements;
        int count = this.size;
        if (index >= count) {
            indexOutOfBounds(index, count);
        }
        GameObject removed = array[index];
        int newSize = count - 1;
        System.arraycopy(array, index + 1, array, index, newSize - index);
        array[newSize] = null;
        this.size = newSize;
        this.modCount++;
        return removed;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean remove(Object target) {
        GameObject[] array = this.elements;
        int count = this.size;
        if (target != null) {
            for (int i = 0; i < count; i++) {
                if (target.equals(array[i])) {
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
        GameObject[] array = this.elements;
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
    public GameObject set(int index, GameObject gameObject) {
        GameObject[] array = this.elements;
        if (index >= this.size) {
            indexOutOfBounds(index, this.size);
        }
        GameObject previous = array[index];
        array[index] = gameObject;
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
        return new GameObjectArrayListIterator(this);
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public int hashCode() {
        GameObject[] array = this.elements;
        int hash = 1;
        int count = this.size;
        for (int i = 0; i < count; i++) {
            GameObject gameObject = array[i];
            hash = (31 * hash) + (gameObject == null ? 0 : gameObject.hashCode());
        }
        return hash;
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof List)) {
            return false;
        }
        List list = (List) other;
        int count = this.size;
        if (list.size() != count) {
            return false;
        }
        GameObject[] array = this.elements;
        if (list instanceof RandomAccess) {
            for (int i = 0; i < count; i++) {
                GameObject gameObject = array[i];
                Object otherValue = list.get(i);
                if (gameObject == null) {
                    if (otherValue != null) {
                        return false;
                    }
                } else if (!gameObject.equals(otherValue)) {
                    return false;
                }
            }
            return true;
        }
        Iterator iterator = list.iterator();
        for (int i = 0; i < count; i++) {
            GameObject gameObject = array[i];
            Object otherValue = iterator.next();
            if (gameObject == null) {
                if (otherValue != null) {
                    return false;
                }
            } else if (!gameObject.equals(otherValue)) {
                return false;
            }
        }
        return true;
    }
}
