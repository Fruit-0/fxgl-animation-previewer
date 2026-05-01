package com.previewer.model.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 撤销管理器
 * 使用命令模式管理撤销/重做历史
 */
public class UndoManager {
    private final Deque<UndoableCommand> undoStack;
    private final Deque<UndoableCommand> redoStack;
    private static final int MAX_HISTORY = 30;

    /**
     * 撤销计数变化监听器
     */
    private UndoCountChangeListener listener;

    public UndoManager() {
        undoStack = new ArrayDeque<>();
        redoStack = new ArrayDeque<>();
    }

    /**
     * 设置监听器
     */
    public void setListener(UndoCountChangeListener listener) {
        this.listener = listener;
    }

    /**
     * 执行命令并记录历史
     */
    public void executeCommand(UndoableCommand command) {
        command.execute();
        undoStack.push(command);

        // 超过历史限制时移除最旧的命令
        if (undoStack.size() > MAX_HISTORY) {
            undoStack.removeLast();
        }

        // 执行新命令时清空重做栈
        redoStack.clear();

        notifyListener();
    }

    /**
     * 撤销最近操作
     */
    public void undo() {
        if (!canUndo()) {
            return;
        }

        UndoableCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);

        notifyListener();
    }

    /**
     * 重做最近撤销的操作
     */
    public void redo() {
        if (!canRedo()) {
            return;
        }

        UndoableCommand command = redoStack.pop();
        command.execute();
        undoStack.push(command);

        notifyListener();
    }

    /**
     * 检查是否可以撤销
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * 检查是否可以重做
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * 获取撤销计数
     */
    public int getUndoCount() {
        return undoStack.size();
    }

    /**
     * 获取重做计数
     */
    public int getRedoCount() {
        return redoStack.size();
    }

    /**
     * 获取最近撤销命令的描述
     */
    public String getUndoDescription() {
        if (canUndo()) {
            return undoStack.peek().getDescription();
        }
        return "";
    }

    /**
     * 获取最近重做命令的描述
     */
    public String getRedoDescription() {
        if (canRedo()) {
            return redoStack.peek().getDescription();
        }
        return "";
    }

    /**
     * 清空所有历史
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
        notifyListener();
    }

    /**
     * 通知监听器计数变化
     */
    private void notifyListener() {
        if (listener != null) {
            listener.onUndoCountChanged(getUndoCount(), getRedoCount());
        }
    }

    /**
     * 撤销计数变化监听器接口
     */
    public interface UndoCountChangeListener {
        void onUndoCountChanged(int undoCount, int redoCount);
    }
}