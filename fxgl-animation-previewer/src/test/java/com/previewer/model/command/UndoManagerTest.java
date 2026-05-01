package com.previewer.model.command;

import com.previewer.model.*;
import com.previewer.model.command.UndoManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import javafx.geometry.Point2D;
import java.util.*;

/**
 * UndoManager测试
 */
public class UndoManagerTest {
    private UndoManager undoManager;
    private Project project;

    @BeforeEach
    void setUp() {
        undoManager = new UndoManager();
        project = new Project("TestProject");
        project.setSpriteSheet(new SpriteSheet("/test.png", 32, 32, 4, 2));
    }

    @Test
    void testExecuteCommand() {
        TestCommand command = new TestCommand("Test");

        undoManager.executeCommand(command);

        assertTrue(command.isExecuted());
        assertTrue(undoManager.canUndo());
        assertFalse(undoManager.canRedo());
        assertEquals(1, undoManager.getUndoCount());
    }

    @Test
    void testUndo() {
        TestCommand command = new TestCommand("Test");
        undoManager.executeCommand(command);

        undoManager.undo();

        assertFalse(command.isExecuted());
        assertFalse(undoManager.canUndo());
        assertTrue(undoManager.canRedo());
        assertEquals(1, undoManager.getRedoCount());
    }

    @Test
    void testRedo() {
        TestCommand command = new TestCommand("Test");
        undoManager.executeCommand(command);
        undoManager.undo();

        undoManager.redo();

        assertTrue(command.isExecuted());
        assertTrue(undoManager.canUndo());
        assertFalse(undoManager.canRedo());
    }

    @Test
    void testMaxHistory() {
        // 执行超过30个命令
        for (int i = 0; i < 35; i++) {
            undoManager.executeCommand(new TestCommand("Command" + i));
        }

        // 应该只保留30个
        assertEquals(30, undoManager.getUndoCount());

        // 可以撤销30次
        for (int i = 0; i < 30; i++) {
            assertTrue(undoManager.canUndo());
            undoManager.undo();
        }
        assertFalse(undoManager.canUndo());
    }

    @Test
    void testClearRedoStackOnNewCommand() {
        undoManager.executeCommand(new TestCommand("Command1"));
        undoManager.executeCommand(new TestCommand("Command2"));
        undoManager.undo();

        assertTrue(undoManager.canRedo());

        // 执行新命令应该清空重做栈
        undoManager.executeCommand(new TestCommand("Command3"));

        assertFalse(undoManager.canRedo());
    }

    @Test
    void testClear() {
        undoManager.executeCommand(new TestCommand("Command1"));
        undoManager.executeCommand(new TestCommand("Command2"));
        undoManager.undo();

        undoManager.clear();

        assertFalse(undoManager.canUndo());
        assertFalse(undoManager.canRedo());
    }

    @Test
    void testListener() {
        List<Integer> undoCounts = new ArrayList<>();
        undoManager.setListener((undoCount, redoCount) -> undoCounts.add(undoCount));

        undoManager.executeCommand(new TestCommand("Test"));

        assertEquals(1, undoCounts.size());
        assertEquals(1, undoCounts.get(0));
    }

    /**
     * 测试命令类
     */
    private static class TestCommand implements UndoableCommand {
        private final String description;
        private boolean executed = false;

        public TestCommand(String description) {
            this.description = description;
        }

        @Override
        public void execute() {
            executed = true;
        }

        @Override
        public void undo() {
            executed = false;
        }

        @Override
        public String getDescription() {
            return description;
        }

        public boolean isExecuted() {
            return executed;
        }
    }
}