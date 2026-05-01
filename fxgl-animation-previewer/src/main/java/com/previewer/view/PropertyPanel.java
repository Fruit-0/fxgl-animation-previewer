package com.previewer.view;

import com.previewer.controller.CollisionController;
import com.previewer.controller.FrameController;
import com.previewer.model.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * 属性面板
 * 显示帧信息、动画分组选择、碰撞编辑工具
 */
public class PropertyPanel extends VBox {
    private final Project project;
    private final FrameController frameController;
    private final CollisionController collisionController;

    // 帧信息区
    private Label frameIndexLabel;
    private Label totalFramesLabel;
    private TextField frameDurationField;

    // 动画分组区
    private ComboBox<String> animationComboBox;
    private ListView<Integer> animFrameList;
    private CheckBox loopCheckBox;

    // 碰撞编辑区
    private ComboBox<String> editModeComboBox;
    private ComboBox<String> collisionTypeComboBox;
    private ListView<String> vertexListView;

    public PropertyPanel(Project project, FrameController frameController,
                         CollisionController collisionController) {
        this.project = project;
        this.frameController = frameController;
        this.collisionController = collisionController;

        initializeUI();
        updateFrameInfo();
    }

    /**
     * 初始化UI
     */
    private void initializeUI() {
        setSpacing(10);
        setPadding(new Insets(10));
        setStyle("-fx-background-color: #2b2b2b;");
        setPrefWidth(250);
        setMinWidth(200);

        // 帧信息区
        VBox frameInfoSection = createFrameInfoSection();
        getChildren().add(frameInfoSection);

        // 动画分组区
        VBox animationSection = createAnimationSection();
        getChildren().add(animationSection);

        // 碰撞编辑区
        VBox collisionSection = createCollisionSection();
        getChildren().add(collisionSection);
    }

    /**
     * 创建帧信息区
     */
    private VBox createFrameInfoSection() {
        VBox section = new VBox(5);
        section.setStyle("-fx-background-color: #333; -fx-padding: 10; -fx-background-radius: 5;");

        Label header = new Label("帧信息");
        header.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        HBox indexRow = new HBox(10);
        indexRow.setAlignment(Pos.CENTER_LEFT);
        frameIndexLabel = new Label("当前帧: 0");
        frameIndexLabel.setStyle("-fx-text-fill: #888;");
        totalFramesLabel = new Label("总帧数: 0");
        totalFramesLabel.setStyle("-fx-text-fill: #888;");
        indexRow.getChildren().addAll(frameIndexLabel, totalFramesLabel);

        HBox durationRow = new HBox(10);
        durationRow.setAlignment(Pos.CENTER_LEFT);
        Label durationLabel = new Label("帧时长:");
        durationLabel.setStyle("-fx-text-fill: #888;");
        frameDurationField = new TextField("0.1");
        frameDurationField.setPrefWidth(60);
        frameDurationField.setStyle("-fx-background-color: #444; -fx-text-fill: white;");
        Label unitLabel = new Label("秒");
        unitLabel.setStyle("-fx-text-fill: #888;");
        durationRow.getChildren().addAll(durationLabel, frameDurationField, unitLabel);

        section.getChildren().addAll(header, indexRow, durationRow);
        return section;
    }

    /**
     * 创建动画分组区
     */
    private VBox createAnimationSection() {
        VBox section = new VBox(5);
        section.setStyle("-fx-background-color: #333; -fx-padding: 10; -fx-background-radius: 5;");
        VBox.setVgrow(section, Priority.ALWAYS);

        Label header = new Label("动画分组");
        header.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        HBox animSelectRow = new HBox(10);
        animSelectRow.setAlignment(Pos.CENTER_LEFT);
        animationComboBox = new ComboBox<>();
        animationComboBox.setPrefWidth(150);
        animationComboBox.setStyle("-fx-background-color: #444;");
        Button createAnimBtn = new Button("+");
        createAnimBtn.setStyle("-fx-background-color: #5588ff; -fx-text-fill: white;");
        createAnimBtn.setOnAction(e -> showCreateAnimationDialog());
        Button deleteAnimBtn = new Button("-");
        deleteAnimBtn.setStyle("-fx-background-color: #ff5555; -fx-text-fill: white;");
        deleteAnimBtn.setOnAction(e -> deleteSelectedAnimation());
        animSelectRow.getChildren().addAll(animationComboBox, createAnimBtn, deleteAnimBtn);

        Label framesLabel = new Label("帧列表:");
        framesLabel.setStyle("-fx-text-fill: #888;");

        animFrameList = new ListView<>();
        animFrameList.setPrefHeight(80);
        animFrameList.setStyle("-fx-background-color: #444;");

        HBox loopRow = new HBox(10);
        loopRow.setAlignment(Pos.CENTER_LEFT);
        loopCheckBox = new CheckBox("循环播放");
        loopCheckBox.setStyle("-fx-text-fill: #888;");
        loopRow.getChildren().add(loopCheckBox);

        // 添加帧到动画分组按钮
        HBox addFrameRow = new HBox(5);
        addFrameRow.setAlignment(Pos.CENTER_LEFT);
        Button addCurrentFrameBtn = new Button("添加当前帧");
        addCurrentFrameBtn.setStyle("-fx-background-color: #55aa55; -fx-text-fill: white;");
        addCurrentFrameBtn.setOnAction(e -> addCurrentFrameToAnimation());
        Button removeSelectedFrameBtn = new Button("移除选中帧");
        removeSelectedFrameBtn.setStyle("-fx-background-color: #aa5555; -fx-text-fill: white;");
        removeSelectedFrameBtn.setOnAction(e -> removeSelectedFrameFromAnimation());
        addFrameRow.getChildren().addAll(addCurrentFrameBtn, removeSelectedFrameBtn);

        // 设置监听器
        animationComboBox.setOnAction(e -> updateAnimationDetails());

        section.getChildren().addAll(header, animSelectRow, framesLabel, animFrameList,
                                     loopRow, addFrameRow);
        return section;
    }

    /**
     * 创建碰撞编辑区
     */
    private VBox createCollisionSection() {
        VBox section = new VBox(5);
        section.setStyle("-fx-background-color: #333; -fx-padding: 10; -fx-background-radius: 5;");
        VBox.setVgrow(section, Priority.ALWAYS);

        Label header = new Label("碰撞编辑");
        header.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        // 编辑模式
        HBox modeRow = new HBox(10);
        modeRow.setAlignment(Pos.CENTER_LEFT);
        Label modeLabel = new Label("编辑模式:");
        modeLabel.setStyle("-fx-text-fill: #888;");
        editModeComboBox = new ComboBox<>();
        editModeComboBox.getItems().addAll("查看", "编辑", "添加顶点");
        editModeComboBox.getSelectionModel().select(0);
        editModeComboBox.setStyle("-fx-background-color: #444;");
        modeRow.getChildren().addAll(modeLabel, editModeComboBox);

        // 碰撞类型
        HBox typeRow = new HBox(10);
        typeRow.setAlignment(Pos.CENTER_LEFT);
        Label typeLabel = new Label("碰撞类型:");
        typeLabel.setStyle("-fx-text-fill: #888;");
        collisionTypeComboBox = new ComboBox<>();
        collisionTypeComboBox.getItems().addAll("被攻击碰撞", "攻击碰撞");
        collisionTypeComboBox.getSelectionModel().select(0);
        collisionTypeComboBox.setStyle("-fx-background-color: #444;");
        typeRow.getChildren().addAll(typeLabel, collisionTypeComboBox);

        // 预设形状按钮
        Label presetLabel = new Label("预设形状:");
        presetLabel.setStyle("-fx-text-fill: #888;");

        HBox presetRow = new HBox(5);
        presetRow.setAlignment(Pos.CENTER_LEFT);
        Button rectBtn = new Button("矩形");
        rectBtn.setStyle("-fx-background-color: #4477aa; -fx-text-fill: white;");
        rectBtn.setOnAction(e -> collisionController.generatePresetShape(PresetShape.RECTANGLE));
        Button circleBtn = new Button("圆形");
        circleBtn.setStyle("-fx-background-color: #4477aa; -fx-text-fill: white;");
        circleBtn.setOnAction(e -> collisionController.generatePresetShape(PresetShape.CIRCLE_APPROX));
        Button triangleBtn = new Button("三角");
        triangleBtn.setStyle("-fx-background-color: #4477aa; -fx-text-fill: white;");
        triangleBtn.setOnAction(e -> collisionController.generatePresetShape(PresetShape.TRIANGLE));
        Button diamondBtn = new Button("菱形");
        diamondBtn.setStyle("-fx-background-color: #4477aa; -fx-text-fill: white;");
        diamondBtn.setOnAction(e -> collisionController.generatePresetShape(PresetShape.DIAMOND));
        presetRow.getChildren().addAll(rectBtn, circleBtn, triangleBtn, diamondBtn);

        // 顶点列表
        Label vertexLabel = new Label("顶点列表:");
        vertexLabel.setStyle("-fx-text-fill: #888;");

        vertexListView = new ListView<>();
        vertexListView.setPrefHeight(100);
        vertexListView.setStyle("-fx-background-color: #444;");

        // 删除按钮
        Button deleteVertexBtn = new Button("删除选中顶点");
        deleteVertexBtn.setStyle("-fx-background-color: #ff5555; -fx-text-fill: white;");
        deleteVertexBtn.setOnAction(e -> collisionController.deleteVertex());

        // 设置监听器
        editModeComboBox.setOnAction(e -> {
            String mode = editModeComboBox.getSelectionModel().getSelectedItem();
            switch (mode) {
                case "查看":
                    collisionController.setEditMode(CollisionController.CollisionEditMode.VIEW);
                    break;
                case "编辑":
                    collisionController.setEditMode(CollisionController.CollisionEditMode.EDIT);
                    break;
                case "添加顶点":
                    collisionController.setEditMode(CollisionController.CollisionEditMode.ADD);
                    break;
            }
        });

        collisionTypeComboBox.setOnAction(e -> {
            String type = collisionTypeComboBox.getSelectionModel().getSelectedItem();
            CollisionType collisionType = type.equals("被攻击碰撞") ?
                CollisionType.HITBOX : CollisionType.ATTACKBOX;
            collisionController.setCurrentCollisionType(collisionType);
        });

        section.getChildren().addAll(header, modeRow, typeRow, presetLabel, presetRow,
                                     vertexLabel, vertexListView, deleteVertexBtn);
        return section;
    }

    /**
     * 更新帧信息
     */
    public void updateFrameInfo() {
        int currentFrame = project.getCurrentFrameIndex();
        int totalFrames = project.getTotalFrames();

        frameIndexLabel.setText("当前帧: " + currentFrame);
        totalFramesLabel.setText("总帧数: " + totalFrames);

        // 获取当前动画分组的帧时长（如果有）
        if (!project.getAnimations().isEmpty()) {
            AnimationGroup anim = project.getAnimation(0);
            if (anim != null) {
                frameDurationField.setText(String.valueOf(anim.getFrameDuration()));
            }
        }

        updateCollisionInfo();
    }

    /**
     * 更新动画分组列表
     */
    public void updateAnimationList() {
        animationComboBox.getItems().clear();
        for (AnimationGroup anim : project.getAnimations()) {
            animationComboBox.getItems().add(anim.getName());
        }

        if (!animationComboBox.getItems().isEmpty()) {
            animationComboBox.getSelectionModel().select(0);
            updateAnimationDetails();
        }
    }

    /**
     * 更新动画分组详情
     */
    private void updateAnimationDetails() {
        String selectedName = animationComboBox.getSelectionModel().getSelectedItem();
        if (selectedName == null) {
            return;
        }

        AnimationGroup anim = project.getAnimationByName(selectedName);
        if (anim == null) {
            return;
        }

        animFrameList.getItems().clear();
        for (Integer idx : anim.getFrameIndices()) {
            animFrameList.getItems().add(idx);
        }

        loopCheckBox.setSelected(anim.isLoop());
        frameDurationField.setText(String.valueOf(anim.getFrameDuration()));
    }

    /**
     * 更新碰撞信息
     */
    public void updateCollisionInfo() {
        updateVertexList();
    }

    /**
     * 更新碰撞类型
     */
    public void updateCollisionType(CollisionType type) {
        String typeName = type == CollisionType.HITBOX ? "被攻击碰撞" : "攻击碰撞";
        collisionTypeComboBox.getSelectionModel().select(typeName);
        updateVertexList();
    }

    /**
     * 更新顶点列表
     */
    private void updateVertexList() {
        vertexListView.getItems().clear();

        CollisionPolygon selectedPoly = collisionController.getSelectedPolygon();
        if (selectedPoly != null) {
            for (javafx.geometry.Point2D vertex : selectedPoly.getVertices()) {
                vertexListView.getItems().add(String.format("(%d, %d)",
                    (int) vertex.getX(), (int) vertex.getY()));
            }
        } else {
            // 显示所有碰撞区域的顶点数量
            FrameCollisions fc = project.getFrameCollision(project.getCurrentFrameIndex());
            if (fc != null) {
                vertexListView.getItems().add("被攻击碰撞: " + fc.getHitboxes().size() + " 个");
                vertexListView.getItems().add("攻击碰撞: " + fc.getAttackboxes().size() + " 个");
            } else {
                vertexListView.getItems().add("无碰撞数据");
            }
        }
    }

    /**
     * 显示创建动画对话框
     */
    private void showCreateAnimationDialog() {
        TextInputDialog dialog = new TextInputDialog("new_animation");
        dialog.setTitle("创建动画分组");
        dialog.setHeaderText("输入动画名称");
        dialog.setContentText("名称:");

        dialog.showAndWait().ifPresent(name -> {
            frameController.createAnimation(name);
            updateAnimationList();
        });
    }

    /**
     * 删除选中的动画分组
     */
    private void deleteSelectedAnimation() {
        String selectedName = animationComboBox.getSelectionModel().getSelectedItem();
        if (selectedName == null) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("确认删除");
        confirm.setHeaderText("删除动画分组: " + selectedName);
        confirm.setContentText("是否继续?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                int index = animationComboBox.getSelectionModel().getSelectedIndex();
                frameController.deleteAnimation(index);
                updateAnimationList();
            }
        });
    }

    /**
     * 添加当前帧到动画分组
     */
    private void addCurrentFrameToAnimation() {
        String selectedName = animationComboBox.getSelectionModel().getSelectedItem();
        if (selectedName == null) {
            return;
        }

        int animIndex = animationComboBox.getSelectionModel().getSelectedIndex();
        int frameIndex = project.getCurrentFrameIndex();

        frameController.addFrameToAnimation(animIndex, frameIndex);
        updateAnimationDetails();
    }

    /**
     * 从动画分组移除选中的帧
     */
    private void removeSelectedFrameFromAnimation() {
        Integer selectedFrame = animFrameList.getSelectionModel().getSelectedItem();
        if (selectedFrame == null) {
            return;
        }

        int animIndex = animationComboBox.getSelectionModel().getSelectedIndex();
        frameController.removeFrameFromAnimation(animIndex, selectedFrame);
        updateAnimationDetails();
    }
}