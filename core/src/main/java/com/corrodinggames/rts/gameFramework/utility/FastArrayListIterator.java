package com.corrodinggames.rts.gameFramework.utility;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * {@link FastArrayList} 的 fail-fast 迭代器。
 *
 * <p>用“剩余元素数”定位当前下标，因此可以在迭代过程中删除刚返回的元素。
 * 构造后对列表做任何结构性修改都会让 {@link #next()} / {@link #remove()} 抛出
 * {@link ConcurrentModificationException}。
 */
class FastArrayListIterator<T> implements Iterator<T> {

    /** 被迭代的列表（反编译字段名：{@code a}）。 */
    private final FastArrayList<T> list;

    /** 尚未返回的元素数量。 */
    private int remaining;

    /** 上一次返回的元素下标；{@code -1} 表示尚未返回或已删除。 */
    private int lastPosition;

    /** 创建迭代器时记录的修改计数。 */
    private int expectedModCount;

    FastArrayListIterator(FastArrayList<T> list) {
        this.list = list;
        this.remaining = list.size;
        this.lastPosition = -1;
        this.expectedModCount = FastArrayList.modCountOf(list);
    }

    @Override
    public boolean hasNext() {
        return this.remaining != 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public T next() {
        FastArrayList<T> current = this.list;
        int remaining = this.remaining;
        if (FastArrayList.modCountOf(current) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (remaining == 0) {
            throw new NoSuchElementException();
        }
        this.remaining = remaining - 1;
        int index = current.size - remaining;
        this.lastPosition = index;
        return (T) current.elements[index];
    }

    @Override
    public void remove() {
        Object[] array = this.list.elements;
        int index = this.lastPosition;
        if (FastArrayList.modCountOf(this.list) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (index < 0) {
            throw new IllegalStateException();
        }
        System.arraycopy(array, index + 1, array, index, this.remaining);
        int newSize = this.list.size - 1;
        this.list.size = newSize;
        array[newSize] = null;
        this.lastPosition = -1;
        this.expectedModCount = FastArrayList.incrementModCount(this.list);
    }
}
