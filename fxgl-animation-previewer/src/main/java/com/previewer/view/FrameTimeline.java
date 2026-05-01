package com.previewer.view;

import com.previewer.controller.FrameController;
import com.previewer.model.AnimationGroup;
import com.previewer.model.Project;
import com.previewer.model.SpriteSheet;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * 帧时间轴
 * 横向帧缩略图列表，支持帧选择、替换
 */
public class FrameTimeline extends HBox {
    private final Project project;
    private final FrameController frameController;

    private HBox frameContainer;
    private ScrollPane scrollPane;
    private List<FrameThumbnail> thumbnails;

    private static final int THUMBNAIL_SIZE = 64;
    private static final int THUMBNAIL_MARGIN = 2;

    public FrameTimeline(Project project, FrameController frameController) {
        this.project = project;
        this.frameController = frameController;
        this.thumbnails = new java.util.ArrayList<>();

        initializeUI();
        refresh();
    }

    /**
     * 初始化UI
     */
    private void initializeUI() {
        setSpacing(5);
        setPadding(new Insets(5));
        setAlignment(Pos.CENTER_LEFT);
        setStyle("-fx-background-color: #2b2b2b;");

        // 导航按钮
        Button prevBtn = new Button("◀");
        prevBtn.setTooltip(new Tooltip("上一帧"));
        prevBtn.setOnAction(e -> frameController.previousFrame());

        Button nextBtn = new Button("▶");
        nextBtn.setTooltip(new Tooltip("下一帧"));
        nextBtn.setOnAction(e -> frameController.nextFrame());

        // 帧容器
        frameContainer = new HBox();
        frameContainer.setSpacing(THUMBNAIL_MARGIN);
        frameContainer.setPadding(new Insets(2));
        frameContainer.setAlignment(Pos.CENTER_LEFT);

        scrollPane = new ScrollPane(frameContainer);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setPrefHeight(THUMBNAIL_SIZE + 30);
        HBox.setHgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(prevBtn, scrollPane, nextBtn);
    }

    /**
     * 刷新帧时间轴
     */
    public void refresh() {
        frameContainer.getChildren().clear();
        thumbnails.clear();

        if (!project.hasSpriteSheet()) {
            Label emptyLabel = new Label("请导入精灵表单");
            emptyLabel.setStyle("-fx-text-fill: #888;");
            frameContainer.getChildren().add(emptyLabel);
            return;
        }

        SpriteSheet ss = project.getSpriteSheet();
        int totalFrames = ss.getTotalFrames();
        int currentFrame = project.getCurrentFrameIndex();

        for (int i = 0; i < totalFrames; i++) {
            FrameThumbnail thumbnail = new FrameThumbnail(i);
            thumbnail.setSelected(i == currentFrame);

            // 检查是否有碰撞数据
            boolean hasCollision = project.hasFrameCollision(i);
            thumbnail.setHasCollision(hasCollision);

            // 检查是否被替换
            boolean isModified = project.isFrameModified(i);
            thumbnail.setModified(isModified);

            thumbnails.add(thumbnail);
            frameContainer.getChildren().add(thumbnail);
        }

        // 添加动画分组指示条
        addAnimationGroupIndicators();
    }

    /**
     * 添加动画分组指示条
     */
    private void addAnimationGroupIndicators() {
        List<AnimationGroup> animations = project.getAnimations();
        if (animations.isEmpty()) {
            return;
        }

        // 在帧下方添加动画分组颜色条
        // 简化实现：在状态栏显示当前帧所属的动画分组
    }

    /**
     * 帧缩略图组件
     */
    private class FrameThumbnail extends VBox {
        private final int frameIndex;
        private ImageView imageView;
        private Label indexLabel;
        private boolean selected = false;

        public FrameThumbnail(int frameIndex) {
            this.frameIndex = frameIndex;

            initializeUI();
            setupListeners();
        }

        private void initializeUI() {
            setSpacing(2);
            setAlignment(Pos.CENTER);
            setStyle("-fx-background-color: #444; -fx-border-radius: 3; -fx-background-radius: 3;");
            setPadding(new Insets(2));

            // 帧图像
            imageView = new ImageView();
            imageView.setFitWidth(THUMBNAIL_SIZE);
            imageView.setFitHeight(THUMBNAIL_SIZE);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(false); // 保持像素清晰

            SpriteSheet ss = project.getSpriteSheet();
            Image frameImage = ss.getFrameImage(frameIndex);
            if (frameImage != null) {
                imageView.setImage(frameImage);
            }

            // 帧索引标签
            indexLabel = new Label(String.valueOf(frameIndex));
            indexLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");

            getChildren().addAll(imageView, indexLabel);
        }

        private void setupListeners() {
            setOnMouseClicked(this::onMouseClicked);
        }

        private void onMouseClicked(MouseEvent event) {
            if (event.getButton() == MouseButton.PRIMARY) {
                if (event.getClickCount() == 1) {
                    // 单击：选择帧
                    frameController.selectFrame(frameIndex);
                } else if (event.getClickCount() == 2) {
                    // 双击：替换帧图片
                    showReplaceFrameDialog();
                }
            }
        }

        /**
         * 显示替换帧对话框
         */
        private void showReplaceFrameDialog() {
            javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
            chooser.setTitle("替换帧图片");
            chooser.getExtensionFilters().addAll(
                new javafx.stage.FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.bmp"),
                new javafx.stage.FileChooser.ExtensionFilter("所有文件", "*.*")
            );

            javafx.stage.Window window = getScene().getWindow();
            java.io.File file = chooser.showOpenDialog(window);
            if (file != null) {
                // 直接在Project上操作
                project.setModifiedFrame(frameIndex, file.getAbsolutePath());

                com.previewer.service.ImageService imageService = new com.previewer.service.ImageService();
                javafx.scene.image.Image newImage = imageService.loadFrameImage(file.getAbsolutePath());
                if (newImage != null && project.hasSpriteSheet()) {
                    project.getSpriteSheet().setFrameImage(frameIndex, newImage);
                    imageView.setImage(newImage);
                }
            }
        }

        /**
         * 设置选中状态
         */
        public void setSelected(boolean selected) {
            this.selected = selected;
            if (selected) {
                setStyle("-fx-background-color: #5588ff; -fx-border-color: #88aaff; -fx-border-width: 2; " +
                         "-fx-border-radius: 3; -fx-background-radius: 3;");
                indexLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
            } else {
                setStyle("-fx-background-color: #444; -fx-border-radius: 3; -fx-background-radius: 3;");
                indexLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
            }
        }

        /**
         * 设置是否有碰撞数据
         */
        public void setHasCollision(boolean hasCollision) {
            if (hasCollision) {
                // 添加碰撞标记（绿色圆点）
                imageView.setStyle("-fx-border-color: #44ff44; -fx-border-width: 1;");
            } else {
                imageView.setStyle("-fx-border-width: 0;");
            }
        }

        /**
         * 设置是否被替换
         */
        public void setModified(boolean modified) {
            if (modified) {
                indexLabel.setStyle(indexLabel.getStyle() + "-fx-background-color: #ff8844;");
            }
        }

        /**
         * 获取帧索引
         */
        public int getFrameIndex() {
            return frameIndex;
        }
    }
}