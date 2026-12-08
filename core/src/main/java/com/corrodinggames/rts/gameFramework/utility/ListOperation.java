package com.corrodinggames.rts.gameFramework.utility;

/**
 * 延迟列表变更的类型。
 *
 * <p>事务式容器在遍历期间不会立刻修改底层数组，而是把操作记录成
 * {@link ListOperationEntry}，遍历结束后再统一应用，避免并发修改。
 */
public enum ListOperation {
    add,
    remove
}
