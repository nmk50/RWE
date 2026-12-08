package com.corrodinggames.rts.gameFramework.utility;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.RandomAccess;

/**
 * 面向游戏循环的高性能动态数组，等价于一个不做同步检查的 {@link java.util.ArrayList}。
 *
 * <p>反编译版本用 {@code a}/{@code b}/{@code c} 表示“取底层数组 / 取元素 / 移除末尾”，
 * 外部调用点非常多。为了保持源码兼容，本类保留这些短名，并补充语义化别名：
 * <ul>
 *   <li>{@link #a()} → {@link #backingArray()}</li>
 *   <li>{@link #a(int)} → {@link #getUnsafe(int)}</li>
 *   <li>{@link #b()} → {@link #removeLast()}</li>
 *   <li>{@link #c()} → {@link #removeLastFast()}</li>
 * </ul>
 *
 * <p>{@link #size} 是公开字段（历史原因），它与 {@link #size()} 返回同一个值。
 * 扩容公式与反编译版本一致，避免底层数组长度变化影响依赖它的代码。
 */
public final class FastArrayList<T> extends AbstractList<T>
        implements Serializable, Cloneable, RandomAccess {

    private static final long serialVersionUID = 1L;

    /** 当前元素数量（同时作为 {@link #size()} 的返回值）。 */
    public int size;

    /** 实际存储；长度是容量，可能大于 {@link #size}。 */
    transient Object[] elements;

    /** 返回当前修改计数（供迭代器 fail-fast 检查）。 */
    static <T> int modCountOf(FastArrayList<T> list) {
        return list.modCount;
    }

    /** 递增修改计数并返回新值。 */
    static <T> int incrementModCount(FastArrayList<T> list) {
        return ++list.modCount;
    }

    public FastArrayList(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("capacity < 0: " + initialCapacity);
        }
        this.elements = initialCapacity == 0 ? EmptyArrays.EMPTY_OBJECT : new Object[initialCapacity];
    }

    public FastArrayList() {
        this.elements = EmptyArrays.EMPTY_OBJECT;
    }

    public FastArrayList(Collection<? extends T> collection) {
        Object[] array = collection.toArray();
        if (array.getClass() != Object[].class) {
            Object[] copy = new Object[array.length];
            System.arraycopy(array, 0, copy, 0, array.length);
            array = copy;
        }
        this.elements = array;
        this.size = array.length;
    }

    /** 返回底层数组；长度是容量，不是元素数量。 */
    public Object[] a() {
        return this.elements;
    }

    /** {@link #a()} 的语义化别名。 */
    public Object[] backingArray() {
        return this.elements;
    }

    @Override
    public boolean add(T value) {
        Object[] array = this.elements;
        int currentSize = this.size;
        if (currentSize == array.length) {
            array = grow(array, currentSize);
            this.elements = array;
        }
        array[currentSize] = value;
        this.size = currentSize + 1;
        this.modCount++;
        return true;
    }

    @Override
    public void add(int index, T value) {
        Object[] array = this.elements;
        int currentSize = this.size;
        if (index > currentSize || index < 0) {
            throw indexOutOfBounds(index, currentSize);
        }
        if (currentSize < array.length) {
            System.arraycopy(array, index, array, index + 1, currentSize - index);
        } else {
            Object[] grown = new Object[capacityFor(currentSize)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + 1, currentSize - index);
            array = grown;
            this.elements = grown;
        }
        array[index] = value;
        this.size = currentSize + 1;
        this.modCount++;
    }

    /** 反编译版本的增长公式：容量不足时增加 {@code size + (size < 6 ? 12 : size / 2)}。 */
    private static int capacityFor(int currentSize) {
        return currentSize + (currentSize < 6 ? 12 : currentSize >> 1);
    }

    private static Object[] grow(Object[] array, int currentSize) {
        Object[] grown = new Object[capacityFor(currentSize)];
        System.arraycopy(array, 0, grown, 0, currentSize);
        return grown;
    }

    @Override
    public boolean addAll(Collection<? extends T> collection) {
        Object[] added = collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        Object[] array = this.elements;
        int oldSize = this.size;
        int newSize = oldSize + addedCount;
        if (newSize > array.length) {
            array = new Object[capacityFor(newSize - 1)];
            System.arraycopy(this.elements, 0, array, 0, oldSize);
            this.elements = array;
        }
        System.arraycopy(added, 0, array, oldSize, addedCount);
        this.size = newSize;
        this.modCount++;
        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends T> collection) {
        int currentSize = this.size;
        if (index > currentSize || index < 0) {
            throw indexOutOfBounds(index, currentSize);
        }
        Object[] added = collection.toArray();
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        Object[] array = this.elements;
        int newSize = currentSize + addedCount;
        if (newSize <= array.length) {
            System.arraycopy(array, index, array, index + addedCount, currentSize - index);
        } else {
            Object[] grown = new Object[capacityFor(newSize - 1)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + addedCount, currentSize - index);
            array = grown;
            this.elements = grown;
        }
        System.arraycopy(added, 0, array, index, addedCount);
        this.size = newSize;
        this.modCount++;
        return true;
    }

    private static IndexOutOfBoundsException indexOutOfBounds(int index, int size) {
        return new IndexOutOfBoundsException("Invalid index " + index + ", size is " + size);
    }

    @Override
    public void clear() {
        if (this.size != 0) {
            Arrays.fill(this.elements, 0, this.size, null);
            this.size = 0;
            this.modCount++;
        }
    }

    @Override
    public Object clone() {
        try {
            FastArrayList<?> copy = (FastArrayList<?>) super.clone();
            copy.elements = this.elements.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public T get(int index) {
        if (index >= this.size) {
            throw indexOutOfBounds(index, this.size);
        }
        return (T) this.elements[index];
    }

    /** 不做边界检查地读取元素（反编译方法名：{@code a(int)}）。 */
    public final Object a(int index) {
        return this.elements[index];
    }

    /** {@link #a(int)} 的语义化别名：调用方必须自行保证下标有效。 */
    public Object getUnsafe(int index) {
        return this.elements[index];
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }

    @Override
    public boolean contains(Object target) {
        Object[] array = this.elements;
        int count = this.size;
        if (target != null) {
            for (int index = 0; index < count; index++) {
                if (target.equals(array[index])) {
                    return true;
                }
            }
            return false;
        }
        for (int index = 0; index < count; index++) {
            if (array[index] == null) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int indexOf(Object target) {
        Object[] array = this.elements;
        int count = this.size;
        if (target != null) {
            for (int index = 0; index < count; index++) {
                if (target.equals(array[index])) {
                    return index;
                }
            }
            return -1;
        }
        for (int index = 0; index < count; index++) {
            if (array[index] == null) {
                return index;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(Object target) {
        Object[] array = this.elements;
        if (target != null) {
            for (int index = this.size - 1; index >= 0; index--) {
                if (target.equals(array[index])) {
                    return index;
                }
            }
            return -1;
        }
        for (int index = this.size - 1; index >= 0; index--) {
            if (array[index] == null) {
                return index;
            }
        }
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T remove(int index) {
        Object[] array = this.elements;
        int currentSize = this.size;
        if (index >= currentSize) {
            throw indexOutOfBounds(index, currentSize);
        }
        Object removed = array[index];
        int newSize = currentSize - 1;
        System.arraycopy(array, index + 1, array, index, newSize - index);
        array[newSize] = null;
        this.size = newSize;
        this.modCount++;
        return (T) removed;
    }

    /** 移除并返回最后一个元素，同时递增 {@code modCount}（反编译方法名：{@code b}）。 */
    public Object b() {
        Object[] array = this.elements;
        int currentSize = this.size;
        if (currentSize == 0) {
            throw indexOutOfBounds(-1, 0);
        }
        int lastIndex = currentSize - 1;
        Object removed = array[lastIndex];
        array[lastIndex] = null;
        this.size = lastIndex;
        this.modCount++;
        return removed;
    }

    /** {@link #b()} 的语义化别名，同时覆盖 Java 21 的 {@link List#removeLast()}。 */
    @Override
    @SuppressWarnings("unchecked")
    public T removeLast() {
        return (T) b();
    }

    /**
     * 移除并返回最后一个元素，但不递增 {@code modCount}（反编译方法名：{@code c}）。
     *
     * <p>只允许在没有活跃迭代器时调用；空列表会抛出数组越界异常，与反编译版本一致。
     */
    public Object c() {
        Object[] array = this.elements;
        Object removed = array[this.size - 1];
        int lastIndex = this.size - 1;
        array[lastIndex] = null;
        this.size = lastIndex;
        return removed;
    }

    /** {@link #c()} 的语义化别名：快速移除末尾，不更新修改计数。 */
    public Object removeLastFast() {
        return c();
    }

    @Override
    public boolean remove(Object target) {
        Object[] array = this.elements;
        int currentSize = this.size;
        if (target != null) {
            for (int index = 0; index < currentSize; index++) {
                if (target.equals(array[index])) {
                    removeAt(array, index, currentSize);
                    return true;
                }
            }
            return false;
        }
        for (int index = 0; index < currentSize; index++) {
            if (array[index] == null) {
                removeAt(array, index, currentSize);
                return true;
            }
        }
        return false;
    }

    /** 删除指定下标并同步 size/modCount。 */
    private void removeAt(Object[] array, int index, int currentSize) {
        int newSize = currentSize - 1;
        System.arraycopy(array, index + 1, array, index, newSize - index);
        array[newSize] = null;
        this.size = newSize;
        this.modCount++;
    }

    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        if (fromIndex == toIndex) {
            return;
        }
        Object[] array = this.elements;
        int currentSize = this.size;
        if (fromIndex >= currentSize) {
            throw new IndexOutOfBoundsException("fromIndex " + fromIndex + " >= size " + this.size);
        }
        if (toIndex > currentSize) {
            throw new IndexOutOfBoundsException("toIndex " + toIndex + " > size " + this.size);
        }
        if (fromIndex > toIndex) {
            throw new IndexOutOfBoundsException("fromIndex " + fromIndex + " > toIndex " + toIndex);
        }
        System.arraycopy(array, toIndex, array, fromIndex, currentSize - toIndex);
        int removedCount = toIndex - fromIndex;
        Arrays.fill(array, currentSize - removedCount, currentSize, null);
        this.size = currentSize - removedCount;
        this.modCount++;
    }

    @Override
    public T set(int index, T value) {
        Object[] array = this.elements;
        if (index >= this.size) {
            throw indexOutOfBounds(index, this.size);
        }
        @SuppressWarnings("unchecked")
        T previous = (T) array[index];
        array[index] = value;
        return previous;
    }

    @Override
    public Object[] toArray() {
        int count = this.size;
        Object[] copy = new Object[count];
        System.arraycopy(this.elements, 0, copy, 0, count);
        return copy;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <E> E[] toArray(E[] out) {
        int count = this.size;
        if (out.length < count) {
            out = (E[]) Array.newInstance(out.getClass().getComponentType(), count);
        }
        System.arraycopy(this.elements, 0, out, 0, count);
        if (out.length > count) {
            out[count] = null;
        }
        return out;
    }

    @Override
    public Iterator<T> iterator() {
        return new FastArrayListIterator<T>(this);
    }

    @Override
    public int hashCode() {
        Object[] array = this.elements;
        int hash = 1;
        int count = this.size;
        for (int index = 0; index < count; index++) {
            Object value = array[index];
            hash = 31 * hash + (value == null ? 0 : value.hashCode());
        }
        return hash;
    }

    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof List)) {
            return false;
        }
        List<?> list = (List<?>) other;
        int count = this.size;
        if (list.size() != count) {
            return false;
        }
        Object[] array = this.elements;
        if (list instanceof RandomAccess) {
            for (int index = 0; index < count; index++) {
                Object value = array[index];
                Object candidate = list.get(index);
                if (value == null) {
                    if (candidate != null) {
                        return false;
                    }
                } else if (!value.equals(candidate)) {
                    return false;
                }
            }
            return true;
        }
        Iterator<?> iterator = list.iterator();
        for (int index = 0; index < count; index++) {
            Object value = array[index];
            Object candidate = iterator.next();
            if (value == null) {
                if (candidate != null) {
                    return false;
                }
            } else if (!value.equals(candidate)) {
                return false;
            }
        }
        return true;
    }
}
