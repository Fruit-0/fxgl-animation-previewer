package com.previewer.view.dialog;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.Optional;

/**
 * 导入精灵表单对话框
 */
public class ImportDialog extends Dialog<ImportResult> {
    private final Stage ownerStage;

    private TextField imagePathField;
    private TextField frameWidthField;
    private TextField frameHeightField;
    private TextField colsField;
    private TextField rowsField;
    private ImageView previewImageView;
    private Label totalFramesLabel;
    private Label imageSizeLabel;

    public ImportDialog(Stage owner) {
        this.ownerStage = owner;

        setTitle("导入精灵表单");
        setHeaderText("设置精灵表单参数");
        initOwner(owner);

        initializeUI();
        setupResultConverter();
    }

    /**
     * 初始化UI
     */
    private void initializeUI() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        // 图片路径
        imagePathField = new TextField();
        imagePathField.setPrefWidth(250);
        imagePathField.setEditable(false);
        Button browseBtn = new Button("浏览...");
        browseBtn.setOnAction(e -> browseImage());

        HBox pathRow = new HBox(10, imagePathField, browseBtn);
        pathRow.setAlignment(Pos.CENTER_LEFT);
        grid.add(new Label("图片路径:"), 0, 0);
        grid.add(pathRow, 1, 0);

        // 帧宽度
        frameWidthField = new TextField("32");
        frameWidthField.setPrefWidth(80);
        grid.add(new Label("帧宽度 (像素):"), 0, 1);
        grid.add(frameWidthField, 1, 1);

        // 帧高度
        frameHeightField = new TextField("32");
        frameHeightField.setPrefWidth(80);
        grid.add(new Label("帧高度 (像素):"), 0, 2);
        grid.add(frameHeightField, 1, 2);

        // 列数
        colsField = new TextField("4");
        colsField.setPrefWidth(80);
        colsField.textProperty().addListener((obs, old, newVal) -> updateTotalFrames());
        grid.add(new Label("列数:"), 0, 3);
        grid.add(colsField, 1, 3);

        // 行数
        rowsField = new TextField("2");
        rowsField.setPrefWidth(80);
        rowsField.textProperty().addListener((obs, old, newVal) -> updateTotalFrames());
        grid.add(new Label("行数:"), 0, 4);
        grid.add(rowsField, 1, 4);

        // 总帧数显示
        totalFramesLabel = new Label("总帧数: 8");
        totalFramesLabel.setStyle("-fx-font-weight: bold;");
        grid.add(totalFramesLabel, 0, 5);

        // 图片尺寸显示
        imageSizeLabel = new Label("图片尺寸: 未加载");
        grid.add(imageSizeLabel, 1, 5);

        // 预览图像
        previewImageView = new ImageView();
        previewImageView.setFitWidth(200);
        previewImageView.setFitHeight(200);
        previewImageView.setPreserveRatio(true);

        VBox previewContainer = new VBox(10, new Label("预览:"), previewImageView);
        previewContainer.setAlignment(Pos.CENTER);
        previewContainer.setStyle("-fx-background-color: #444; -fx-padding: 10; -fx-background-radius: 5;");

        HBox content = new HBox(20, grid, previewContainer);
        content.setAlignment(Pos.CENTER_LEFT);

        getDialogPane().setContent(content);

        // 添加按钮
        ButtonType importButtonType = new ButtonType("导入", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(importButtonType, ButtonType.CANCEL);

        // 验证输入
        Button importButton = (Button) getDialogPane().lookupButton(importButtonType);
        importButton.setDisable(true);

        imagePathField.textProperty().addListener((obs, old, newVal) -> {
            importButton.setDisable(newVal.isEmpty() || !new File(newVal).exists());
        });
    }

    /**
     * 设置结果转换器
     */
    private void setupResultConverter() {
        setResultConverter(dialogButton -> {
            if (dialogButton.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                try {
                    String imagePath = imagePathField.getText();
                    int frameWidth = Integer.parseInt(frameWidthField.getText());
                    int frameHeight = Integer.parseInt(frameHeightField.getText());
                    int cols = Integer.parseInt(colsField.getText());
                    int rows = Integer.parseInt(rowsField.getText());

                    return new ImportResult(imagePath, frameWidth, frameHeight, cols, rows);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });
    }

    /**
     * 浏览图片文件
     */
    private void browseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择精灵表单图片");
        chooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.bmp"),
            new FileChooser.ExtensionFilter("所有文件", "*.*")
        );

        File selectedFile = chooser.showOpenDialog(ownerStage);
        if (selectedFile != null) {
            imagePathField.setText(selectedFile.getAbsolutePath());

            // 加载预览图像
            Image previewImage = new Image(selectedFile.toURI().toString());
            previewImageView.setImage(previewImage);

            // 显示图片尺寸
            imageSizeLabel.setText("图片尺寸: " +
                (int) previewImage.getWidth() + " x " +
                (int) previewImage.getHeight() + " 像素");

            // 自动计算切分参数（基于帧宽高）
            autoCalculateParams(previewImage);
        }
    }

    /**
     * 自动计算切分参数
     */
    private void autoCalculateParams(Image image) {
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();

        int frameWidth = Integer.parseInt(frameWidthField.getText());
        int frameHeight = Integer.parseInt(frameHeightField.getText());

        int cols = width / frameWidth;
        int rows = height / frameHeight;

        if (cols > 0 && rows > 0) {
            colsField.setText(String.valueOf(cols));
            rowsField.setText(String.valueOf(rows));
        }
    }

    /**
     * 更新总帧数显示
     */
    private void updateTotalFrames() {
        try {
            int cols = Integer.parseInt(colsField.getText());
            int rows = Integer.parseInt(rowsField.getText());
            totalFramesLabel.setText("总帧数: " + (cols * rows));
        } catch (NumberFormatException e) {
            totalFramesLabel.setText("总帧数: -");
        }
    }

    }