package com.previewer.view.dialog;

import com.previewer.model.Project;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * 动画分组设置对话框
 */
public class AnimationDialog extends Dialog<AnimationResult> {
    private final Stage ownerStage;
    private final Project project;

    private TextField nameField;
    private TextField frameDurationField;
    private CheckBox loopCheckBox;
    private ListView<Integer> frameList;
    private TextArea eventsTextArea;

    public AnimationDialog(Stage owner, Project project) {
        this.ownerStage = owner;
        this.project = project;

        setTitle("动画分组设置");
        setHeaderText("创建或编辑动画分组");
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

        // 基本信息
        GridPane basicGrid = new GridPane();
        basicGrid.setHgap(10);
        basicGrid.setVgap(10);

        // 名称
        nameField = new TextField();
        nameField.setPrefWidth(150);
        basicGrid.add(new Label("动画名称:"), 0, 0);
        basicGrid.add(nameField, 1, 0);

        // 帧时长
        frameDurationField = new TextField("0.1");
        frameDurationField.setPrefWidth(80);
        Label unitLabel = new Label("秒");
        HBox durationRow = new HBox(5, frameDurationField, unitLabel);
        durationRow.setAlignment(Pos.CENTER_LEFT);
        basicGrid.add(new Label("帧时长:"), 0, 1);
        basicGrid.add(durationRow, 1, 1);

        // 循环播放
        loopCheckBox = new CheckBox("循环播放");
        loopCheckBox.setSelected(true);
        basicGrid.add(loopCheckBox, 0, 2, 2, 1);

        content.getChildren().add(basicGrid);

        // 帧列表（可拖拽添加）
        VBox frameSection = new VBox(5);
        frameSection.setStyle("-fx-background-color: #444; -fx-padding: 10; -fx-background-radius: 5;");

        Label frameHeader = new Label("帧列表 (点击添加):");
        frameHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");

        frameList = new ListView<>();
        frameList.setPrefHeight(120);

        HBox frameButtons = new HBox(5);
        Button addFrameBtn = new Button("添加帧");
        addFrameBtn.setOnAction(e -> showAddFrameDialog());
        Button removeFrameBtn = new Button("移除选中");
        removeFrameBtn.setOnAction(e -> removeSelectedFrame());
        Button clearBtn = new Button("清空");
        clearBtn.setOnAction(e -> frameList.getItems().clear());
        frameButtons.getChildren().addAll(addFrameBtn, removeFrameBtn, clearBtn);

        frameSection.getChildren().addAll(frameHeader, frameList, frameButtons);
        content.getChildren().add(frameSection);

        // 帧事件（可选）
        VBox eventsSection = new VBox(5);
        Label eventsHeader = new Label("帧事件 (可选):");
        eventsHeader.setStyle("-fx-text-fill: #888;");
        eventsTextArea = new TextArea();
        eventsTextArea.setPrefHeight(60);
        eventsTextArea.setPromptText("格式: 帧索引:事件名，如 5:attack_hit, 7:attack_end");
        eventsSection.getChildren().addAll(eventsHeader, eventsTextArea);
        content.getChildren().add(eventsSection);

        getDialogPane().setContent(content);

        // 添加按钮
        ButtonType saveButtonType = new ButtonType("保存", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        // 验证输入
        Button saveButton = (Button) getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        nameField.textProperty().addListener((obs, old, newVal) -> {
            saveButton.setDisable(newVal.isEmpty() || newVal.trim().isEmpty());
        });
    }

    /**
     * 设置结果转换器
     */
    private void setupResultConverter() {
        setResultConverter(dialogButton -> {
            if (dialogButton.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                try {
                    String name = nameField.getText().trim();
                    double frameDuration = Double.parseDouble(frameDurationField.getText());
                    boolean loop = loopCheckBox.isSelected();

                    return new AnimationResult(name, frameDuration, loop,
                        frameList.getItems(), parseEvents(eventsTextArea.getText()));
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });
    }

    /**
     * 显示添加帧对话框
     */
    private void showAddFrameDialog() {
        if (!project.hasSpriteSheet()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("警告");
            alert.setHeaderText("请先导入精灵表单");
            alert.showAndWait();
            return;
        }

        // 显示可添加的帧
        ChoiceDialog<Integer> dialog = new ChoiceDialog<>(0);
        dialog.setTitle("添加帧");
        dialog.setHeaderText("选择要添加的帧索引");

        for (int i = 0; i < project.getTotalFrames(); i++) {
            dialog.getItems().add(i);
        }

        dialog.showAndWait().ifPresent(frameIndex -> {
            if (!frameList.getItems().contains(frameIndex)) {
                frameList.getItems().add(frameIndex);
            }
        });
    }

    /**
     * 移除选中的帧
     */
    private void removeSelectedFrame() {
        Integer selected = frameList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            frameList.getItems().remove(selected);
        }
    }

    /**
     * 解析帧事件文本
     */
    private java.util.Map<Integer, String> parseEvents(String text) {
        java.util.Map<Integer, String> events = new java.util.HashMap<>();

        if (text == null || text.trim().isEmpty()) {
            return events;
        }

        String[] pairs = text.split(",");
        for (String pair : pairs) {
            String[] parts = pair.trim().split(":");
            if (parts.length == 2) {
                try {
                    int frameIndex = Integer.parseInt(parts[0].trim());
                    String eventName = parts[1].trim();
                    events.put(frameIndex, eventName);
                } catch (NumberFormatException e) {
                    // 跳过无效格式
                }
            }
        }

        return events;
    }

    }