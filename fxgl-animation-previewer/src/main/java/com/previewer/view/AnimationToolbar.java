package com.previewer.view;

import com.previewer.controller.FrameController;
import com.previewer.model.AnimationGroup;
import com.previewer.model.Project;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

/**
 * 动画工具栏
 * 用于管理动画分组：新建、选择、添加帧、调整时间等
 */
public class AnimationToolbar extends HBox {
    private final Stage stage;
    private final Project project;
    private final FrameController frameController;

    private ComboBox<String> animationComboBox;
    private Slider frameDurationSlider;
    private Label frameDurationLabel;
    private Button playButton;
    private Button stopButton;

    public AnimationToolbar(Stage stage, Project project, FrameController frameController) {
        this.stage = stage;
        this.project = project;
        this.frameController = frameController;

        initializeUI();
        refreshAnimationList();
    }

    private void initializeUI() {
        setSpacing(10);
        setPadding(new Insets(5, 10, 5, 10));
        setAlignment(Pos.CENTER_LEFT);
        setStyle("-fx-background-color: #333; -fx-border-color: #222; -fx-border-width: 0 0 1 0;");

        // 新建动画按钮
        Button newAnimBtn = new Button("新建动画");
        newAnimBtn.setStyle("-fx-background-color: #4a9eff; -fx-text-fill: white;");
        newAnimBtn.setOnAction(e -> showNewAnimationDialog());

        // 动画选择下拉框
        animationComboBox = new ComboBox<>();
        animationComboBox.setPromptText("选择动画");
        animationComboBox.setPrefWidth(150);
        animationComboBox.setOnAction(e -> {
            String selected = animationComboBox.getValue();
            if (selected != null) {
                selectAnimation(selected);
            }
        });

        // 编辑动画按钮
        Button editAnimBtn = new Button("编辑");
        editAnimBtn.setOnAction(e -> {
            String selected = animationComboBox.getValue();
            if (selected != null) {
                showEditAnimationDialog(selected);
            }
        });

        // 删除动画按钮
        Button deleteAnimBtn = new Button("删除");
        deleteAnimBtn.setStyle("-fx-background-color: #ff5555; -fx-text-fill: white;");
        deleteAnimBtn.setOnAction(e -> {
            String selected = animationComboBox.getValue();
            if (selected != null) {
                deleteAnimation(selected);
            }
        });

        // 分隔线
        Separator separator1 = new Separator();
        separator1.setOrientation(javafx.geometry.Orientation.VERTICAL);

        // 添加帧到动画
        Button addFrameBtn = new Button("添加帧");
        addFrameBtn.setTooltip(new Tooltip("将当前帧添加到选中的动画"));
        addFrameBtn.setOnAction(e -> addCurrentFrameToAnimation());

        // 移除帧
        Button removeFrameBtn = new Button("移除帧");
        removeFrameBtn.setTooltip(new Tooltip("从选中动画移除当前帧"));
        removeFrameBtn.setOnAction(e -> removeCurrentFrameFromAnimation());

        // 分隔线
        Separator separator2 = new Separator();
        separator2.setOrientation(javafx.geometry.Orientation.VERTICAL);

        // 帧时长调节
        Label durationLabel = new Label("帧时长:");
        frameDurationSlider = new Slider(50, 500, 100);
        frameDurationSlider.setPrefWidth(100);
        frameDurationSlider.setShowTickLabels(true);
        frameDurationSlider.setShowTickMarks(true);
        frameDurationSlider.setMajorTickUnit(100);
        frameDurationSlider.valueProperty().addListener((obs, old, newVal) -> {
            frameDurationLabel.setText(newVal.intValue() + "ms");
            updateCurrentFrameDuration(newVal.intValue());
        });

        frameDurationLabel = new Label("100ms");
        frameDurationLabel.setStyle("-fx-text-fill: #888;");

        // 分隔线
        Separator separator3 = new Separator();
        separator3.setOrientation(javafx.geometry.Orientation.VERTICAL);

        // 播放控制
        playButton = new Button("▶ 播放");
        playButton.setStyle("-fx-background-color: #55aa55; -fx-text-fill: white;");
        playButton.setOnAction(e -> playAnimation());

        stopButton = new Button("⏹ 停止");
        stopButton.setOnAction(e -> stopAnimation());
        stopButton.setDisable(true);

        // 循环播放复选框
        CheckBox loopCheckBox = new CheckBox("循环");
        loopCheckBox.setSelected(true);
        loopCheckBox.setOnAction(e -> frameController.setLooping(loopCheckBox.isSelected()));

        getChildren().addAll(
            newAnimBtn,
            animationComboBox,
            editAnimBtn,
            deleteAnimBtn,
            separator1,
            addFrameBtn,
            removeFrameBtn,
            separator2,
            durationLabel,
            frameDurationSlider,
            frameDurationLabel,
            separator3,
            playButton,
            stopButton,
            loopCheckBox
        );
    }

    /**
     * 刷新动画列表
     */
    public void refreshAnimationList() {
        animationComboBox.getItems().clear();
        List<AnimationGroup> animations = project.getAnimations();
        for (AnimationGroup anim : animations) {
            animationComboBox.getItems().add(anim.getName());
        }
        if (!animations.isEmpty()) {
            animationComboBox.getSelectionModel().selectFirst();
        }
    }

    /**
     * 显示新建动画对话框
     */
    private void showNewAnimationDialog() {
        TextInputDialog dialog = new TextInputDialog("Animation_" + (project.getAnimationCount() + 1));
        dialog.setTitle("新建动画");
        dialog.setHeaderText("输入动画名称");
        dialog.setContentText("名称:");
        dialog.initOwner(stage);

        dialog.showAndWait().ifPresent(name -> {
            if (!name.trim().isEmpty()) {
                frameController.createAnimation(name.trim());
                refreshAnimationList();
                animationComboBox.setValue(name.trim());
            }
        });
    }

    /**
     * 显示编辑动画对话框
     */
    private void showEditAnimationDialog(String animName) {
        AnimationGroup anim = project.getAnimationByName(animName);
        if (anim == null) return;

        // 显示动画信息对话框
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("编辑动画: " + animName);
        dialog.setHeaderText("动画帧数: " + anim.getFrameCount() + " | 总时长: " + anim.getTotalDuration() + "ms");
        dialog.initOwner(stage);

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        // 显示帧列表
        ListView<String> frameList = new ListView<>();
        for (int frameIndex : anim.getFrameIndices()) {
            frameList.getItems().add("帧 " + frameIndex + " - " + anim.getFrameDuration(frameIndex) + "ms");
        }

        content.getChildren().addAll(new Label("帧列表:"), frameList);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait();
    }

    /**
     * 选择动画
     */
    private void selectAnimation(String animName) {
        AnimationGroup anim = project.getAnimationByName(animName);
        if (anim != null) {
            frameController.selectAnimation(anim);
        }
    }

    /**
     * 删除动画
     */
    private void deleteAnimation(String animName) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("删除动画");
        confirm.setHeaderText("确定删除动画 \"" + animName + "\"？");
        confirm.initOwner(stage);

        confirm.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                AnimationGroup anim = project.getAnimationByName(animName);
                if (anim != null) {
                    project.removeAnimation(anim);
                    refreshAnimationList();
                }
            }
        });
    }

    /**
     * 添加当前帧到选中的动画
     */
    private void addCurrentFrameToAnimation() {
        String selectedAnim = animationComboBox.getValue();
        if (selectedAnim == null) {
            showAlert("提示", "请先选择一个动画分组。");
            return;
        }

        int currentFrame = project.getCurrentFrameIndex();
        AnimationGroup anim = project.getAnimationByName(selectedAnim);
        if (anim != null) {
            // 检查是否已包含该帧
            if (anim.containsFrame(currentFrame)) {
                showAlert("提示", "该动画已包含当前帧。");
                return;
            }

            int duration = (int) frameDurationSlider.getValue();
            anim.addFrame(currentFrame, duration);
            showAlert("成功", "已将帧 " + currentFrame + " 添加到动画 \"" + selectedAnim + "\"");
        }
    }

    /**
     * 从选中动画移除当前帧
     */
    private void removeCurrentFrameFromAnimation() {
        String selectedAnim = animationComboBox.getValue();
        if (selectedAnim == null) {
            showAlert("提示", "请先选择一个动画分组。");
            return;
        }

        int currentFrame = project.getCurrentFrameIndex();
        AnimationGroup anim = project.getAnimationByName(selectedAnim);
        if (anim != null) {
            anim.removeFrame(currentFrame);
            showAlert("成功", "已从动画 \"" + selectedAnim + "\" 移除帧 " + currentFrame);
        }
    }

    /**
     * 更新当前选中帧的时长
     */
    private void updateCurrentFrameDuration(int duration) {
        String selectedAnim = animationComboBox.getValue();
        if (selectedAnim == null) return;

        int currentFrame = project.getCurrentFrameIndex();
        AnimationGroup anim = project.getAnimationByName(selectedAnim);
        if (anim != null && anim.containsFrame(currentFrame)) {
            anim.setFrameDuration(currentFrame, duration);
        }
    }

    /**
     * 播放动画
     */
    private void playAnimation() {
        String selectedAnim = animationComboBox.getValue();
        if (selectedAnim == null) {
            showAlert("提示", "请先选择一个动画分组。");
            return;
        }

        AnimationGroup anim = project.getAnimationByName(selectedAnim);
        if (anim == null || anim.getFrameCount() == 0) {
            showAlert("提示", "该动画没有帧数据，请先添加帧。");
            return;
        }

        frameController.playAnimation(anim);
        playButton.setDisable(true);
        stopButton.setDisable(false);
    }

    /**
     * 停止动画
     */
    private void stopAnimation() {
        frameController.stopAnimation();
        playButton.setDisable(false);
        stopButton.setDisable(true);
    }

    /**
     * 设置播放状态
     */
    public void setPlayingState(boolean playing) {
        playButton.setDisable(playing);
        stopButton.setDisable(!playing);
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