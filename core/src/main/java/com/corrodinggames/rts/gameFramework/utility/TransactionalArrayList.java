package com.corrodinggames.rts.gameFramework.utility;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.*;

/**
 * 事务式数组列表。
 *
 * <p>遍历期间不直接修改底层数组，而是把增删记录到 {@link #pendingOperations}，
 * 由 {@link #commit()} 统一应用。这样调用方可以在迭代过程中安全地“标记”增删，
 * 避免 {@link java.util.ConcurrentModificationException}，同时把同一帧内的
 * 多次修改合并成一次结构变更。
 *
 * <p>{@link #completedOperations} 保存已经提交过的操作记录对象，供后续复用，
 * 减少热路径上的临时对象分配；待处理操作少于 100 条时才会回收。
 */
public final class TransactionalArrayList<T> extends AbstractList<T>
        implements Serializable, Cloneable, RandomAccess {

    /** 当前元素数量，同时也是下一个可写入位置。 */
    public int size;

    /** 尚未提交的增删操作。 */
    public FastArrayList<ListOperationEntry> pendingOperations = new FastArrayList();

    /** 已提交、可复用的操作记录对象。 */
    public FastArrayList<ListOperationEntry> completedOperations = new FastArrayList();

    /** 元素存储；容量可能大于 {@link #size}。 */
    transient Object[] elements = EmptyArrays.EMPTY_OBJECT;

    /** 读取 {@code modCount}，供迭代器做 fail-fast 检查。 */
    static int modCountOf(TransactionalArrayList list) {
        return list.modCount;
    }

    /** 递增并返回 {@code modCount}。 */
    static int incrementModCount(TransactionalArrayList list) {
        int modCount = list.modCount + 1;
        list.modCount = modCount;
        return modCount;
    }

    /** 排队一次新增；真正写入要等到 {@link #commit()}。 */
    public void queueAdd(Object value) {
        ListOperationEntry entry;
        if (this.completedOperations.size != 0) {
            entry = (ListOperationEntry) this.completedOperations.removeLast();
        } else {
            entry = new ListOperationEntry();
        }
        entry.operation = ListOperation.add;
        entry.value = value;
        this.pendingOperations.add(entry);
    }

    /** 排队一次删除；按对象引用匹配，真正删除要等到 {@link #commit()}。 */
    public void queueRemove(Object value) {
        ListOperationEntry entry;
        if (this.completedOperations.size != 0) {
            entry = (ListOperationEntry) this.completedOperations.removeLast();
        } else {
            entry = new ListOperationEntry();
        }
        entry.operation = ListOperation.remove;
        entry.value = value;
        this.pendingOperations.add(entry);
    }

    /**
     * 按顺序应用所有待处理操作。
     *
     * <p>即使没有待处理操作也会递增一次 {@code modCount}；这是原有行为，
     * 调用方依赖它让活跃迭代器在下一次访问时感知到结构变化。
     */
    public void commit() {
        this.modCount++;
        if (this.pendingOperations.size != 0) {
            for (ListOperationEntry entry : this.pendingOperations) {
                if (entry.operation == ListOperation.add) {
                    Object value = entry.value;
                    if (value == null) {
                        throw new RuntimeException("Trying to insert null into array");
                    }
                    add(value);
                } else if (entry.operation == ListOperation.remove) {
                    remove(entry.value);
                } else {
                    throw new RuntimeException("Unknown operationType:" + entry.operation);
                }
                entry.value = null;
            }
            if (this.pendingOperations.size() < 100) {
                this.completedOperations.addAll(this.pendingOperations);
            }
            this.pendingOperations.clear();
        }
    }

    /** 直接返回底层数组；调用方只能读取前 {@link #size} 个元素。 */
    public Object[] backingArray() {
        return this.elements;
    }

    @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean add(Object value) {
        Object[] array = this.elements;
        int count = this.size;
        if (count == array.length) {
            Object[] grown = new Object[count + (count < 6 ? 12 : count >> 1)];
            System.arraycopy(array, 0, grown, 0, count);
            array = grown;
            this.elements = grown;
        }
        array[count] = value;
        this.size = count + 1;
        this.modCount++;
        return true;
    }

    @Override // java.util.AbstractList, java.util.List
    public void add(int index, Object value) {
        Object[] array = this.elements;
        int count = this.size;
        if (index > count || index < 0) {
            indexOutOfBounds(index, count);
        }
        if (count < array.length) {
            System.arraycopy(array, index, array, index + 1, count - index);
        } else {
            Object[] grown = new Object[capacityFor(count)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + 1, count - index);
            array = grown;
            this.elements = grown;
        }
        array[index] = value;
        this.size = count + 1;
        this.modCount++;
    }

    /** 计算扩容后的容量：小表一次多加 12 个槽位，大表按 1.5 倍增长。 */
    private static int capacityFor(int currentSize) {
        return currentSize + (currentSize < 6 ? 12 : currentSize >> 1);
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean addAll(Collection collection) {
        Object[] added = collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        Object[] array = this.elements;
        int count = this.size;
        int newSize = count + addedCount;
        if (newSize > array.length) {
            Object[] grown = new Object[capacityFor(newSize - 1)];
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
        Object[] added = collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        Object[] array = this.elements;
        int newSize = count + addedCount;
        if (newSize <= array.length) {
            System.arraycopy(array, index, array, index + addedCount, count - index);
        } else {
            Object[] grown = new Object[capacityFor(newSize - 1)];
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
    public synchronized void clear() {
        this.pendingOperations.clear();
        if (this.size != 0) {
            Arrays.fill(this.elements, 0, this.size, (Object) null);
            this.size = 0;
            this.modCount++;
        }
    }

    @Override
    public Object clone() {
        try {
            TransactionalArrayList copy = (TransactionalArrayList) super.clone();
            copy.elements = (Object[]) this.elements.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override // java.util.AbstractList, java.util.List
    public T get(int index) {
        if (index >= this.size) {
            indexOutOfBounds(index, this.size);
        }
        return (T) this.elements[index];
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
        Object[] array = this.elements;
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
        Object[] array = this.elements;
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
        Object[] array = this.elements;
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
    public T remove(int index) {
        Object[] array = this.elements;
        int count = this.size;
        if (index >= count) {
            indexOutOfBounds(index, count);
        }
        T removed = (T) array[index];
        int newSize = count - 1;
        System.arraycopy(array, index + 1, array, index, newSize - index);
        array[newSize] = null;
        this.size = newSize;
        this.modCount++;
        return removed;
    }

    @Override // java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean remove(Object target) {
        Object[] array = this.elements;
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
        Object[] array = this.elements;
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
    public Object set(int index, Object value) {
        Object[] array = this.elements;
        if (index >= this.size) {
            indexOutOfBounds(index, this.size);
        }
        Object previous = array[index];
        array[index] = value;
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
        return new TransactionalListIterator(this);
    }

    @Override // java.util.AbstractList, java.util.Collection, java.util.List
    public int hashCode() {
        Object[] array = this.elements;
        int hash = 1;
        int count = this.size;
        for (int i = 0; i < count; i++) {
            Object value = array[i];
            hash = (31 * hash) + (value == null ? 0 : value.hashCode());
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
        Object[] array = this.elements;
        if (list instanceof RandomAccess) {
            for (int i = 0; i < count; i++) {
                Object value = array[i];
                Object otherValue = list.get(i);
                if (value == null) {
                    if (otherValue != null) {
                        return false;
                    }
                } else if (!value.equals(otherValue)) {
                    return false;
                }
            }
            return true;
        }
        Iterator iterator = list.iterator();
        for (int i = 0; i < count; i++) {
            Object value = array[i];
            Object otherValue = iterator.next();
            if (value == null) {
                if (otherValue != null) {
                    return false;
                }
            } else if (!value.equals(otherValue)) {
                return false;
            }
        }
        return true;
    }
}
