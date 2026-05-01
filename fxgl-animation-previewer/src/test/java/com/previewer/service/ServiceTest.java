package com.previewer.service;

import com.previewer.model.*;
import com.previewer.model.command.UndoManager;
import com.previewer.model.command.AddCollisionCommand;
import com.previewer.model.command.DeleteCollisionCommand;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import java.util.*;

/**
 * Service层测试
 */
public class ServiceTest {
    private ImageService imageService;
    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        imageService = new ImageService();
        projectService = new ProjectService();
    }

    @Test
    void testImageServiceCalculateFrameOrder() {
        List<AnimationGroup> animations = new ArrayList<>();

        AnimationGroup idle = new AnimationGroup("idle");
        idle.setFrameIndices(Arrays.asList(0, 1, 2, 3));
        animations.add(idle);

        AnimationGroup attack = new AnimationGroup("attack");
        attack.setFrameIndices(Arrays.asList(5, 4, 7, 6));
        animations.add(attack);

        Map<Integer, Integer> frameOrder = imageService.calculateFrameOrder(animations, 8);

        // idle帧顺序
        assertEquals(0, frameOrder.get(0));
        assertEquals(1, frameOrder.get(1));
        assertEquals(2, frameOrder.get(2));
        assertEquals(3, frameOrder.get(3));

        // attack帧顺序（按用户定义的顺序）
        assertEquals(4, frameOrder.get(5));
        assertEquals(5, frameOrder.get(4));
        assertEquals(6, frameOrder.get(7));
        assertEquals(7, frameOrder.get(6));
    }

    @Test
    void testImageServiceCalculateFrameOrderWithRemainingFrames() {
        List<AnimationGroup> animations = new ArrayList<>();

        AnimationGroup idle = new AnimationGroup("idle");
        idle.setFrameIndices(Arrays.asList(0, 1));
        animations.add(idle);

        // 总帧数8，动画只包含帧0和1，剩余帧2-7按原顺序添加
        Map<Integer, Integer> frameOrder = imageService.calculateFrameOrder(animations, 8);

        assertEquals(0, frameOrder.get(0));
        assertEquals(1, frameOrder.get(1));
        assertEquals(2, frameOrder.get(2));
        assertEquals(7, frameOrder.get(7));
    }

    @Test
    void testProjectServiceCreateNewProject() {
        Project project = projectService.createNewProject("TestProject");

        assertNotNull(project);
        assertEquals("TestProject", project.getName());
        assertNotNull(project.getCreatedAt());
    }

    @Test
    void testProjectServiceValidateProject() {
        Project validProject = new Project("ValidProject");
        validProject.setSpriteSheet(new SpriteSheet("/test.png", 32, 32, 4, 2));

        AnimationGroup anim = new AnimationGroup("idle");
        anim.addFrameIndex(0);
        validProject.addAnimation(anim);

        assertTrue(projectService.validateProject(validProject));

        // 无名称的项目无效
        Project invalidProject1 = new Project("");
        assertFalse(projectService.validateProject(invalidProject1));

        // 精灵表单参数无效
        Project invalidProject2 = new Project("Test");
        SpriteSheet ss = new SpriteSheet();
        ss.setFrameWidth(-1);
        invalidProject2.setSpriteSheet(ss);
        assertFalse(projectService.validateProject(invalidProject2));
    }

    @Test
    void testAddCollisionCommand() {
        Project project = new Project("Test");
        SpriteSheet ss = new SpriteSheet("/test.png", 32, 32, 4, 2);
        project.setSpriteSheet(ss);

        UndoManager undoManager = new UndoManager();
        project.setCurrentFrameIndex(0);

        CollisionPolygon hitbox = new CollisionPolygon(CollisionType.HITBOX, Arrays.asList(
            new Point2D(5, 5), new Point2D(25, 5), new Point2D(25, 25), new Point2D(5, 25)
        ));

        AddCollisionCommand command = new AddCollisionCommand(project, 0, hitbox);
        undoManager.executeCommand(command);

        assertTrue(project.hasFrameCollision(0));
        assertEquals(1, project.getFrameCollision(0).getHitboxes().size());

        undoManager.undo();

        assertFalse(project.hasFrameCollision(0));
    }

    @Test
    void testDeleteCollisionCommand() {
        Project project = new Project("Test");
        SpriteSheet ss = new SpriteSheet("/test.png", 32, 32, 4, 2);
        project.setSpriteSheet(ss);

        UndoManager undoManager = new UndoManager();
        project.setCurrentFrameIndex(0);

        // 先添加碰撞
        CollisionPolygon hitbox = new CollisionPolygon(CollisionType.HITBOX, Arrays.asList(
            new Point2D(5, 5), new Point2D(25, 5), new Point2D(25, 25), new Point2D(5, 25)
        ));
        FrameCollisions fc = new FrameCollisions();
        fc.addCollision(hitbox);
        project.setFrameCollision(0, fc);

        // 然后删除
        DeleteCollisionCommand command = new DeleteCollisionCommand(project, 0, CollisionType.HITBOX, 0);
        undoManager.executeCommand(command);

        assertFalse(project.hasFrameCollision(0));

        // 撤销恢复
        undoManager.undo();

        assertTrue(project.hasFrameCollision(0));
    }
}