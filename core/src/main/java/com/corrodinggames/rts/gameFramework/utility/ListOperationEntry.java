package com.corrodinggames.rts.gameFramework.utility;

/**
 * 一条待应用的列表操作。
 *
 * <p>{@link #operation} 说明是新增还是删除，{@link #value} 保存涉及的对象。
 * 删除操作只按对象引用匹配，因此同一个对象被多次加入时只删除一次。
 */
public class ListOperationEntry {

    /** 操作类型。 */
    public ListOperation operation;

    /** 操作涉及的对象。 */
    public Object value;
}
