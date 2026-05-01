package com.previewer.view.dialog;

import com.previewer.controller.ExportController;
import com.previewer.model.Project;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * 导出对话框
 */
public class ExportDialog extends Dialog<ExportResult> {
    private final Stage ownerStage;
    private final Project project;

    private TextField exportDirField;
    private TextField characterNameField;
    private ListView<String> exportFilesList;
    private Label summaryLabel;

    public ExportDialog(Stage owner, Project project) {
        this.ownerStage = owner;
        this.project = project;

        setTitle("导出资源");
        setHeaderText("导出FXGL动画资源文件");
        initOwner(owner);

        initializeUI();
        setupResultConverter();
    }

    /**
     * 初始化UI
     */
    private void initializeUI() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        // 导出目录
        HBox dirRow = new HBox(10);
        dirRow.setAlignment(Pos.CENTER_LEFT);
        exportDirField = new TextField();
        exportDirField.setPrefWidth(300);
        exportDirField.setEditable(false);
        Button browseBtn = new Button("浏览...");
        browseBtn.setOnAction(e -> browseExportDirectory());
        dirRow.getChildren().addAll(new Label("导出目录:"), exportDirField, browseBtn);
        content.getChildren().add(dirRow);

        // 角色名称
        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        characterNameField = new TextField(project.getName());
        characterNameField.setPrefWidth(150);
        nameRow.getChildren().addAll(new Label("角色名称:"), characterNameField);
        content.getChildren().add(nameRow);

        // 导出预览信息
        VBox previewSection = new VBox(5);
        previewSection.setStyle("-fx-background-color: #444; -fx-padding: 10; -fx-background-radius: 5;");

        Label previewHeader = new Label("导出预览:");
        previewHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");

        summaryLabel = new Label();
        summaryLabel.setStyle("-fx-text-fill: #888;");
        updateSummary();

        Label filesHeader = new Label("导出文件列表:");
        filesHeader.setStyle("-fx-text-fill: #888;");

        exportFilesList = new ListView<>();
        exportFilesList.setPrefHeight(100);
        updateExportFilesList();

        previewSection.getChildren().addAll(previewHeader, summaryLabel, filesHeader, exportFilesList);
        content.getChildren().add(previewSection);

        // 说明
        Label noteLabel = new Label("注意：导出的Java代码可直接用于FXGL 21项目");
        noteLabel.setStyle("-fx-text-fill: #aa8844;");
        content.getChildren().add(noteLabel);

        getDialogPane().setContent(content);

        // 添加按钮
        ButtonType exportButtonType = new ButtonType("导出", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(exportButtonType, ButtonType.CANCEL);

        // 验证输入
        Button exportButton = (Button) getDialogPane().lookupButton(exportButtonType);
        exportButton.setDisable(true);

        exportDirField.textProperty().addListener((obs, old, newVal) -> {
            exportButton.setDisable(newVal.isEmpty() || characterNameField.getText().isEmpty());
        });
        characterNameField.textProperty().addListener((obs, old, newVal) -> {
            exportButton.setDisable(newVal.isEmpty() || exportDirField.getText().isEmpty());
            updateExportFilesList();
        });
    }

    /**
     * 设置结果转换器
     */
    private void setupResultConverter() {
        setResultConverter(dialogButton -> {
            if (dialogButton.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                String exportDir = exportDirField.getText();
                String characterName = characterNameField.getText();

                if (!exportDir.isEmpty() && !characterName.isEmpty()) {
                    return new ExportResult(exportDir, characterName);
                }
            }
            return null;
        });
    }

    /**
     * 浏览导出目录
     */
    private void browseExportDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("选择导出目录");

        java.io.File selectedDir = chooser.showDialog(ownerStage);
        if (selectedDir != null) {
            exportDirField.setText(selectedDir.getAbsolutePath());
        }
    }

    /**
     * 更新摘要信息
     */
    private void updateSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("总帧数: ").append(project.getTotalFrames());
        sb.append(" | 动画分组: ").append(project.getAnimationCount());
        sb.append(" | 碰撞帧: ").append(project.getFrameCollisions().size());

        summaryLabel.setText(sb.toString());
    }

    /**
     * 更新导出文件列表
     */
    private void updateExportFilesList() {
        exportFilesList.getItems().clear();

        String name = characterNameField.getText();
        if (!name.isEmpty()) {
            exportFilesList.getItems().add(name.toLowerCase() + "_original.png (原始精灵表单)");
            exportFilesList.getItems().add(name.toLowerCase() + "_merged.png (合并精灵表单)");
            exportFilesList.getItems().add(name + "AnimConfig.java (动画配置类)");
            exportFilesList.getItems().add(name + "Factory.java (Entity工厂类)");
        }
    }

    }