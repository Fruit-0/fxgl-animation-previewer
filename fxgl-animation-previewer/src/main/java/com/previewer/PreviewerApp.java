package com.previewer;

import com.previewer.controller.MainController;
import com.previewer.view.MainWindow;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * FXGL Animation Previewer 应用入口
 */
public class PreviewerApp extends Application {
    private MainController mainController;
    private MainWindow mainWindow;
    private AnimationTimer animationTimer;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        // 初始化控制器
        mainController = new MainController();

        // 创建主窗口
        mainWindow = new MainWindow(primaryStage, mainController);

        // 创建动画计时器（用于动画播放）
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // 更新动画播放状态
                updateAnimationPlayback();
            }
        };
        animationTimer.start();

        // 设置窗口最大化（全屏显示）
        primaryStage.setMaximized(true);

        // 显示窗口
        mainWindow.show();
    }

    /**
     * 更新动画播放
     */
    private void updateAnimationPlayback() {
        // 由FrameController处理动画播放逻辑
    }

    @Override
    public void stop() throws Exception {
        // 停止动画计时器
        if (animationTimer != null) {
            animationTimer.stop();
        }

        // 检查是否有未保存的更改，提示用户保存
        if (mainController.hasUnsavedChanges()) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("保存提示");
            alert.setHeaderText("项目 \"" + mainController.getProject().getName() + "\" 有未保存的更改");
            alert.setContentText("是否保存更改？");

            ButtonType saveButton = new ButtonType("保存", ButtonBar.ButtonData.YES);
            ButtonType discardButton = new ButtonType("不保存", ButtonBar.ButtonData.NO);
            ButtonType cancelButton = new ButtonType("取消", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(saveButton, discardButton, cancelButton);
            alert.initOwner(primaryStage);

            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent()) {
                if (result.get() == saveButton) {
                    // 保存项目
                    if (mainController.getProject().getProjectFilePath() == null ||
                        mainController.getProject().getProjectFilePath().isEmpty()) {
                        // 需要用户选择保存路径，让 MainWindow 处理
                        Platform.runLater(() -> {
                            // 由于无法直接调用 MainWindow 的方法，这里简单处理
                            // 实际项目中可以通过回调或其他方式处理
                            mainController.saveProject();
                        });
                    } else {
                        mainController.saveProject();
                    }
                } else if (result.get() == cancelButton) {
                    // 用户取消关闭，阻止应用退出
                    return;
                }
                // discardButton: 直接退出，不保存
            }
        }

        super.stop();
    }

    /**
     * 主入口
     */
    public static void main(String[] args) {
        launch(args);
    }
}