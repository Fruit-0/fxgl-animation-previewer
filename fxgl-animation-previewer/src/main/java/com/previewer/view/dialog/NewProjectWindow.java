package com.previewer.view.dialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.util.Optional;

/**
 * 新建项目窗口（简化版）
 * 仅设置项目名称和保存路径，创建后直接进入主界面
 * 精灵图片在主界面的「精灵分割配置」中选择
 */
public class NewProjectWindow {
    private final Stage ownerStage;
    private final Stage dialogStage;
    private NewProjectResult result;

    private TextField projectNameField;
    private TextField projectPathField;

    private static final double BUTTON_HEIGHT = 40;
    private static final double INPUT_WIDTH = 400;

    public NewProjectWindow(Stage owner) {
        this.ownerStage = owner;
        this.dialogStage = new Stage();
        this.result = null;

        dialogStage.setTitle("新建项目");
        dialogStage.initOwner(owner);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initStyle(StageStyle.UTILITY);
        dialogStage.setResizable(false);

        initializeUI();
    }

    private void initializeUI() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #2b2b2b;");

        // 标题
        Label titleLabel = new Label("新建项目");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        // 项目名称行
        HBox nameRow = new HBox(15);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label("项目名称:");
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-min-width: 80px;");
        projectNameField = new TextField("Untitled");
        projectNameField.setPrefWidth(INPUT_WIDTH);
        projectNameField.setStyle("-fx-font-size: 14px;");
        nameRow.getChildren().addAll(nameLabel, projectNameField);

        // 项目路径行
        HBox pathRow = new HBox(15);
        pathRow.setAlignment(Pos.CENTER_LEFT);
        Label pathLabel = new Label("保存路径:");
        pathLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-min-width: 80px;");
        projectPathField = new TextField();
        projectPathField.setPrefWidth(INPUT_WIDTH - 80);
        projectPathField.setEditable(false);
        projectPathField.setPromptText("点击浏览选择保存目录...");
        projectPathField.setStyle("-fx-font-size: 14px;");

        Button browseBtn = new Button("浏览");
        browseBtn.setStyle("-fx-background-color: #4a9eff; -fx-text-fill: white; -fx-font-size: 14px;");
        browseBtn.setPrefHeight(BUTTON_HEIGHT);
        browseBtn.setOnAction(e -> browseProjectPath());
        pathRow.getChildren().addAll(pathLabel, projectPathField, browseBtn);

        // 提示信息
        Label tipLabel = new Label("项目创建后，请在主界面的「精灵分割配置」中选择精灵图片");
        tipLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");
        tipLabel.setWrapText(true);

        // 底部按钮行
        HBox buttonRow = new HBox(20);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.setPadding(new Insets(25, 0, 0, 0));

        Button cancelBtn = new Button("取消");
        cancelBtn.setStyle("-fx-font-size: 14px;");
        cancelBtn.setPrefHeight(BUTTON_HEIGHT);
        cancelBtn.setPrefWidth(100);
        cancelBtn.setOnAction(e -> {
            result = null;
            dialogStage.close();
        });

        Button createBtn = new Button("创建项目");
        createBtn.setStyle("-fx-background-color: #4a9eff; -fx-text-fill: white; -fx-font-size: 14px;");
        createBtn.setPrefHeight(BUTTON_HEIGHT);
        createBtn.setPrefWidth(120);
        createBtn.setDisable(true);
        createBtn.setOnAction(e -> {
            String name = projectNameField.getText().trim();
            if (name.isEmpty()) name = "Untitled";

            String basePath = projectPathField.getText();
            if (!basePath.isEmpty()) {
                // 在目标目录内创建项目文件夹
                File projectDir = new File(basePath, name);
                if (!projectDir.exists()) {
                    boolean created = projectDir.mkdirs();
                    if (!created) {
                        // 提示用户创建失败
                        Alert alert = new Alert(Alert.AlertType.ERROR);
                        alert.setTitle("创建失败");
                        alert.setHeaderText(null);
                        alert.setContentText("无法创建项目文件夹: " + projectDir.getAbsolutePath());
                        alert.initOwner(dialogStage);
                        alert.showAndWait();
                        return;
                    }
                }

                // 项目文件路径：项目文件夹内/项目名.json
                String projectFilePath = new File(projectDir, name + ".json").getAbsolutePath();
                result = new NewProjectResult(name, projectFilePath);
                dialogStage.close();
            }
        });

        projectPathField.textProperty().addListener((obs, old, newVal) -> {
            createBtn.setDisable(newVal.isEmpty());
        });

        buttonRow.getChildren().addAll(cancelBtn, createBtn);

        // 组装
        root.getChildren().addAll(titleLabel, nameRow, pathRow, tipLabel, buttonRow);

        // 设置场景 - 不指定固定高度，让 sizeToScene 自动计算
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        dialogStage.setScene(scene);
        dialogStage.sizeToScene();  // 自动调整窗口大小以适应内容
    }

    public Optional<NewProjectResult> showAndWait() {
        dialogStage.showAndWait();
        return Optional.ofNullable(result);
    }

    private void browseProjectPath() {
        DirectoryChooser dc = new DirectoryChooser();
        dc.setTitle("选择项目保存目录");
        dc.setInitialDirectory(new File(System.getProperty("user.home")));

        File dir = dc.showDialog(dialogStage);
        if (dir != null) {
            projectPathField.setText(dir.getAbsolutePath());
        }
    }
}