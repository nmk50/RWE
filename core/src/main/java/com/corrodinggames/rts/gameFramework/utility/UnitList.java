package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.units.BaseUnit;

import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.Arrays;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.RandomAccess;

/**
 * 专门存放 {@link BaseUnit} 的可增长数组列表。
 *
 * <p>这是游戏引擎里使用频率最高的容器之一：单位列表、空间索引和遍历逻辑都依赖它。
 * 反编译后的原始实现直接暴露了混淆字段（{@code a}/{@code b}/{@code c}）和短方法名
 * （{@code a()}/{@code b(...)}/{@code c(...)}）。本版本在不改变行为的前提下：
 * <ul>
 *   <li>把内部字段和私有方法改成有语义的名字；</li>
 *   <li>为遗留公开字段/方法补充文档，并保留原来的短名以避免破坏 3100+ 处调用点；</li>
 *   <li>为常用操作补充语义化别名（{@link #backingArray()}、{@link #addFast(BaseUnit)}）。</li>
 * </ul>
 *
 * <p>扩容策略与反编译版本完全一致：容量不足时增加
 * {@code currentSize + (currentSize < 6 ? 12 : currentSize / 2)}。外部代码可以通过
 * {@link #a()} 直接观察到底层数组，因此这里刻意没有换成别的扩容公式。
 */
public final class UnitList extends AbstractList<BaseUnit>
        implements Serializable, Cloneable, RandomAccess {

    private static final long serialVersionUID = 1L;

    /** 空数组常量（反编译字段名：{@code a}）。 */
    public static final BaseUnit[] a = new BaseUnit[0];

    /**
     * 当前元素数量（反编译字段名：{@code b}）。
     *
     * <p>该字段是公开的，部分旧代码直接读写它；新代码请使用 {@link #size()}。
     */
    public int b;

    /**
     * 实际存储元素的数组（反编译字段名：{@code c}）。
     *
     * <p>数组长度是容量，可能大于 {@link #b}；只有 {@code [0, b)} 区间有有效元素。
     */
    transient BaseUnit[] elements = a;

    /** 返回当前修改计数（供迭代器做 fail-fast 检查）。 */
    static int modCountOf(UnitList unitList) {
        return unitList.modCount;
    }

    /** 递增修改计数并返回新值（供迭代器在删除元素后同步）。 */
    static int incrementModCount(UnitList unitList) {
        return ++unitList.modCount;
    }

    /** 返回底层数组；数组长度是容量而不是元素数量。 */
    public BaseUnit[] a() {
        return this.elements;
    }

    /** {@link #a()} 的语义化别名。 */
    public BaseUnit[] backingArray() {
        return this.elements;
    }

    @Override
    public boolean add(BaseUnit unit) {
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (size == array.length) {
            array = grow(array, size);
            this.elements = array;
        }
        array[size] = unit;
        this.b = size + 1;
        this.modCount++;
        return true;
    }

    /**
     * 追加元素但不更新 {@code modCount}（反编译方法名：{@code b}）。
     *
     * <p>调用方必须保证当前没有正在进行的迭代，否则会破坏 fail-fast 语义。
     * 新代码请优先使用语义化别名 {@link #addFast(BaseUnit)}。
     */
    public final void b(BaseUnit unit) {
        addFast(unit);
    }

    /** {@link #b(BaseUnit)} 的语义化别名：快速追加，不触发修改计数。 */
    public final void addFast(BaseUnit unit) {
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (size == array.length) {
            array = grow(array, size);
            this.elements = array;
        }
        array[size] = unit;
        this.b = size + 1;
    }

    @Override
    public void add(int index, BaseUnit unit) {
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (index > size || index < 0) {
            throw indexOutOfBounds(index, size);
        }
        if (size < array.length) {
            System.arraycopy(array, index, array, index + 1, size - index);
        } else {
            BaseUnit[] grown = new BaseUnit[capacityFor(size)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + 1, size - index);
            array = grown;
            this.elements = grown;
        }
        array[index] = unit;
        this.b = size + 1;
        this.modCount++;
    }

    /** 按反编译版本的增长公式计算新容量。 */
    private static int capacityFor(int currentSize) {
        return currentSize + (currentSize < 6 ? 12 : currentSize >> 1);
    }

    private static BaseUnit[] grow(BaseUnit[] array, int currentSize) {
        BaseUnit[] grown = new BaseUnit[capacityFor(currentSize)];
        System.arraycopy(array, 0, grown, 0, currentSize);
        return grown;
    }

    @Override
    public boolean addAll(Collection<? extends BaseUnit> collection) {
        BaseUnit[] added = collection.toArray(new BaseUnit[0]);
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        BaseUnit[] array = this.elements;
        int oldSize = this.b;
        int newSize = oldSize + addedCount;
        if (newSize > array.length) {
            array = new BaseUnit[capacityFor(newSize - 1)];
            System.arraycopy(this.elements, 0, array, 0, oldSize);
            this.elements = array;
        }
        System.arraycopy(added, 0, array, oldSize, addedCount);
        this.b = newSize;
        this.modCount++;
        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends BaseUnit> collection) {
        int size = this.b;
        if (index > size || index < 0) {
            throw indexOutOfBounds(index, size);
        }
        BaseUnit[] added = collection.toArray(new BaseUnit[0]);
        int addedCount = added.length;
        if (addedCount == 0) {
            return false;
        }
        BaseUnit[] array = this.elements;
        int newSize = size + addedCount;
        if (newSize <= array.length) {
            System.arraycopy(array, index, array, index + addedCount, size - index);
        } else {
            BaseUnit[] grown = new BaseUnit[capacityFor(newSize - 1)];
            System.arraycopy(array, 0, grown, 0, index);
            System.arraycopy(array, index, grown, index + addedCount, size - index);
            array = grown;
            this.elements = grown;
        }
        System.arraycopy(added, 0, array, index, addedCount);
        this.b = newSize;
        this.modCount++;
        return true;
    }

    private static IndexOutOfBoundsException indexOutOfBounds(int index, int size) {
        return new IndexOutOfBoundsException("Invalid index " + index + ", size is " + size);
    }

    @Override
    public void clear() {
        if (this.b != 0) {
            Arrays.fill(this.elements, 0, this.b, null);
            this.b = 0;
            this.modCount++;
        }
    }

    @Override
    public Object clone() {
        try {
            UnitList copy = (UnitList) super.clone();
            copy.elements = this.elements.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public BaseUnit get(int index) {
        if (index >= this.b) {
            throw indexOutOfBounds(index, this.b);
        }
        return this.elements[index];
    }

    @Override
    public final int size() {
        return this.b;
    }

    @Override
    public final boolean isEmpty() {
        return this.b == 0;
    }

    @Override
    public boolean contains(Object target) {
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (target != null) {
            for (int index = 0; index < size; index++) {
                if (target.equals(array[index])) {
                    return true;
                }
            }
            return false;
        }
        for (int index = 0; index < size; index++) {
            if (array[index] == null) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int indexOf(Object target) {
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (target != null) {
            for (int index = 0; index < size; index++) {
                if (target.equals(array[index])) {
                    return index;
                }
            }
            return -1;
        }
        for (int index = 0; index < size; index++) {
            if (array[index] == null) {
                return index;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(Object target) {
        BaseUnit[] array = this.elements;
        if (target != null) {
            for (int index = this.b - 1; index >= 0; index--) {
                if (target.equals(array[index])) {
                    return index;
                }
            }
            return -1;
        }
        for (int index = this.b - 1; index >= 0; index--) {
            if (array[index] == null) {
                return index;
            }
        }
        return -1;
    }

    @Override
    public BaseUnit remove(int index) {
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (index >= size) {
            throw indexOutOfBounds(index, size);
        }
        BaseUnit removed = array[index];
        int newSize = size - 1;
        System.arraycopy(array, index + 1, array, index, newSize - index);
        array[newSize] = null;
        this.b = newSize;
        this.modCount++;
        return removed;
    }

    @Override
    public boolean remove(Object target) {
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (target != null) {
            for (int index = 0; index < size; index++) {
                if (target.equals(array[index])) {
                    removeAt(array, index, size);
                    return true;
                }
            }
            return false;
        }
        for (int index = 0; index < size; index++) {
            if (array[index] == null) {
                removeAt(array, index, size);
                return true;
            }
        }
        return false;
    }

    /** 在 {@code array[0, size)} 中删除 {@code index}，并同步 size/modCount。 */
    private void removeAt(BaseUnit[] array, int index, int size) {
        int newSize = size - 1;
        System.arraycopy(array, index + 1, array, index, newSize - index);
        array[newSize] = null;
        this.b = newSize;
        this.modCount++;
    }

    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        if (fromIndex == toIndex) {
            return;
        }
        BaseUnit[] array = this.elements;
        int size = this.b;
        if (fromIndex >= size) {
            throw new IndexOutOfBoundsException("fromIndex " + fromIndex + " >= size " + this.b);
        }
        if (toIndex > size) {
            throw new IndexOutOfBoundsException("toIndex " + toIndex + " > size " + this.b);
        }
        if (fromIndex > toIndex) {
            throw new IndexOutOfBoundsException("fromIndex " + fromIndex + " > toIndex " + toIndex);
        }
        System.arraycopy(array, toIndex, array, fromIndex, size - toIndex);
        int removedCount = toIndex - fromIndex;
        Arrays.fill(array, size - removedCount, size, null);
        this.b = size - removedCount;
        this.modCount++;
    }

    @Override
    public BaseUnit set(int index, BaseUnit unit) {
        BaseUnit[] array = this.elements;
        if (index >= this.b) {
            throw indexOutOfBounds(index, this.b);
        }
        BaseUnit previous = array[index];
        array[index] = unit;
        return previous;
    }

    @Override
    public Object[] toArray() {
        int size = this.b;
        Object[] copy = new Object[size];
        System.arraycopy(this.elements, 0, copy, 0, size);
        return copy;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] out) {
        int size = this.b;
        if (out.length < size) {
            out = (T[]) Array.newInstance(out.getClass().getComponentType(), size);
        }
        System.arraycopy(this.elements, 0, out, 0, size);
        if (out.length > size) {
            out[size] = null;
        }
        return out;
    }

    @Override
    public Iterator<BaseUnit> iterator() {
        return new UnitListIterator(this);
    }

    @Override
    public int hashCode() {
        BaseUnit[] array = this.elements;
        int hash = 1;
        int size = this.b;
        for (int index = 0; index < size; index++) {
            BaseUnit unit = array[index];
            hash = 31 * hash + (unit == null ? 0 : unit.hashCode());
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
        int size = this.b;
        if (list.size() != size) {
            return false;
        }
        BaseUnit[] array = this.elements;
        if (list instanceof RandomAccess) {
            for (int index = 0; index < size; index++) {
                BaseUnit unit = array[index];
                Object candidate = list.get(index);
                if (unit == null) {
                    if (candidate != null) {
                        return false;
                    }
                } else if (!unit.equals(candidate)) {
                    return false;
                }
            }
            return true;
        }
        Iterator<?> iterator = list.iterator();
        for (int index = 0; index < size; index++) {
            BaseUnit unit = array[index];
            Object candidate = iterator.next();
            if (unit == null) {
                if (candidate != null) {
                    return false;
                }
            } else if (!unit.equals(candidate)) {
                return false;
            }
        }
        return true;
    }
}
