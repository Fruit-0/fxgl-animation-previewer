package com.previewer.view;

import com.previewer.controller.CollisionController;
import com.previewer.controller.CollisionController.CollisionEditMode;
import com.previewer.model.*;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * 预览画布
 * 显示当前帧图像，支持缩放、碰撞叠加显示、顶点拖拽
 */
public class PreviewCanvas extends VBox {
    private final Project project;
    private final CollisionController collisionController;

    private Canvas canvas;
    private double zoomLevel = 1.0;
    private static final double MIN_ZOOM = 0.25;
    private static final double MAX_ZOOM = 8.0;
    private static final double ZOOM_STEP = 0.25;

    // 碰撞颜色配置
    private static final Color HITBOX_COLOR = Color.rgb(0, 100, 255, 0.3);
    private static final Color HITBOX_STROKE_COLOR = Color.rgb(0, 100, 255, 1.0);
    private static final Color ATTACKBOX_COLOR = Color.rgb(255, 50, 50, 0.3);
    private static final Color ATTACKBOX_STROKE_COLOR = Color.rgb(255, 50, 50, 1.0);
    private static final Color VERTEX_COLOR = Color.rgb(50, 255, 50, 1.0);
    private static final Color SELECTED_VERTEX_COLOR = Color.rgb(255, 255, 0, 1.0);
    private static final double VERTEX_RADIUS = 4.0;

    // 编辑模式
    private CollisionEditMode editMode = CollisionEditMode.VIEW;

    // 拖拽状态
    private boolean isDraggingVertex = false;
    private int dragPolygonIndex = -1;
    private int dragVertexIndex = -1;
    private Point2D dragStartPos;

    public PreviewCanvas(Project project, CollisionController collisionController) {
        this.project = project;
        this.collisionController = collisionController;

        initializeUI();
        setupListeners();
        refresh();
    }

    /**
     * 初始化UI
     */
    private void initializeUI() {
        setStyle("-fx-background-color: #333;");

        // 创建缩放控制按钮
        HBox zoomControls = new HBox(5);
        zoomControls.setStyle("-fx-padding: 5;");

        Button zoomOutBtn = new Button("-");
        zoomOutBtn.setTooltip(new Tooltip("缩小"));
        zoomOutBtn.setOnAction(e -> zoomOut());

        Label zoomLabel = new Label("100%");
        zoomLabel.setStyle("-fx-text-fill: white; -fx-min-width: 60; -fx-alignment: center;");

        Button zoomInBtn = new Button("+");
        zoomInBtn.setTooltip(new Tooltip("放大"));
        zoomInBtn.setOnAction(e -> zoomIn());

        Button resetBtn = new Button("重置");
        resetBtn.setTooltip(new Tooltip("重置缩放"));
        resetBtn.setOnAction(e -> resetZoom());

        zoomControls.getChildren().addAll(zoomOutBtn, zoomLabel, zoomInBtn, resetBtn);

        // 创建画布
        canvas = new Canvas();
        canvas.setStyle("-fx-background-color: #444;");
        VBox.setVgrow(canvas, Priority.ALWAYS);

        // 绑定zoomLabel到zoomLevel
        zoomLevelProperty().addListener((obs, old, newVal) -> {
            zoomLabel.setText(String.format("%.0f%%", newVal.doubleValue() * 100));
        });

        getChildren().addAll(zoomControls, canvas);

        // 响应窗口大小变化 - 使用 ChangeListener 并检查尺寸变化阈值
        widthProperty().addListener((obs, old, newWidth) -> {
            if (newWidth != null && Math.abs(newWidth.doubleValue() - canvas.getWidth()) > 5) {
                resizeCanvas();
            }
        });
        heightProperty().addListener((obs, old, newHeight) -> {
            if (newHeight != null && Math.abs(newHeight.doubleValue() - getHeight()) > 5) {
                resizeCanvas();
            }
        });
    }

    /**
     * 设置监听器
     */
    private void setupListeners() {
        canvas.setOnMousePressed(this::onMousePressed);
        canvas.setOnMouseReleased(this::onMouseReleased);
        canvas.setOnMouseDragged(this::onMouseDragged);
        canvas.setOnMouseMoved(this::onMouseMoved);
        canvas.setOnScroll(this::onScroll);
    }

    /**
     * 缩放级别属性（用于绑定）
     */
    private javafx.beans.property.DoubleProperty zoomLevelProperty() {
        return new javafx.beans.property.SimpleDoubleProperty(zoomLevel);
    }

    /**
     * 调整画布大小
     */
    private void resizeCanvas() {
        double newWidth = getWidth();
        double newHeight = getHeight() - 50;  // 减去 zoomControls 高度

        // 检查尺寸有效且变化足够大
        if (newWidth > 0 && newHeight > 0 &&
            !Double.isNaN(newWidth) && !Double.isNaN(newHeight) &&
            (Math.abs(canvas.getWidth() - newWidth) > 1 || Math.abs(canvas.getHeight() - newHeight) > 1)) {
            canvas.setWidth(newWidth);
            canvas.setHeight(newHeight);
            refresh();
        }
    }

    /**
     * 刷新画布内容
     */
    public void refresh() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // 绘制背景
        gc.setFill(Color.rgb(68, 68, 68));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (!project.hasSpriteSheet()) {
            drawPlaceholder(gc);
            return;
        }

        SpriteSheet ss = project.getSpriteSheet();
        int frameIndex = project.getCurrentFrameIndex();
        Image frameImage = ss.getFrameImage(frameIndex);

        if (frameImage == null) {
            drawPlaceholder(gc);
            return;
        }

        // 计算绘制位置（居中）
        double frameWidth = ss.getFrameWidth() * zoomLevel;
        double frameHeight = ss.getFrameHeight() * zoomLevel;
        double offsetX = (canvas.getWidth() - frameWidth) / 2;
        double offsetY = (canvas.getHeight() - frameHeight) / 2;

        // 绘制帧图像
        gc.drawImage(frameImage, offsetX, offsetY, frameWidth, frameHeight);

        // 绘制碰撞区域
        drawCollisions(gc, offsetX, offsetY, zoomLevel);
    }

    /**
     * 绘制占位符
     */
    private void drawPlaceholder(GraphicsContext gc) {
        gc.setFill(Color.rgb(100, 100, 100));
        gc.fillText("无帧图像", canvas.getWidth() / 2 - 30, canvas.getHeight() / 2);
    }

    /**
     * 绘制碰撞区域
     */
    private void drawCollisions(GraphicsContext gc, double offsetX, double offsetY, double zoom) {
        FrameCollisions fc = project.getFrameCollision(project.getCurrentFrameIndex());
        if (fc == null) {
            return;
        }

        // 绘制被攻击碰撞区域（蓝色）
        for (int i = 0; i < fc.getHitboxes().size(); i++) {
            CollisionPolygon poly = fc.getHitboxes().get(i);
            drawPolygon(gc, poly, HITBOX_COLOR, HITBOX_STROKE_COLOR, offsetX, offsetY, zoom, i);
        }

        // 绘制攻击碰撞区域（红色）
        for (int i = 0; i < fc.getAttackboxes().size(); i++) {
            CollisionPolygon poly = fc.getAttackboxes().get(i);
            drawPolygon(gc, poly, ATTACKBOX_COLOR, ATTACKBOX_STROKE_COLOR, offsetX, offsetY, zoom, i);
        }

        // 绘制选中顶点
        if (collisionController.getSelectedPolygonIndex() >= 0 &&
            collisionController.getSelectedVertexIndex() >= 0) {
            CollisionPolygon selectedPoly = collisionController.getSelectedPolygon();
            if (selectedPoly != null) {
                int vertexIdx = collisionController.getSelectedVertexIndex();
                if (vertexIdx < selectedPoly.getVertexCount()) {
                    Point2D vertex = selectedPoly.getVertices().get(vertexIdx);
                    double vx = offsetX + vertex.getX() * zoom;
                    double vy = offsetY + vertex.getY() * zoom;

                    gc.setFill(SELECTED_VERTEX_COLOR);
                    gc.fillOval(vx - VERTEX_RADIUS * 1.5, vy - VERTEX_RADIUS * 1.5,
                                VERTEX_RADIUS * 3, VERTEX_RADIUS * 3);
                }
            }
        }
    }

    /**
     * 绘制多边形
     */
    private void drawPolygon(GraphicsContext gc, CollisionPolygon poly, Color fillColor,
                             Color strokeColor, double offsetX, double offsetY, double zoom,
                             int polygonIndex) {
        List<Point2D> vertices = poly.getVertices();
        if (vertices.size() < 3) {
            return;
        }

        double[] xPoints = new double[vertices.size()];
        double[] yPoints = new double[vertices.size()];

        for (int i = 0; i < vertices.size(); i++) {
            Point2D v = vertices.get(i);
            xPoints[i] = offsetX + v.getX() * zoom;
            yPoints[i] = offsetY + v.getY() * zoom;
        }

        // 填充
        gc.setFill(fillColor);
        gc.fillPolygon(xPoints, yPoints, vertices.size());

        // 边框
        gc.setStroke(strokeColor);
        gc.setLineWidth(2);
        gc.strokePolygon(xPoints, yPoints, vertices.size());

        // 绘制顶点
        boolean isSelectedPolygon = (collisionController.getSelectedPolygonIndex() == polygonIndex &&
                                     poly.getType() == collisionController.getCurrentCollisionType());

        for (int i = 0; i < vertices.size(); i++) {
            Point2D v = vertices.get(i);
            double vx = offsetX + v.getX() * zoom;
            double vy = offsetY + v.getY() * zoom;

            if (isSelectedPolygon && i == collisionController.getSelectedVertexIndex()) {
                gc.setFill(SELECTED_VERTEX_COLOR);
            } else {
                gc.setFill(VERTEX_COLOR);
            }

            gc.fillOval(vx - VERTEX_RADIUS, vy - VERTEX_RADIUS,
                        VERTEX_RADIUS * 2, VERTEX_RADIUS * 2);
        }
    }

    /**
     * 鼠标按下事件
     */
    private void onMousePressed(MouseEvent event) {
        if (!project.hasSpriteSheet()) {
            return;
        }

        Point2D canvasPos = new Point2D(event.getX(), event.getY());
        Point2D framePos = canvasToFramePos(canvasPos);

        if (event.getButton() == MouseButton.PRIMARY) {
            if (editMode == CollisionEditMode.ADD) {
                // 添加顶点
                collisionController.addVertex(framePos);
            } else if (editMode == CollisionEditMode.EDIT) {
                // 检查是否点击了顶点
                VertexHitResult hit = findVertexAt(canvasPos);
                if (hit != null) {
                    collisionController.selectVertex(hit.polygonIndex, hit.vertexIndex);
                    isDraggingVertex = true;
                    dragPolygonIndex = hit.polygonIndex;
                    dragVertexIndex = hit.vertexIndex;
                    dragStartPos = framePos;
                } else {
                    // 检查是否点击了多边形
                    PolygonHitResult polyHit = findPolygonAt(framePos);
                    if (polyHit != null) {
                        collisionController.selectPolygon(polyHit.polygonIndex);
                    } else {
                        collisionController.clearSelection();
                    }
                }
            } else {
                // VIEW模式：可以选择但不可编辑
                VertexHitResult hit = findVertexAt(canvasPos);
                if (hit != null) {
                    collisionController.selectVertex(hit.polygonIndex, hit.vertexIndex);
                }
            }
        } else if (event.getButton() == MouseButton.SECONDARY) {
            // 右键删除顶点
            if (editMode == CollisionEditMode.EDIT) {
                VertexHitResult hit = findVertexAt(canvasPos);
                if (hit != null) {
                    collisionController.selectVertex(hit.polygonIndex, hit.vertexIndex);
                    collisionController.deleteVertex();
                }
            }
        }

        refresh();
    }

    /**
     * 鼠标释放事件
     */
    private void onMouseReleased(MouseEvent event) {
        isDraggingVertex = false;
        dragPolygonIndex = -1;
        dragVertexIndex = -1;
    }

    /**
     * 鼠标拖拽事件
     */
    private void onMouseDragged(MouseEvent event) {
        if (!isDraggingVertex || editMode != CollisionEditMode.EDIT) {
            return;
        }

        Point2D canvasPos = new Point2D(event.getX(), event.getY());
        Point2D framePos = canvasToFramePos(canvasPos);

        // 实时更新顶点位置（拖拽过程中）
        collisionController.moveVertex(framePos);
        refresh();
    }

    /**
     * 鼠标移动事件
     */
    private void onMouseMoved(MouseEvent event) {
        Point2D canvasPos = new Point2D(event.getX(), event.getY());

        if (editMode == CollisionEditMode.EDIT) {
            VertexHitResult hit = findVertexAt(canvasPos);
            if (hit != null) {
                canvas.setCursor(Cursor.HAND);
            } else {
                canvas.setCursor(Cursor.DEFAULT);
            }
        } else if (editMode == CollisionEditMode.ADD) {
            canvas.setCursor(Cursor.CROSSHAIR);
        } else {
            canvas.setCursor(Cursor.DEFAULT);
        }
    }

    /**
     * 滚轮事件（缩放）
     */
    private void onScroll(javafx.scene.input.ScrollEvent event) {
        if (event.getDeltaY() > 0) {
            zoomIn();
        } else if (event.getDeltaY() < 0) {
            zoomOut();
        }
        event.consume();  // 阻止事件传播到父级
    }

    /**
     * 画布坐标转换为帧坐标
     */
    private Point2D canvasToFramePos(Point2D canvasPos) {
        SpriteSheet ss = project.getSpriteSheet();
        double frameWidth = ss.getFrameWidth() * zoomLevel;
        double frameHeight = ss.getFrameHeight() * zoomLevel;
        double offsetX = (canvas.getWidth() - frameWidth) / 2;
        double offsetY = (canvas.getHeight() - frameHeight) / 2;

        double frameX = (canvasPos.getX() - offsetX) / zoomLevel;
        double frameY = (canvasPos.getY() - offsetY) / zoomLevel;

        return new Point2D(frameX, frameY);
    }

    /**
     * 查找点击位置的顶点
     */
    private VertexHitResult findVertexAt(Point2D canvasPos) {
        FrameCollisions fc = project.getFrameCollision(project.getCurrentFrameIndex());
        if (fc == null) {
            return null;
        }

        SpriteSheet ss = project.getSpriteSheet();
        double frameWidth = ss.getFrameWidth() * zoomLevel;
        double frameHeight = ss.getFrameHeight() * zoomLevel;
        double offsetX = (canvas.getWidth() - frameWidth) / 2;
        double offsetY = (canvas.getHeight() - frameHeight) / 2;

        CollisionType currentType = collisionController.getCurrentCollisionType();
        List<CollisionPolygon> polygons = currentType == CollisionType.HITBOX ?
            fc.getHitboxes() : fc.getAttackboxes();

        for (int pIdx = 0; pIdx < polygons.size(); pIdx++) {
            CollisionPolygon poly = polygons.get(pIdx);
            for (int vIdx = 0; vIdx < poly.getVertexCount(); vIdx++) {
                Point2D v = poly.getVertices().get(vIdx);
                double vx = offsetX + v.getX() * zoomLevel;
                double vy = offsetY + v.getY() * zoomLevel;

                double dist = Math.sqrt(Math.pow(canvasPos.getX() - vx, 2) +
                                        Math.pow(canvasPos.getY() - vy, 2));
                if (dist <= VERTEX_RADIUS * 2) {
                    VertexHitResult result = new VertexHitResult();
                    result.polygonIndex = pIdx;
                    result.vertexIndex = vIdx;
                    return result;
                }
            }
        }

        return null;
    }

    /**
     * 查找点击位置的多边形
     */
    private PolygonHitResult findPolygonAt(Point2D framePos) {
        FrameCollisions fc = project.getFrameCollision(project.getCurrentFrameIndex());
        if (fc == null) {
            return null;
        }

        CollisionType currentType = collisionController.getCurrentCollisionType();
        List<CollisionPolygon> polygons = currentType == CollisionType.HITBOX ?
            fc.getHitboxes() : fc.getAttackboxes();

        for (int pIdx = 0; pIdx < polygons.size(); pIdx++) {
            CollisionPolygon poly = polygons.get(pIdx);
            if (isPointInPolygon(framePos, poly.getVertices())) {
                PolygonHitResult result = new PolygonHitResult();
                result.polygonIndex = pIdx;
                return result;
            }
        }

        return null;
    }

    /**
     * 检查点是否在多边形内
     */
    private boolean isPointInPolygon(Point2D point, List<Point2D> vertices) {
        if (vertices.size() < 3) {
            return false;
        }

        int n = vertices.size();
        boolean inside = false;

        for (int i = 0, j = n - 1; i < n; j = i++) {
            Point2D vi = vertices.get(i);
            Point2D vj = vertices.get(j);

            if (((vi.getY() > point.getY()) != (vj.getY() > point.getY())) &&
                (point.getX() < (vj.getX() - vi.getX()) * (point.getY() - vi.getY()) /
                 (vj.getY() - vi.getY()) + vi.getX())) {
                inside = !inside;
            }
        }

        return inside;
    }

    /**
     * 放大
     */
    public void zoomIn() {
        zoomLevel = Math.min(MAX_ZOOM, zoomLevel + ZOOM_STEP);
        refresh();
    }

    /**
     * 缩小
     */
    public void zoomOut() {
        zoomLevel = Math.max(MIN_ZOOM, zoomLevel - ZOOM_STEP);
        refresh();
    }

    /**
     * 重置缩放
     */
    public void resetZoom() {
        zoomLevel = 1.0;
        refresh();
    }

    /**
     * 设置编辑模式
     */
    public void setEditMode(CollisionEditMode mode) {
        this.editMode = mode;
        refresh();
    }

    /**
     * 更新选择状态
     */
    public void updateSelection(int polygonIndex, int vertexIndex) {
        refresh();
    }

    /**
     * 顶点命中结果
     */
    private static class VertexHitResult {
        int polygonIndex;
        int vertexIndex;
    }

    /**
     * 多边形命中结果
     */
    private static class PolygonHitResult {
        int polygonIndex;
    }
}