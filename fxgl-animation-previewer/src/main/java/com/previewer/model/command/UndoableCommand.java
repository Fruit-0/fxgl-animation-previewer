package com.previewer.model.command;

/**
 * 可撤销命令接口
 * 所有支持撤销的操作都需要实现此接口
 */
public interface UndoableCommand {
    /**
     * 执行命令
     */
    void execute();

    /**
     * 撤销命令
     */
    void undo();

    /**
     * 获取命令描述（用于UI显示）
     */
    String getDescription();
}