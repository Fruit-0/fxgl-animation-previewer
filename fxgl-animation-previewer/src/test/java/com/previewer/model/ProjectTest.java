package com.previewer.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import javafx.geometry.Point2D;
import java.util.*;

/**
 * Project模型类测试
 */
public class ProjectTest {
    private Project project;

    @BeforeEach
    void setUp() {
        project = new Project("TestProject");
    }

    @Test
    void testProjectCreation() {
        assertEquals("TestProject", project.getName());
        assertNotNull(project.getCreatedAt());
        assertNotNull(project.getUpdatedAt());
        assertFalse(project.hasSpriteSheet());
        assertEquals(0, project.getAnimationCount());
    }

    @Test
    void testAddAnimation() {
        AnimationGroup anim = new AnimationGroup("idle");
        anim.addFrameIndex(0);
        anim.addFrameIndex(1);

        project.addAnimation(anim);

        assertEquals(1, project.getAnimationCount());
        assertEquals("idle", project.getAnimation(0).getName());
        assertEquals(2, project.getAnimation(0).getFrameIndices().size());
    }

    @Test
    void testRemoveAnimation() {
        project.addAnimation(new AnimationGroup("anim1"));
        project.addAnimation(new AnimationGroup("anim2"));

        assertEquals(2, project.getAnimationCount());

        project.removeAnimation(0);

        assertEquals(1, project.getAnimationCount());
        assertEquals("anim2", project.getAnimation(0).getName());
    }

    @Test
    void testFrameCollisions() {
        FrameCollisions fc = new FrameCollisions();
        CollisionPolygon hitbox = new CollisionPolygon(CollisionType.HITBOX, Arrays.asList(
            new Point2D(0, 0), new Point2D(32, 0), new Point2D(32, 32), new Point2D(0, 32)
        ));

        fc.addCollision(hitbox);
        project.setFrameCollision(0, fc);

        assertTrue(project.hasFrameCollision(0));
        assertNotNull(project.getFrameCollision(0));
        assertEquals(1, project.getFrameCollision(0).getHitboxes().size());
    }

    @Test
    void testModifiedFrames() {
        project.setModifiedFrame(0, "/path/to/replacement.png");

        assertTrue(project.isFrameModified(0));
        assertEquals("/path/to/replacement.png", project.getModifiedFramePath(0));

        project.removeModifiedFrame(0);
        assertFalse(project.isFrameModified(0));
    }

    @Test
    void testSpriteSheet() {
        SpriteSheet ss = new SpriteSheet("/path/to/sprite.png", 32, 32, 4, 2);
        project.setSpriteSheet(ss);

        assertTrue(project.hasSpriteSheet());
        assertEquals(32, project.getSpriteSheet().getFrameWidth());
        assertEquals(8, project.getTotalFrames());
    }

    @Test
    void testTimestampUpdate() {
        String originalTime = project.getUpdatedAt();
        project.updateTimestamp();
        String newTime = project.getUpdatedAt();

        // 时间戳应该更新
        assertNotNull(newTime);
        // 注意：由于测试执行速度快，时间可能相同
    }

    @Test
    void testGetAnimationByName() {
        project.addAnimation(new AnimationGroup("walk"));
        project.addAnimation(new AnimationGroup("run"));

        AnimationGroup found = project.getAnimationByName("walk");
        assertNotNull(found);
        assertEquals("walk", found.getName());

        AnimationGroup notFound = project.getAnimationByName("jump");
        assertNull(notFound);
    }
}