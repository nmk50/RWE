package com.corrodinggames.rts.gameFramework.utility;

import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * {@link TransactionalArrayList} 的 fail-fast 迭代器。
 *
 * <p>它按“剩余元素数”推进，因此删除当前元素后仍能继续；任何会改变
 * {@code modCount} 的外部修改（包括 {@link TransactionalArrayList#commit()}）
 * 都会在下一次访问时抛出 {@link ConcurrentModificationException}。
 */
class TransactionalListIterator implements Iterator {

    /** 被迭代的列表。 */
    private final TransactionalArrayList list;

    /** 尚未返回的元素数量。 */
    private int remaining;

    /** 上一次 {@link #next()} 返回的下标；{@code -1} 表示尚未返回或已删除。 */
    private int lastRetrieved;

    /** 创建迭代器时记录的修改计数，用于 fail-fast。 */
    private int expectedModCount;

    TransactionalListIterator(TransactionalArrayList list) {
        this.list = list;
        this.remaining = this.list.size;
        this.lastRetrieved = -1;
        this.expectedModCount = TransactionalArrayList.modCountOf(this.list);
    }

    @Override
    public boolean hasNext() {
        return this.remaining != 0;
    }

    @Override
    public Object next() {
        TransactionalArrayList list = this.list;
        int remaining = this.remaining;
        if (TransactionalArrayList.modCountOf(list) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (remaining == 0) {
            throw new NoSuchElementException();
        }
        this.remaining = remaining - 1;
        Object[] array = list.elements;
        int index = list.size - remaining;
        this.lastRetrieved = index;
        return array[index];
    }

    @Override
    public void remove() {
        Object[] array = this.list.elements;
        int index = this.lastRetrieved;
        if (TransactionalArrayList.modCountOf(this.list) != this.expectedModCount) {
            throw new ConcurrentModificationException();
        }
        if (index < 0) {
            throw new IllegalStateException();
        }
        System.arraycopy(array, index + 1, array, index, this.remaining);
        TransactionalArrayList list = this.list;
        int newSize = list.size - 1;
        list.size = newSize;
        array[newSize] = null;
        this.lastRetrieved = -1;
        this.expectedModCount = TransactionalArrayList.incrementModCount(this.list);
    }
}
