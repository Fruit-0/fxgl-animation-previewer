package com.previewer.controller;

import com.previewer.model.*;
import com.previewer.model.command.*;

import javafx.geometry.Point2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 碰撞控制器
 * 处理碰撞多边形添加/删除、顶点拖拽、预设形状生成
 */
public class CollisionController {
    private final Project project;
    private final UndoManager undoManager;

    private CollisionChangeListener collisionChangeListener;

    // 当前选中状态
    private CollisionType currentCollisionType = CollisionType.HITBOX;
    private int selectedPolygonIndex = -1;
    private int selectedVertexIndex = -1;
    private CollisionEditMode editMode = CollisionEditMode.VIEW;

    public CollisionController(Project project, UndoManager undoManager) {
        this.project = project;
        this.undoManager = undoManager;
    }

    /**
     * 设置碰撞变更监听器
     */
    public void setCollisionChangeListener(CollisionChangeListener listener) {
        this.collisionChangeListener = listener;
    }

    /**
     * 获取当前碰撞类型
     */
    public CollisionType getCurrentCollisionType() {
        return currentCollisionType;
    }

    /**
     * 设置当前碰撞类型
     */
    public void setCurrentCollisionType(CollisionType type) {
        this.currentCollisionType = type;
        this.selectedPolygonIndex = -1;
        this.selectedVertexIndex = -1;
        notifyCollisionTypeChanged();
    }

    /**
     * 获取编辑模式
     */
    public CollisionEditMode getEditMode() {
        return editMode;
    }

    /**
     * 设置编辑模式
     */
    public void setEditMode(CollisionEditMode mode) {
        this.editMode = mode;
        notifyEditModeChanged();
    }

    /**
     * 获取选中多边形索引
     */
    public int getSelectedPolygonIndex() {
        return selectedPolygonIndex;
    }

    /**
     * 获取选中顶点索引
     */
    public int getSelectedVertexIndex() {
        return selectedVertexIndex;
    }

    /**
     * 选中多边形
     */
    public void selectPolygon(int polygonIndex) {
        this.selectedPolygonIndex = polygonIndex;
        this.selectedVertexIndex = -1;
        notifySelectionChanged();
    }

    /**
     * 选中顶点
     */
    public void selectVertex(int polygonIndex, int vertexIndex) {
        this.selectedPolygonIndex = polygonIndex;
        this.selectedVertexIndex = vertexIndex;
        notifySelectionChanged();
    }

    /**
     * 清除选择
     */
    public void clearSelection() {
        this.selectedPolygonIndex = -1;
        this.selectedVertexIndex = -1;
        notifySelectionChanged();
    }

    /**
     * 添加碰撞多边形
     * @param polygon 碰撞多边形
     */
    public void addCollision(CollisionPolygon polygon) {
        int frameIndex = project.getCurrentFrameIndex();
        AddCollisionCommand command = new AddCollisionCommand(project, frameIndex, polygon);
        undoManager.executeCommand(command);

        // 选中新添加的多边形
        FrameCollisions fc = project.getFrameCollision(frameIndex);
        if (fc != null) {
            if (polygon.getType() == CollisionType.HITBOX) {
                selectedPolygonIndex = fc.getHitboxes().size() - 1;
            } else {
                selectedPolygonIndex = fc.getAttackboxes().size() - 1;
            }
        }

        notifyCollisionChanged();
    }

    /**
     * 删除碰撞多边形
     * @param type 碰撞类型
     * @param polygonIndex 多边形索引
     */
    public void deleteCollision(CollisionType type, int polygonIndex) {
        int frameIndex = project.getCurrentFrameIndex();
        DeleteCollisionCommand command = new DeleteCollisionCommand(project, frameIndex, type, polygonIndex);
        undoManager.executeCommand(command);

        clearSelection();
        notifyCollisionChanged();
    }

    /**
     * 添加顶点
     * @param position 顶点位置
     */
    public void addVertex(Point2D position) {
        if (selectedPolygonIndex < 0) {
            return;
        }

        int frameIndex = project.getCurrentFrameIndex();
        AddVertexCommand command = new AddVertexCommand(
            project, frameIndex, currentCollisionType, selectedPolygonIndex, position
        );
        undoManager.executeCommand(command);

        notifyCollisionChanged();
    }

    /**
     * 删除顶点
     */
    public void deleteVertex() {
        if (selectedPolygonIndex < 0 || selectedVertexIndex < 0) {
            return;
        }

        int frameIndex = project.getCurrentFrameIndex();
        DeleteVertexCommand command = new DeleteVertexCommand(
            project, frameIndex, currentCollisionType, selectedPolygonIndex, selectedVertexIndex
        );
        undoManager.executeCommand(command);

        selectedVertexIndex = -1;
        notifyCollisionChanged();
    }

    /**
     * 移动顶点
     * @param newPosition 新位置
     */
    public void moveVertex(Point2D newPosition) {
        if (selectedPolygonIndex < 0 || selectedVertexIndex < 0) {
            return;
        }

        int frameIndex = project.getCurrentFrameIndex();
        MoveVertexCommand command = new MoveVertexCommand(
            project, frameIndex, currentCollisionType, selectedPolygonIndex, selectedVertexIndex, newPosition
        );
        undoManager.executeCommand(command);

        notifyCollisionChanged();
    }

    /**
     * 生成预设形状碰撞
     * @param shape 预设形状类型
     */
    public void generatePresetShape(PresetShape shape) {
        if (!project.hasSpriteSheet()) {
            return;
        }

        SpriteSheet ss = project.getSpriteSheet();
        int frameWidth = ss.getFrameWidth();
        int frameHeight = ss.getFrameHeight();

        List<Point2D> vertices = generateShapeVertices(shape, frameWidth, frameHeight);
        CollisionPolygon polygon = new CollisionPolygon(currentCollisionType, vertices);

        addCollision(polygon);
    }

    /**
     * 生成形状顶点
     */
    private List<Point2D> generateShapeVertices(PresetShape shape, int width, int height) {
        List<Point2D> vertices = new ArrayList<>();
        double centerX = width / 2.0;
        double centerY = height / 2.0;
        double size = Math.min(width, height) * 0.8;

        switch (shape) {
            case RECTANGLE:
                double halfW = size / 2;
                double halfH = size / 2;
                vertices.add(new Point2D(centerX - halfW, centerY - halfH));
                vertices.add(new Point2D(centerX + halfW, centerY - halfH));
                vertices.add(new Point2D(centerX + halfW, centerY + halfH));
                vertices.add(new Point2D(centerX - halfW, centerY + halfH));
                break;

            case CIRCLE_APPROX:
                // 正八边形近似圆形
                int sides = 8;
                double radius = size / 2;
                for (int i = 0; i < sides; i++) {
                    double angle = 2 * Math.PI * i / sides;
                    double x = centerX + radius * Math.cos(angle);
                    double y = centerY + radius * Math.sin(angle);
                    vertices.add(new Point2D(x, y));
                }
                break;

            case TRIANGLE:
                vertices.add(new Point2D(centerX, centerY - size / 2));
                vertices.add(new Point2D(centerX + size / 2, centerY + size / 2));
                vertices.add(new Point2D(centerX - size / 2, centerY + size / 2));
                break;

            case DIAMOND:
                vertices.add(new Point2D(centerX, centerY - size / 2));
                vertices.add(new Point2D(centerX + size / 2, centerY));
                vertices.add(new Point2D(centerX, centerY + size / 2));
                vertices.add(new Point2D(centerX - size / 2, centerY));
                break;
        }

        return vertices;
    }

    /**
     * 获取当前帧的碰撞数据
     */
    public FrameCollisions getCurrentFrameCollisions() {
        return project.getFrameCollision(project.getCurrentFrameIndex());
    }

    /**
     * 获取当前帧指定类型的碰撞多边形列表
     */
    public List<CollisionPolygon> getCollisions(CollisionType type) {
        FrameCollisions fc = getCurrentFrameCollisions();
        if (fc == null) {
            return new ArrayList<>();
        }
        return type == CollisionType.HITBOX ? fc.getHitboxes() : fc.getAttackboxes();
    }

    /**
     * 获取选中多边形
     */
    public CollisionPolygon getSelectedPolygon() {
        List<CollisionPolygon> polygons = getCollisions(currentCollisionType);
        if (selectedPolygonIndex >= 0 && selectedPolygonIndex < polygons.size()) {
            return polygons.get(selectedPolygonIndex);
        }
        return null;
    }

    /**
     * 检查当前帧是否有碰撞数据
     */
    public boolean hasCollisions() {
        FrameCollisions fc = getCurrentFrameCollisions();
        return fc != null && fc.hasCollisions();
    }

    /**
     * 通知碰撞变更
     */
    private void notifyCollisionChanged() {
        if (collisionChangeListener != null) {
            collisionChangeListener.onCollisionChanged();
        }
    }

    /**
     * 通知碰撞类型变更
     */
    private void notifyCollisionTypeChanged() {
        if (collisionChangeListener != null) {
            collisionChangeListener.onCollisionTypeChanged(currentCollisionType);
        }
    }

    /**
     * 通知编辑模式变更
     */
    private void notifyEditModeChanged() {
        if (collisionChangeListener != null) {
            collisionChangeListener.onEditModeChanged(editMode);
        }
    }

    /**
     * 通知选择变更
     */
    private void notifySelectionChanged() {
        if (collisionChangeListener != null) {
            collisionChangeListener.onSelectionChanged(selectedPolygonIndex, selectedVertexIndex);
        }
    }

    /**
     * 碰撞变更监听器接口
     */
    public interface CollisionChangeListener {
        void onCollisionChanged();
        void onCollisionTypeChanged(CollisionType type);
        void onEditModeChanged(CollisionEditMode mode);
        void onSelectionChanged(int polygonIndex, int vertexIndex);
    }

    /**
     * 碰撞编辑模式
     */
    public enum CollisionEditMode {
        VIEW,       // 查看模式
        EDIT,       // 编辑模式（可拖拽顶点）
        ADD         // 添加模式（点击添加顶点）
    }
}