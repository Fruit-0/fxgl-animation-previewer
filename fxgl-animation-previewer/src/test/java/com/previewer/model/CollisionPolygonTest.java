package com.previewer.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import javafx.geometry.Point2D;
import java.util.*;

/**
 * CollisionPolygon模型类测试
 */
public class CollisionPolygonTest {
    private CollisionPolygon polygon;

    @BeforeEach
    void setUp() {
        List<Point2D> vertices = Arrays.asList(
            new Point2D(0, 0),
            new Point2D(10, 0),
            new Point2D(10, 10),
            new Point2D(0, 10)
        );
        polygon = new CollisionPolygon(CollisionType.HITBOX, vertices);
    }

    @Test
    void testPolygonCreation() {
        assertEquals(CollisionType.HITBOX, polygon.getType());
        assertEquals(4, polygon.getVertexCount());
        assertTrue(polygon.isValid());
    }

    @Test
    void testAddVertex() {
        polygon.addVertex(new Point2D(5, 5));
        assertEquals(5, polygon.getVertexCount());
    }

    @Test
    void testAddVertexAtIndex() {
        polygon.addVertex(2, new Point2D(5, 5));
        assertEquals(5, polygon.getVertexCount());
        assertEquals(5.0, polygon.getVertices().get(2).getX());
    }

    @Test
    void testRemoveVertex() {
        polygon.removeVertex(1);
        assertEquals(3, polygon.getVertexCount());
        assertEquals(10.0, polygon.getVertices().get(1).getX()); // 原来索引2的顶点现在在索引1
    }

    @Test
    void testMoveVertex() {
        Point2D newPos = new Point2D(15, 15);
        polygon.moveVertex(1, newPos);

        assertEquals(15.0, polygon.getVertices().get(1).getX());
        assertEquals(15.0, polygon.getVertices().get(1).getY());
    }

    @Test
    void testIsValid() {
        // 顶点少于3个无效
        CollisionPolygon invalidPoly = new CollisionPolygon();
        invalidPoly.addVertex(new Point2D(0, 0));
        invalidPoly.addVertex(new Point2D(10, 10));

        assertFalse(invalidPoly.isValid());

        // 顶点恰好3个有效
        invalidPoly.addVertex(new Point2D(5, 15));
        assertTrue(invalidPoly.isValid());
    }

    @Test
    void testCopyConstructor() {
        CollisionPolygon copy = new CollisionPolygon(polygon);

        assertEquals(polygon.getType(), copy.getType());
        assertEquals(polygon.getVertexCount(), copy.getVertexCount());

        // 修改副本不影响原对象
        copy.moveVertex(0, new Point2D(100, 100));
        assertEquals(0.0, polygon.getVertices().get(0).getX());
        assertEquals(100.0, copy.getVertices().get(0).getX());
    }

    @Test
    void testSetType() {
        polygon.setType(CollisionType.ATTACKBOX);
        assertEquals(CollisionType.ATTACKBOX, polygon.getType());
    }
}