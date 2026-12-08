package com.corrodinggames.rts.gameFramework.pathfinding;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * {@link DirectAccessPathNodeArrayList} 的 fail-fast 迭代器。
 *
 * <p>它按“剩余元素数”推进，因此删除当前元素后仍可继续；任何会改变
 * {@code modCount} 的外部修改都会在下一次访问时抛出
 * {@link ConcurrentModificationException}。
 */
class DirectAccessPathNodeArrayListIterator implements Iterator {

    /** 被迭代的列表。 */
    private final DirectAccessPathNodeArrayList list;

    /** 尚未返回的元素数量。 */
    private int remaining;

    /** 上一次 {@link #next()} 返回的下标；{@code -1} 表示尚未返回或已删除。 */
    private int lastRetrieved;

    /** 创建迭代器时记录的修改计数，用于 fail-fast。 */
    private int expectedModCount;

    DirectAccessPathNodeArrayListIterator(DirectAccessPathNodeArrayList list) {
        this.list = list;
        this.remaining = this.list.size;
        this.lastRetrieved = -1;
        this.expectedModCount = DirectAccessPathNodeArrayList.modCountOf(this.list);
    }

    @Override
    public boolean hasNext() {
        return this.remaining != 0;
    }

    @Override
    public PathOpenListNode next() {
        DirectAccessPathNodeArrayList list = this.list;
        int remaining = this.remaining;
        if (DirectAccessPathNodeArrayList.modCountOf(list) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (remaining == 0) {
            throw new NoSuchElementException();
        }
        this.remaining = remaining - 1;
        PathOpenListNode[] array = list.elements;
        int index = list.size - remaining;
        this.lastRetrieved = index;
        return array[index];
    }

    @Override
    public void remove() {
        PathOpenListNode[] array = this.list.elements;
        int index = this.lastRetrieved;
        if (DirectAccessPathNodeArrayList.modCountOf(this.list) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (index < 0) {
            throw new IllegalStateException();
        }
        System.arraycopy(array, index + 1, array, index, this.remaining);
        DirectAccessPathNodeArrayList list = this.list;
        int newSize = list.size - 1;
        list.size = newSize;
        array[newSize] = null;
        this.lastRetrieved = -1;
        this.expectedModCount = DirectAccessPathNodeArrayList.incrementModCount(this.list);
    }
}
