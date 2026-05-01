package com.previewer.view;

import com.previewer.controller.*;
import com.previewer.model.Project;
import com.previewer.view.dialog.ExportDialog;
import com.previewer.view.dialog.NewProjectWindow;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * 主窗口
 * 管理整个应用程序的UI布局和菜单
 */
public class MainWindow {
    private final Stage stage;
    private final MainController mainController;

    private PreviewCanvas previewCanvas;
    private FrameTimeline frameTimeline;
    private PropertyPanel propertyPanel;
    private SpriteSheetConfigPanel spriteSheetConfigPanel;
    private AnimationToolbar animationToolbar;

    private FrameController frameController;
    private CollisionController collisionController;
    private ExportController exportController;

    private Label statusLabel;
    private MenuBar menuBar;
    private VBox mainContent;

    public MainWindow(Stage stage, MainController mainController) {
        this.stage = stage;
        this.mainController = mainController;

        initializeUI();
        setupListeners();
        setupKeyboardShortcuts();
    }

    /**
     * 初始化UI
     */
    private void initializeUI() {
        stage.setTitle("FXGL Animation Previewer");
        stage.setWidth(1280);
        stage.setHeight(900);

        VBox root = new VBox();
        root.setSpacing(0);

        // 菜单栏
        menuBar = createMenuBar();
        root.getChildren().add(menuBar);

        // 主内容区域（初始显示空状态）
        mainContent = new VBox();
        mainContent.setStyle("-fx-background-color: #2b2b2b;");
        VBox.setVgrow(mainContent, Priority.ALWAYS);

        StackPane emptyPlaceholder = new StackPane();
        emptyPlaceholder.setStyle("-fx-background-color: #2b2b2b;");
        Label emptyLabel = new Label("请新建项目 (Ctrl+N)");
        emptyLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 20px;");
        emptyPlaceholder.getChildren().add(emptyLabel);
        VBox.setVgrow(emptyPlaceholder, Priority.ALWAYS);
        mainContent.getChildren().add(emptyPlaceholder);

        root.getChildren().add(mainContent);

        // 状态栏
        statusLabel = new Label("就绪");
        statusLabel.setStyle("-fx-text-fill: #888; -fx-padding: 5; -fx-background-color: #222;");
        root.getChildren().add(statusLabel);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        stage.setScene(scene);
    }

    /**
     * 创建菜单栏
     */
    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // 文件菜单
        Menu fileMenu = new Menu("文件");

        MenuItem newItem = new MenuItem("新建项目");
        newItem.setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN));
        newItem.setOnAction(e -> showNewProjectDialog());

        MenuItem openItem = new MenuItem("打开项目");
        openItem.setAccelerator(new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN));
        openItem.setOnAction(e -> showOpenProjectDialog());

        MenuItem saveItem = new MenuItem("保存项目");
        saveItem.setAccelerator(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN));
        saveItem.setOnAction(e -> saveProject());

        MenuItem saveAsItem = new MenuItem("另存为...");
        saveAsItem.setOnAction(e -> showSaveAsDialog());

        MenuItem exportItem = new MenuItem("导出资源...");
        exportItem.setAccelerator(new KeyCodeCombination(KeyCode.E, KeyCombination.CONTROL_DOWN));
        exportItem.setOnAction(e -> showExportDialog());

        fileMenu.getItems().addAll(newItem, openItem, saveItem, saveAsItem,
                new SeparatorMenuItem(), exportItem);

        // 编辑菜单
        Menu editMenu = new Menu("编辑");

        MenuItem undoItem = new MenuItem("撤销");
        undoItem.setAccelerator(new KeyCodeCombination(KeyCode.Z, KeyCombination.CONTROL_DOWN));
        undoItem.setOnAction(e -> mainController.undo());

        MenuItem redoItem = new MenuItem("重做");
        redoItem.setAccelerator(new KeyCodeCombination(KeyCode.Y, KeyCombination.CONTROL_DOWN));
        redoItem.setOnAction(e -> mainController.redo());

        editMenu.getItems().addAll(undoItem, redoItem);

        // 视图菜单
        Menu viewMenu = new Menu("视图");

        MenuItem zoomInItem = new MenuItem("放大");
        zoomInItem.setAccelerator(new KeyCodeCombination(KeyCode.PLUS, KeyCombination.CONTROL_DOWN));
        zoomInItem.setOnAction(e -> { if (previewCanvas != null) previewCanvas.zoomIn(); });

        MenuItem zoomOutItem = new MenuItem("缩小");
        zoomOutItem.setAccelerator(new KeyCodeCombination(KeyCode.MINUS, KeyCombination.CONTROL_DOWN));
        zoomOutItem.setOnAction(e -> { if (previewCanvas != null) previewCanvas.zoomOut(); });

        MenuItem resetZoomItem = new MenuItem("重置缩放");
        resetZoomItem.setAccelerator(new KeyCodeCombination(KeyCode.DIGIT0, KeyCombination.CONTROL_DOWN));
        resetZoomItem.setOnAction(e -> { if (previewCanvas != null) previewCanvas.resetZoom(); });

        viewMenu.getItems().addAll(zoomInItem, zoomOutItem, resetZoomItem);

        menuBar.getMenus().addAll(fileMenu, editMenu, viewMenu);

        return menuBar;
    }

    /**
     * 设置监听器
     */
    private void setupListeners() {
        mainController.setProjectChangeListener(new MainController.ProjectChangeListener() {
            @Override
            public void onProjectChanged(Project project) {
                if (project != null) {
                    initializeProjectControllers(project);
                    updateMainLayout();
                    updateStatusLabel();
                }
            }

            @Override
            public void onSpriteSheetChanged(Project project) {
                if (frameTimeline != null) frameTimeline.refresh();
                if (previewCanvas != null) previewCanvas.refresh();
                if (animationToolbar != null) animationToolbar.refreshAnimationList();
                updateStatusLabel();
            }

            @Override
            public void onExportRequested() {
                showExportDialog();
            }
        });

        mainController.getUndoManager().setListener((undoCount, redoCount) -> updateStatusLabel());
    }

    /**
     * 初始化项目相关控制器
     */
    private void initializeProjectControllers(Project project) {
        frameController = new FrameController(project, mainController.getUndoManager());
        collisionController = new CollisionController(project, mainController.getUndoManager());
        exportController = new ExportController(project);

        previewCanvas = new PreviewCanvas(project, collisionController);
        frameTimeline = new FrameTimeline(project, frameController);
        propertyPanel = new PropertyPanel(project, frameController, collisionController);
        spriteSheetConfigPanel = new SpriteSheetConfigPanel(stage, project, mainController);
        animationToolbar = new AnimationToolbar(stage, project, frameController);

        setupViewListeners();
    }

    /**
     * 设置视图组件监听器
     */
    private void setupViewListeners() {
        frameController.setFrameChangeListener(new FrameController.FrameChangeListener() {
            @Override
            public void onFrameChanged(int frameIndex) {
                previewCanvas.refresh();
                propertyPanel.updateFrameInfo();
                updateStatusLabel();
            }

            @Override
            public void onAnimationsChanged() {
                propertyPanel.updateAnimationList();
                animationToolbar.refreshAnimationList();
            }
        });

        frameController.setPlaybackListener(new FrameController.AnimationPlaybackListener() {
            @Override
            public void onPlaybackStarted(String animationName) {
                animationToolbar.setPlayingState(true);
            }

            @Override
            public void onPlaybackStopped() {
                animationToolbar.setPlayingState(false);
            }

            @Override
            public void onPlaybackPaused() {
                animationToolbar.setPlayingState(false);
            }

            @Override
            public void onPlaybackResumed() {
                animationToolbar.setPlayingState(true);
            }

            @Override
            public void onFrameEvent(String event) {
                statusLabel.setText("帧事件: " + event);
            }
        });

        collisionController.setCollisionChangeListener(new CollisionController.CollisionChangeListener() {
            @Override
            public void onCollisionChanged() {
                previewCanvas.refresh();
                propertyPanel.updateCollisionInfo();
            }

            @Override
            public void onCollisionTypeChanged(com.previewer.model.CollisionType type) {
                propertyPanel.updateCollisionType(type);
            }

            @Override
            public void onEditModeChanged(CollisionController.CollisionEditMode mode) {
                previewCanvas.setEditMode(mode);
            }

            @Override
            public void onSelectionChanged(int polygonIndex, int vertexIndex) {
                previewCanvas.updateSelection(polygonIndex, vertexIndex);
            }
        });
    }

    /**
     * 设置键盘快捷键
     */
    private void setupKeyboardShortcuts() {
        stage.getScene().addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.isControlDown()) return;

            switch (event.getCode()) {
                case LEFT:
                    if (frameController != null) frameController.previousFrame();
                    break;
                case RIGHT:
                    if (frameController != null) frameController.nextFrame();
                    break;
                case DELETE:
                    if (collisionController != null) collisionController.deleteVertex();
                    break;
                case SPACE:
                    if (frameController != null) {
                        if (frameController.isPlaying()) {
                            frameController.stopAnimation();
                        }
                    }
                    break;
                case ESCAPE:
                    if (frameController != null && frameController.isPlaying()) {
                        frameController.stopAnimation();
                    }
                    break;
            }
        });
    }

    /**
     * 更新主布局
     */
    private void updateMainLayout() {
        mainContent.getChildren().clear();

        Project project = mainController.getProject();

        // 动画工具栏（顶部）
        mainContent.getChildren().add(animationToolbar);

        // 主内容区域
        BorderPane contentPane = new BorderPane();

        // 左侧：精灵分割配置 + 预览画布
        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(10));
        leftPanel.setStyle("-fx-background-color: #333;");

        // 精灵分割配置面板
        TitledPane configPane = new TitledPane("精灵分割配置", spriteSheetConfigPanel);
        configPane.setCollapsible(true);
        configPane.setExpanded(!project.hasSpriteSheet());

        // 预览画布
        VBox previewContainer = new VBox(5);
        previewContainer.setStyle("-fx-background-color: #333; -fx-padding: 5;");
        VBox.setVgrow(previewCanvas, Priority.ALWAYS);
        previewContainer.getChildren().addAll(new Label("预览:"), previewCanvas);

        leftPanel.getChildren().addAll(configPane, previewContainer);
        VBox.setVgrow(previewContainer, Priority.ALWAYS);
        contentPane.setCenter(leftPanel);

        // 右侧：属性面板
        contentPane.setRight(propertyPanel);

        // 底部：帧时间轴
        VBox timelineContainer = new VBox();
        timelineContainer.setPadding(new Insets(5, 10, 5, 10));
        timelineContainer.setStyle("-fx-background-color: #2b2b2b;");
        timelineContainer.getChildren().add(frameTimeline);
        contentPane.setBottom(timelineContainer);

        VBox.setVgrow(contentPane, Priority.ALWAYS);
        mainContent.getChildren().add(contentPane);
    }

    /**
     * 显示新建项目对话框
     * 仅设置项目名称和保存路径，精灵图片在主界面选择
     */
    private void showNewProjectDialog() {
        NewProjectWindow window = new NewProjectWindow(stage);
        window.showAndWait().ifPresent(result -> {
            // 创建项目（直接创建，无需选择精灵图片）
            mainController.newProject(result.getProjectName(), result.getProjectFilePath());
        });
    }

    /**
     * 显示打开项目对话框
     */
    private void showOpenProjectDialog() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("打开项目");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("项目文件", "*.json")
        );

        java.io.File file = chooser.showOpenDialog(stage);
        if (file != null) {
            mainController.openProject(file.getAbsolutePath());
        }
    }

    /**
     * 保存项目
     */
    private void saveProject() {
        if (mainController.getProject() == null) return;

        if (mainController.getProject().getProjectFilePath() == null ||
            mainController.getProject().getProjectFilePath().isEmpty()) {
            showSaveAsDialog();
        } else {
            mainController.saveProject();
        }
    }

    /**
     * 显示另存为对话框
     */
    private void showSaveAsDialog() {
        if (mainController.getProject() == null) return;

        FileChooser chooser = new FileChooser();
        chooser.setTitle("保存项目");
        chooser.setInitialFileName(mainController.getProject().getName() + ".json");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("项目文件", "*.json")
        );

        java.io.File file = chooser.showSaveDialog(stage);
        if (file != null) {
            mainController.saveProjectAs(file.getAbsolutePath());
        }
    }

    /**
     * 显示导出对话框
     */
    private void showExportDialog() {
        if (mainController.getProject() == null || !mainController.getProject().hasSpriteSheet()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("警告");
            alert.setHeaderText("请先完成精灵分割配置");
            alert.showAndWait();
            return;
        }

        ExportDialog dialog = new ExportDialog(stage, mainController.getProject());
        dialog.showAndWait().ifPresent(result -> {
            if (exportController != null) {
                exportController.export(result.getExportDir(), result.getCharacterName());
            }
        });
    }

    /**
     * 更新状态栏
     */
    private void updateStatusLabel() {
        StringBuilder sb = new StringBuilder();

        Project project = mainController.getProject();
        if (project != null) {
            sb.append("项目: ").append(project.getName());
            if (project.hasSpriteSheet()) {
                sb.append(" | 帧: ").append(project.getCurrentFrameIndex() + 1)
                  .append("/").append(project.getTotalFrames());
            }
        } else {
            sb.append("未加载项目");
        }

        int undoCount = mainController.getUndoManager().getUndoCount();
        int redoCount = mainController.getUndoManager().getRedoCount();
        sb.append(" | 撤销: ").append(undoCount).append(" | 重做: ").append(redoCount);

        statusLabel.setText(sb.toString());
    }

    /**
     * 显示窗口
     */
    public void show() {
        stage.show();
    }
}