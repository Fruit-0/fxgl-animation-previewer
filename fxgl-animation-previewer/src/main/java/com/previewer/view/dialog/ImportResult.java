package com.previewer.view.dialog;

/**
 * 导入精灵表单结果数据类
 */
public class ImportResult {
    private final String imagePath;
    private final int frameWidth;
    private final int frameHeight;
    private final int cols;
    private final int rows;

    public ImportResult(String imagePath, int frameWidth, int frameHeight, int cols, int rows) {
        this.imagePath = imagePath;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.cols = cols;
        this.rows = rows;
    }

    public String getImagePath() { return imagePath; }
    public int getFrameWidth() { return frameWidth; }
    public int getFrameHeight() { return frameHeight; }
    public int getCols() { return cols; }
    public int getRows() { return rows; }
}