package com.corrodinggames.rts.gameFramework.utility;

import com.corrodinggames.rts.game.units.BaseUnit;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * {@link UnitList} 的 fail-fast 迭代器。
 *
 * <p>它按“剩余元素数”而不是固定下标向前推进，这样在迭代过程中删除当前元素后仍能继续。
 * 任何会改变 {@code modCount} 的外部修改都会在下一次访问时抛出
 * {@link ConcurrentModificationException}。
 */
class UnitListIterator implements Iterator<BaseUnit> {

    /** 被迭代的列表（反编译字段名：{@code a}）。 */
    private final UnitList list;

    /** 尚未返回的元素数量。 */
    private int remaining;

    /** 上一次 {@link #next()} 返回的下标；{@code -1} 表示尚未返回或已删除。 */
    private int lastRetrieved;

    /** 创建迭代器时记录的修改计数，用于 fail-fast。 */
    private int expectedModCount;

    UnitListIterator(UnitList list) {
        this.list = list;
        this.remaining = list.b;
        this.lastRetrieved = -1;
        this.expectedModCount = UnitList.modCountOf(list);
    }

    @Override
    public boolean hasNext() {
        return this.remaining != 0;
    }

    @Override
    public BaseUnit next() {
        UnitList current = this.list;
        int remaining = this.remaining;
        if (UnitList.modCountOf(current) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (remaining == 0) {
            throw new NoSuchElementException();
        }
        this.remaining = remaining - 1;
        int index = current.b - remaining;
        this.lastRetrieved = index;
        return current.elements[index];
    }

    @Override
    public void remove() {
        BaseUnit[] array = this.list.elements;
        int index = this.lastRetrieved;
        if (UnitList.modCountOf(this.list) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (index < 0) {
            throw new IllegalStateException();
        }
        System.arraycopy(array, index + 1, array, index, this.remaining);
        int newSize = this.list.b - 1;
        this.list.b = newSize;
        array[newSize] = null;
        this.lastRetrieved = -1;
        this.expectedModCount = UnitList.incrementModCount(this.list);
    }
}
