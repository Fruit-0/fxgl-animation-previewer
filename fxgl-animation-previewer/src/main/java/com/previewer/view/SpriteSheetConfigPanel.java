package com.previewer.view;

import com.previewer.controller.MainController;
import com.previewer.model.Project;
import com.previewer.model.SpriteSheet;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * 精灵分割配置面板
 * 第一行：选择精灵图片
 * 支持设置行数、列数、帧宽高、间距，实时预览分割效果
 * 预览区域固定尺寸，使用 clip 裁剪确保内容不超出边界
 */
public class SpriteSheetConfigPanel extends VBox {
    private final Stage stage;
    private final Project project;
    private final MainController mainController;

    private Image spriteImage;
    private ImageView imageView;
    private Canvas gridCanvas;
    private StackPane previewContainer;
    private Pane contentPane;  // 用于放置 imageView 和 gridCanvas
    private Scale imageScaleTransform;  // 缓存 Scale 变换，避免频繁创建

    // 第一行：精灵图片选择
    private TextField imagePathField;
    private Button browseBtn;
    private Label imageSizeLabel;

    // 参数输入框
    private TextField colsField;
    private TextField rowsField;
    private TextField frameWidthField;
    private TextField frameHeightField;
    private TextField hSpacingField;
    private TextField vSpacingField;
    private Label totalFramesLabel;

    // 预览缩放和拖动
    private double previewScale = 1.0;
    private double previewOffsetX = 0;
    private double previewOffsetY = 0;
    private Point2D lastMousePos;

    private int imageWidth;
    private int imageHeight;

    // 预览区域高度固定，宽度绑定面板宽度
    private static final double PREVIEW_HEIGHT = 400;

    // 输入框宽度
    private static final double INPUT_WIDTH = 100;

    public SpriteSheetConfigPanel(Stage stage, Project project, MainController mainController) {
        this.stage = stage;
        this.project = project;
        this.mainController = mainController;

        initializeUI();
        loadExistingSpriteImage();
    }

    private void initializeUI() {
        setSpacing(15);
        setPadding(new Insets(15));
        setStyle("-fx-background-color: #2b2b2b;");

        // 第一行：精灵图片选择
        HBox imageSelectRow = new HBox(15);
        imageSelectRow.setAlignment(Pos.CENTER_LEFT);

        Label imageLabel = new Label("精灵图片:");
        imageLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        imagePathField = new TextField();
        imagePathField.setPrefWidth(400);
        imagePathField.setEditable(false);
        imagePathField.setPromptText("点击浏览选择精灵图片...");
        imagePathField.setStyle("-fx-font-size: 14px;");

        browseBtn = new Button("浏览");
        browseBtn.setStyle("-fx-background-color: #4a9eff; -fx-text-fill: white; -fx-font-size: 14px;");
        browseBtn.setOnAction(e -> browseSpriteImage());

        imageSelectRow.getChildren().addAll(imageLabel, imagePathField, browseBtn);

        // 图片尺寸信息
        imageSizeLabel = new Label("图片尺寸: 未选择");
        imageSizeLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 14px;");

        // 参数设置区域
        GridPane paramGrid = new GridPane();
        paramGrid.setHgap(15);
        paramGrid.setVgap(12);
        paramGrid.setPadding(new Insets(10));

        String labelStyle = "-fx-text-fill: white; -fx-font-size: 14px;";
        String inputStyle = "-fx-font-size: 14px;";

        // 列数
        Label colsLabel = new Label("列数:");
        colsLabel.setStyle(labelStyle);
        colsField = new TextField("4");
        colsField.setPrefWidth(INPUT_WIDTH);
        colsField.setStyle(inputStyle);
        colsField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && spriteImage != null) {
                calculateFrameSizeFromGrid();
                updatePreview();
            }
        });
        paramGrid.add(colsLabel, 0, 0);
        paramGrid.add(colsField, 1, 0);

        // 行数
        Label rowsLabel = new Label("行数:");
        rowsLabel.setStyle(labelStyle);
        rowsField = new TextField("2");
        rowsField.setPrefWidth(INPUT_WIDTH);
        rowsField.setStyle(inputStyle);
        rowsField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && spriteImage != null) {
                calculateFrameSizeFromGrid();
                updatePreview();
            }
        });
        paramGrid.add(rowsLabel, 2, 0);
        paramGrid.add(rowsField, 3, 0);

        // 帧宽度
        Label frameWidthLabel = new Label("帧宽度:");
        frameWidthLabel.setStyle(labelStyle);
        frameWidthField = new TextField("32");
        frameWidthField.setPrefWidth(INPUT_WIDTH);
        frameWidthField.setStyle(inputStyle);
        frameWidthField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && spriteImage != null) {
                updatePreview();
                updateTotalFrames();
            }
        });
        Label fwUnit = new Label("像素");
        fwUnit.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        paramGrid.add(frameWidthLabel, 0, 1);
        paramGrid.add(frameWidthField, 1, 1);
        paramGrid.add(fwUnit, 2, 1);

        // 帧高度
        Label frameHeightLabel = new Label("帧高度:");
        frameHeightLabel.setStyle(labelStyle);
        frameHeightField = new TextField("32");
        frameHeightField.setPrefWidth(INPUT_WIDTH);
        frameHeightField.setStyle(inputStyle);
        frameHeightField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && spriteImage != null) {
                updatePreview();
                updateTotalFrames();
            }
        });
        Label fhUnit = new Label("像素");
        fhUnit.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        paramGrid.add(frameHeightLabel, 3, 1);
        paramGrid.add(frameHeightField, 4, 1);
        paramGrid.add(fhUnit, 5, 1);

        // 横向间距
        Label hSpacingLabel = new Label("横向间距:");
        hSpacingLabel.setStyle(labelStyle);
        hSpacingField = new TextField("0");
        hSpacingField.setPrefWidth(INPUT_WIDTH);
        hSpacingField.setStyle(inputStyle);
        hSpacingField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && spriteImage != null) {
                calculateFrameSizeFromGrid();
                updatePreview();
            }
        });
        Label hsUnit = new Label("像素");
        hsUnit.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        paramGrid.add(hSpacingLabel, 0, 2);
        paramGrid.add(hSpacingField, 1, 2);
        paramGrid.add(hsUnit, 2, 2);

        // 纵向间距
        Label vSpacingLabel = new Label("纵向间距:");
        vSpacingLabel.setStyle(labelStyle);
        vSpacingField = new TextField("0");
        vSpacingField.setPrefWidth(INPUT_WIDTH);
        vSpacingField.setStyle(inputStyle);
        vSpacingField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && spriteImage != null) {
                calculateFrameSizeFromGrid();
                updatePreview();
            }
        });
        Label vsUnit = new Label("像素");
        vsUnit.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        paramGrid.add(vSpacingLabel, 3, 2);
        paramGrid.add(vSpacingField, 4, 2);
        paramGrid.add(vsUnit, 5, 2);

        // 总帧数显示
        totalFramesLabel = new Label("总帧数: -");
        totalFramesLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #4a9eff; -fx-font-size: 16px;");
        paramGrid.add(totalFramesLabel, 0, 3, 6, 1);

        // 预览区域 - 宽度绑定面板宽度，高度固定
        imageView = new ImageView();
        imageView.setPreserveRatio(true);
        imageView.setSmooth(false);  // 像素清晰

        // 创建 Scale 变换并缓存，pivot 设为左上角
        imageScaleTransform = new Scale(1.0, 1.0, 0, 0);
        imageView.getTransforms().add(imageScaleTransform);

        gridCanvas = new Canvas();

        // 内容容器，放置 imageView 和 gridCanvas
        contentPane = new Pane();
        contentPane.getChildren().addAll(imageView, gridCanvas);

        previewContainer = new StackPane();
        previewContainer.setStyle("-fx-background-color: #1a1a1a; -fx-border-color: #333; -fx-border-width: 1;");
        previewContainer.setMinHeight(PREVIEW_HEIGHT);
        previewContainer.setPrefHeight(PREVIEW_HEIGHT);
        previewContainer.setMaxHeight(PREVIEW_HEIGHT);
        previewContainer.setAlignment(Pos.CENTER);
        previewContainer.getChildren().add(contentPane);

        // 预览宽度绑定面板宽度（减去 padding）
        // 注意：只更新容器尺寸，不调用 calculateInitialScale() 以避免重置缩放比例
        widthProperty().addListener((obs, old, newWidth) -> {
            double previewWidth = newWidth.doubleValue() - 30;  // 减去左右 padding
            if (previewWidth > 0 && !Double.isNaN(previewWidth)) {
                // 防止循环触发：只在宽度真正变化时更新
                if (Math.abs(previewContainer.getPrefWidth() - previewWidth) > 1.0) {
                    previewContainer.setMinWidth(previewWidth);
                    previewContainer.setPrefWidth(previewWidth);
                    previewContainer.setMaxWidth(previewWidth);
                    contentPane.setMinSize(previewWidth, PREVIEW_HEIGHT);
                    contentPane.setPrefSize(previewWidth, PREVIEW_HEIGHT);
                    contentPane.setMaxSize(previewWidth, PREVIEW_HEIGHT);
                    // 更新 clip 区域
                    Rectangle clip = new Rectangle(previewWidth, PREVIEW_HEIGHT);
                    contentPane.setClip(clip);
                    // 只更新预览，不重置缩放比例
                    if (spriteImage != null) {
                        updatePreview();
                    }
                }
            }
        });

        // 鼠标事件 - 滚轮缩放
        previewContainer.setOnScroll(this::onScroll);

        // 鼠标事件 - 拖动
        previewContainer.setOnMousePressed(this::onMousePressed);
        previewContainer.setOnMouseDragged(this::onMouseDragged);
        previewContainer.setOnMouseReleased(event -> {
            lastMousePos = null;
            previewContainer.setCursor(javafx.scene.Cursor.DEFAULT);
        });

        // 提示信息
        Label tipLabel = new Label("滚轮缩放 | 左键拖动");
        tipLabel.setStyle("-fx-text-fill: #555; -fx-font-size: 12px;");
        StackPane.setAlignment(tipLabel, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(tipLabel, new Insets(8));
        previewContainer.getChildren().add(tipLabel);

        // 未加载图片时的提示
        Label noImageLabel = new Label("请先选择精灵图片");
        noImageLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 16px;");
        StackPane.setAlignment(noImageLabel, Pos.CENTER);
        previewContainer.getChildren().add(noImageLabel);

        // 按钮区域
        HBox buttonRow = new HBox(15);
        buttonRow.setAlignment(Pos.CENTER_RIGHT);
        buttonRow.setPadding(new Insets(10, 0, 0, 0));

        Button resetViewBtn = new Button("重置视图");
        resetViewBtn.setStyle("-fx-font-size: 14px;");
        resetViewBtn.setOnAction(e -> resetView());

        Button applyBtn = new Button("应用分割");
        applyBtn.setStyle("-fx-background-color: #4a9eff; -fx-text-fill: white; -fx-font-size: 14px;");
        applyBtn.setOnAction(e -> applySpriteSheetConfig());

        buttonRow.getChildren().addAll(resetViewBtn, applyBtn);

        // 组装 - 预览区域不使用 VBox.setVgrow，保持固定尺寸
        getChildren().addAll(imageSelectRow, imageSizeLabel, paramGrid, previewContainer, buttonRow);
    }

    /**
     * 加载已存在的精灵图片（打开已有项目时）
     */
    private void loadExistingSpriteImage() {
        if (project.getSpriteSheet() != null && project.getSpriteSheet().getOriginalPath() != null) {
            String imagePath = project.getSpriteSheet().getOriginalPath();
            if (new File(imagePath).exists()) {
                imagePathField.setText(imagePath);
                loadSpriteImage(imagePath);
            }
        }
    }

    /**
     * 浏览选择精灵图片
     */
    private void browseSpriteImage() {
        FileChooser fc = new FileChooser();
        fc.setTitle("选择精灵图片");
        fc.setInitialDirectory(new File(System.getProperty("user.home")));
        fc.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("图片", "*.png", "*.jpg", "*.bmp"),
            new FileChooser.ExtensionFilter("所有", "*.*")
        );

        File file = fc.showOpenDialog(stage);
        if (file != null) {
            imagePathField.setText(file.getAbsolutePath());
            loadSpriteImage(file.getAbsolutePath());
        }
    }

    /**
     * 加载精灵图片并初始化预览
     */
    private void loadSpriteImage(String imagePath) {
        try {
            spriteImage = new Image(new File(imagePath).toURI().toString(), false);
            imageView.setImage(spriteImage);

            // 等待图片加载完成
            if (spriteImage.getProgress() < 1.0) {
                spriteImage.progressProperty().addListener((obs, old, progress) -> {
                    if (progress.doubleValue() >= 1.0) {
                        Platform.runLater(() -> {
                            initializeImageSize();
                        });
                    }
                });
            } else {
                initializeImageSize();
            }
        } catch (Exception e) {
            showAlert("错误", "无法加载图片: " + e.getMessage());
        }
    }

    /**
     * 初始化图片尺寸并更新预览
     */
    private void initializeImageSize() {
        imageWidth = (int) spriteImage.getWidth();
        imageHeight = (int) spriteImage.getHeight();

        imageSizeLabel.setText("图片尺寸: " + imageWidth + " x " + imageHeight + " 像素");

        // 隐藏"请先选择精灵图片"提示
        previewContainer.getChildren().removeIf(node ->
            node instanceof Label && ((Label) node).getText().equals("请先选择精灵图片"));

        autoCalculateGrid();
        calculateInitialScale();
        updatePreview();
    }

    private void autoCalculateGrid() {
        int defaultFrameSize = 32;
        int cols = imageWidth / defaultFrameSize;
        int rows = imageHeight / defaultFrameSize;

        if (cols < 1) cols = 1;
        if (rows < 1) rows = 1;

        colsField.setText(String.valueOf(cols));
        rowsField.setText(String.valueOf(rows));

        calculateFrameSizeFromGrid();
    }

    private void calculateFrameSizeFromGrid() {
        try {
            int cols = Integer.parseInt(colsField.getText());
            int rows = Integer.parseInt(rowsField.getText());
            int hSpacing = Integer.parseInt(hSpacingField.getText());
            int vSpacing = Integer.parseInt(vSpacingField.getText());

            if (cols > 0 && rows > 0 && imageWidth > 0 && imageHeight > 0) {
                int totalHSpacing = (cols - 1) * hSpacing;
                int availableWidth = imageWidth - totalHSpacing;
                int frameWidth = availableWidth / cols;

                int totalVSpacing = (rows - 1) * vSpacing;
                int availableHeight = imageHeight - totalVSpacing;
                int frameHeight = availableHeight / rows;

                if (frameWidth > 0) frameWidthField.setText(String.valueOf(frameWidth));
                if (frameHeight > 0) frameHeightField.setText(String.valueOf(frameHeight));
            }
        } catch (NumberFormatException ignored) {
        }
        updateTotalFrames();
    }

    private void calculateInitialScale() {
        double containerWidth = previewContainer.getWidth();
        // 如果容器宽度无效，使用面板宽度
        if (containerWidth <= 0 || Double.isNaN(containerWidth)) {
            containerWidth = getWidth() - 30;
        }
        // 如果面板宽度也无效，使用默认值
        if (containerWidth <= 0 || Double.isNaN(containerWidth)) {
            containerWidth = 500;  // 默认宽度
        }

        double availableWidth = containerWidth - 20;
        double availableHeight = PREVIEW_HEIGHT - 20;

        double scaleX = availableWidth / imageWidth;
        double scaleY = availableHeight / imageHeight;

        previewScale = Math.min(scaleX, scaleY);
        // 如果图片比预览区域小，不放大
        if (previewScale > 1.0) previewScale = 1.0;

        previewOffsetX = 0;
        previewOffsetY = 0;
    }

    private void updateTotalFrames() {
        try {
            int cols = Integer.parseInt(colsField.getText());
            int rows = Integer.parseInt(rowsField.getText());
            totalFramesLabel.setText("总帧数: " + (cols * rows));
        } catch (NumberFormatException e) {
            totalFramesLabel.setText("总帧数: -");
        }
    }

    private void updatePreview() {
        if (spriteImage == null || imageWidth <= 0) return;

        double containerWidth = previewContainer.getWidth();
        // 检查非法值
        if (containerWidth <= 0 || Double.isNaN(containerWidth) || Double.isNaN(previewScale)) return;

        // 计算缩放后的尺寸
        double scaledWidth = imageWidth * previewScale;
        double scaledHeight = imageHeight * previewScale;

        // 计算居中偏移（基于缩放后尺寸）
        double centerOffsetX = (containerWidth - scaledWidth) / 2.0;
        double centerOffsetY = (PREVIEW_HEIGHT - scaledHeight) / 2.0;

        // 使用缓存的 Scale 变换，直接修改值而不是每次创建新的
        imageScaleTransform.setX(previewScale);
        imageScaleTransform.setY(previewScale);

        // imageView 位置：居中 + 用户拖动偏移
        imageView.setTranslateX(centerOffsetX + previewOffsetX);
        imageView.setTranslateY(centerOffsetY + previewOffsetY);

        // 设置 gridCanvas 尺寸并定位（与 imageView 完全一致）
        gridCanvas.setWidth(scaledWidth);
        gridCanvas.setHeight(scaledHeight);
        gridCanvas.setTranslateX(centerOffsetX + previewOffsetX);
        gridCanvas.setTranslateY(centerOffsetY + previewOffsetY);

        drawGridLines();
    }

    private void drawGridLines() {
        GraphicsContext gc = gridCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        try {
            int frameWidth = Integer.parseInt(frameWidthField.getText());
            int frameHeight = Integer.parseInt(frameHeightField.getText());
            int cols = Integer.parseInt(colsField.getText());
            int rows = Integer.parseInt(rowsField.getText());
            int hSpacing = Integer.parseInt(hSpacingField.getText());
            int vSpacing = Integer.parseInt(vSpacingField.getText());

            double scaledFrameWidth = frameWidth * previewScale;
            double scaledFrameHeight = frameHeight * previewScale;
            double scaledHSpacing = hSpacing * previewScale;
            double scaledVSpacing = vSpacing * previewScale;

            // 绘制分割网格线
            gc.setStroke(Color.web("#5588ff"));
            gc.setLineWidth(1.5);

            for (int col = 0; col <= cols; col++) {
                double x = col * (scaledFrameWidth + scaledHSpacing);
                gc.strokeLine(x, 0, x, gridCanvas.getHeight());
            }

            for (int row = 0; row <= rows; row++) {
                double y = row * (scaledFrameHeight + scaledVSpacing);
                gc.strokeLine(0, y, gridCanvas.getWidth(), y);
            }

            // 绘制帧编号
            gc.setFill(Color.web("#ffffff"));
            gc.setFont(Font.font(14));

            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    int frameIndex = row * cols + col;
                    double textX = col * (scaledFrameWidth + scaledHSpacing) + 5;
                    double textY = row * (scaledFrameHeight + scaledVSpacing) + 16;
                    gc.fillText(String.valueOf(frameIndex), textX, textY);
                }
            }

            // 绘制间距区域（半透明红色标记）
            if (hSpacing > 0 || vSpacing > 0) {
                gc.setFill(Color.rgb(255, 0, 0, 0.15));
                for (int col = 0; col < cols - 1; col++) {
                    double x = (col + 1) * scaledFrameWidth + col * scaledHSpacing;
                    gc.fillRect(x, 0, scaledHSpacing, gridCanvas.getHeight());
                }
                for (int row = 0; row < rows - 1; row++) {
                    double y = (row + 1) * scaledFrameHeight + row * scaledVSpacing;
                    gc.fillRect(0, y, gridCanvas.getWidth(), scaledVSpacing);
                }
            }

        } catch (NumberFormatException ignored) {
            gc.setFill(Color.web("#ff5555"));
            gc.setFont(Font.font(16));
            gc.fillText("请输入有效参数", gridCanvas.getWidth() / 2 - 60, gridCanvas.getHeight() / 2);
        }
    }

    private void onScroll(ScrollEvent event) {
        if (spriteImage == null) return;

        double delta = event.getDeltaY();
        double scaleFactor = delta > 0 ? 1.15 : 0.85;

        double newScale = previewScale * scaleFactor;
        newScale = Math.max(0.1, Math.min(20.0, newScale));

        // 检查非法值
        if (Double.isNaN(newScale) || Double.isInfinite(newScale)) return;

        previewScale = newScale;

        // 缩放后重新限制偏移，确保图片不超出预览区域
        constrainOffset();
        updatePreview();

        event.consume();
    }

    private void onMousePressed(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && spriteImage != null) {
            lastMousePos = new Point2D(event.getX(), event.getY());
            previewContainer.setCursor(javafx.scene.Cursor.MOVE);
        }
    }

    private void onMouseDragged(MouseEvent event) {
        if (lastMousePos != null && event.getButton() == MouseButton.PRIMARY && spriteImage != null) {
            double deltaX = event.getX() - lastMousePos.getX();
            double deltaY = event.getY() - lastMousePos.getY();

            previewOffsetX += deltaX;
            previewOffsetY += deltaY;

            // 限制偏移，确保图片始终在预览区域内
            constrainOffset();

            lastMousePos = new Point2D(event.getX(), event.getY());
            updatePreview();

            event.consume();
        }
    }

    /**
     * 限制偏移，确保图片始终在预览区域内可见
     */
    private void constrainOffset() {
        double containerWidth = previewContainer.getWidth();
        // 检查非法值
        if (containerWidth <= 0 || Double.isNaN(containerWidth) || Double.isNaN(previewScale)) {
            previewOffsetX = 0;
            previewOffsetY = 0;
            return;
        }

        double scaledWidth = imageWidth * previewScale;
        double scaledHeight = imageHeight * previewScale;

        double maxX, maxY;

        // 如果图片比预览区域小，不允许拖动超出边界
        if (scaledWidth <= containerWidth) {
            maxX = 0;
        } else {
            maxX = Math.max(0, (scaledWidth - containerWidth) / 2.0);
        }

        if (scaledHeight <= PREVIEW_HEIGHT) {
            maxY = 0;
        } else {
            maxY = Math.max(0, (scaledHeight - PREVIEW_HEIGHT) / 2.0);
        }

        // 限制偏移在允许范围内
        previewOffsetX = Math.max(-maxX, Math.min(maxX, previewOffsetX));
        previewOffsetY = Math.max(-maxY, Math.min(maxY, previewOffsetY));

        // 确保结果不是 NaN
        if (Double.isNaN(previewOffsetX)) previewOffsetX = 0;
        if (Double.isNaN(previewOffsetY)) previewOffsetY = 0;
    }

    private void resetView() {
        if (spriteImage != null) {
            calculateInitialScale();
            previewOffsetX = 0;
            previewOffsetY = 0;
            updatePreview();
        }
    }

    private void applySpriteSheetConfig() {
        if (spriteImage == null) {
            showAlert("请先选择精灵图片", "点击「浏览」按钮选择精灵图片文件。");
            return;
        }

        try {
            int frameWidth = Integer.parseInt(frameWidthField.getText());
            int frameHeight = Integer.parseInt(frameHeightField.getText());
            int cols = Integer.parseInt(colsField.getText());
            int rows = Integer.parseInt(rowsField.getText());
            int hSpacing = Integer.parseInt(hSpacingField.getText());
            int vSpacing = Integer.parseInt(vSpacingField.getText());

            if (frameWidth <= 0 || frameHeight <= 0 || cols <= 0 || rows <= 0) {
                showAlert("参数无效", "帧宽高和行列数必须为正整数。");
                return;
            }

            if (hSpacing < 0 || vSpacing < 0) {
                showAlert("参数无效", "间距不能为负数。");
                return;
            }

            int totalWidth = cols * frameWidth + (cols - 1) * hSpacing;
            int totalHeight = rows * frameHeight + (rows - 1) * vSpacing;

            if (totalWidth > imageWidth || totalHeight > imageHeight) {
                showAlert("参数超出范围",
                    "所需总尺寸 (" + totalWidth + "x" + totalHeight + ") 超出图片尺寸 (" +
                    imageWidth + "x" + imageHeight + ")。");
                return;
            }

            mainController.importSpriteSheetWithSpacing(
                imagePathField.getText(),
                frameWidth, frameHeight, cols, rows, hSpacing, vSpacing
            );

            showAlert("成功", "精灵分割已应用，共 " + (cols * rows) + " 帧。");

        } catch (NumberFormatException e) {
            showAlert("参数无效", "请输入有效的数字参数。");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.initOwner(stage);
        alert.showAndWait();
    }
}