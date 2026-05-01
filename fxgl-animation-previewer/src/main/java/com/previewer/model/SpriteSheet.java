package com.previewer.model;

import javafx.beans.property.*;
import javafx.scene.image.Image;
import java.util.ArrayList;
import java.util.List;

/**
 * 精灵表单数据
 * 存储精灵表单的切分参数和帧图像缓存
 */
public class SpriteSheet {
    private final StringProperty originalPath = new SimpleStringProperty();
    private final StringProperty mergedPath = new SimpleStringProperty();
    private final IntegerProperty frameWidth = new SimpleIntegerProperty(32);
    private final IntegerProperty frameHeight = new SimpleIntegerProperty(32);
    private final IntegerProperty cols = new SimpleIntegerProperty(1);
    private final IntegerProperty rows = new SimpleIntegerProperty(1);
    private final IntegerProperty totalFrames = new SimpleIntegerProperty(1);

    // 间距属性
    private final IntegerProperty horizontalSpacing = new SimpleIntegerProperty(0);  // 横向间距
    private final IntegerProperty verticalSpacing = new SimpleIntegerProperty(0);    // 纵向间距

    // 帧图像缓存（不保存到JSON）
    private transient List<Image> frameImages;

    /**
     * 默认构造器
     */
    public SpriteSheet() {
        this.frameImages = new ArrayList<>();
    }

    /**
     * 构造器
     * @param originalPath 原始精灵表单路径
     * @param frameWidth 帧宽度
     * @param frameHeight 帧高度
     * @param cols 列数
     * @param rows 行数
     */
    public SpriteSheet(String originalPath, int frameWidth, int frameHeight, int cols, int rows) {
        this(originalPath, frameWidth, frameHeight, cols, rows, 0, 0);
    }

    /**
     * 完整构造器（支持间距）
     */
    public SpriteSheet(String originalPath, int frameWidth, int frameHeight, int cols, int rows,
                       int horizontalSpacing, int verticalSpacing) {
        this.originalPath.set(originalPath);
        this.frameWidth.set(frameWidth);
        this.frameHeight.set(frameHeight);
        this.cols.set(cols);
        this.rows.set(rows);
        this.horizontalSpacing.set(horizontalSpacing);
        this.verticalSpacing.set(verticalSpacing);
        this.totalFrames.set(cols * rows);
        this.frameImages = new ArrayList<>();
    }

    // Property getters
    public StringProperty originalPathProperty() { return originalPath; }
    public StringProperty mergedPathProperty() { return mergedPath; }
    public IntegerProperty frameWidthProperty() { return frameWidth; }
    public IntegerProperty frameHeightProperty() { return frameHeight; }
    public IntegerProperty colsProperty() { return cols; }
    public IntegerProperty rowsProperty() { return rows; }
    public IntegerProperty totalFramesProperty() { return totalFrames; }
    public IntegerProperty horizontalSpacingProperty() { return horizontalSpacing; }
    public IntegerProperty verticalSpacingProperty() { return verticalSpacing; }

    // Value getters
    public String getOriginalPath() { return originalPath.get(); }
    public String getMergedPath() { return mergedPath.get(); }
    public int getFrameWidth() { return frameWidth.get(); }
    public int getFrameHeight() { return frameHeight.get(); }
    public int getCols() { return cols.get(); }
    public int getRows() { return rows.get(); }
    public int getTotalFrames() { return totalFrames.get(); }
    public int getHorizontalSpacing() { return horizontalSpacing.get(); }
    public int getVerticalSpacing() { return verticalSpacing.get(); }

    // Setters
    public void setOriginalPath(String path) { originalPath.set(path); }
    public void setMergedPath(String path) { mergedPath.set(path); }
    public void setFrameWidth(int width) { frameWidth.set(width); }
    public void setFrameHeight(int height) { frameHeight.set(height); }
    public void setCols(int cols) { this.cols.set(cols); }
    public void setRows(int rows) { this.rows.set(rows); }
    public void setTotalFrames(int total) { totalFrames.set(total); }
    public void setHorizontalSpacing(int spacing) { horizontalSpacing.set(spacing); }
    public void setVerticalSpacing(int spacing) { verticalSpacing.set(spacing); }

    /**
     * 获取帧图像缓存
     */
    public List<Image> getFrameImages() {
        return frameImages;
    }

    /**
     * 设置帧图像缓存
     */
    public void setFrameImages(List<Image> images) {
        this.frameImages.clear();
        this.frameImages.addAll(images);
    }

    /**
     * 获取指定帧的图像
     */
    public Image getFrameImage(int index) {
        if (index >= 0 && index < frameImages.size()) {
            return frameImages.get(index);
        }
        return null;
    }

    /**
     * 替换指定帧的图像
     */
    public void setFrameImage(int index, Image image) {
        if (index >= 0 && index < frameImages.size()) {
            frameImages.set(index, image);
        }
    }

    /**
     * 清空帧图像缓存
     */
    public void clearFrameImages() {
        frameImages.clear();
    }

    /**
     * 检查是否已加载帧图像
     */
    public boolean hasFrameImages() {
        return !frameImages.isEmpty();
    }

    /**
     * 更新总帧数（基于cols和rows）
     */
    public void updateTotalFrames() {
        totalFrames.set(cols.get() * rows.get());
    }

    /**
     * 计算需要的总宽度（包含间距）
     */
    public int getTotalWidth() {
        return cols.get() * frameWidth.get() + (cols.get() - 1) * horizontalSpacing.get();
    }

    /**
     * 计算需要的总高度（包含间距）
     */
    public int getTotalHeight() {
        return rows.get() * frameHeight.get() + (rows.get() - 1) * verticalSpacing.get();
    }

    @Override
    public String toString() {
        return "SpriteSheet{" +
                "path='" + getOriginalPath() + '\'' +
                ", size=" + getFrameWidth() + "x" + getFrameHeight() +
                ", cols=" + getCols() +
                ", rows=" + getRows() +
                ", spacing=(" + getHorizontalSpacing() + "," + getVerticalSpacing() + ")" +
                ", total=" + getTotalFrames() +
                '}';
    }
}