package com.previewer.model;

import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 碰撞多边形
 * 表示单个碰撞区域的顶点数据
 */
public class CollisionPolygon {
    private CollisionType type;
    private List<Point2D> vertices;

    /**
     * 默认构造器
     */
    public CollisionPolygon() {
        this.type = CollisionType.HITBOX;
        this.vertices = new ArrayList<>();
    }

    /**
     * 构造器
     * @param type 碰撞类型
     * @param vertices 顶点列表
     */
    public CollisionPolygon(CollisionType type, List<Point2D> vertices) {
        this.type = type;
        this.vertices = new ArrayList<>(vertices);
    }

    /**
     * 复制构造器
     */
    public CollisionPolygon(CollisionPolygon other) {
        this.type = other.type;
        this.vertices = new ArrayList<>();
        for (Point2D v : other.vertices) {
            this.vertices.add(new Point2D(v.getX(), v.getY()));
        }
    }

    public CollisionType getType() {
        return type;
    }

    public void setType(CollisionType type) {
        this.type = type;
    }

    public List<Point2D> getVertices() {
        return vertices;
    }

    public void setVertices(List<Point2D> vertices) {
        this.vertices = vertices;
    }

    /**
     * 添加顶点
     */
    public void addVertex(Point2D vertex) {
        vertices.add(vertex);
    }

    /**
     * 添加顶点到指定位置
     */
    public void addVertex(int index, Point2D vertex) {
        vertices.add(index, vertex);
    }

    /**
     * 移除顶点
     */
    public void removeVertex(int index) {
        if (index >= 0 && index < vertices.size()) {
            vertices.remove(index);
        }
    }

    /**
     * 移动顶点位置
     */
    public void moveVertex(int index, Point2D newPosition) {
        if (index >= 0 && index < vertices.size()) {
            vertices.set(index, newPosition);
        }
    }

    /**
     * 获取顶点数量
     */
    public int getVertexCount() {
        return vertices.size();
    }

    /**
     * 检查是否为有效多边形（至少3个顶点）
     */
    public boolean isValid() {
        return vertices.size() >= 3;
    }

    @Override
    public String toString() {
        return "CollisionPolygon{" +
                "type=" + type +
                ", vertices=" + vertices +
                '}';
    }
}