package com.previewer.service;

import com.previewer.model.SpriteSheet;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 图像服务
 * 处理精灵表单切分、帧替换、图片合并、帧重排等操作
 */
public class ImageService {

    /**
     * 切分精灵表单
     * @param spriteSheet 精灵表单数据
     * @return 切分后的帧图像列表
     */
    public List<Image> splitSpriteSheet(SpriteSheet spriteSheet) {
        if (spriteSheet.getOriginalPath() == null) {
            return new ArrayList<>();
        }

        File file = new File(spriteSheet.getOriginalPath());
        if (!file.exists()) {
            return new ArrayList<>();
        }

        Image spriteImage = new Image(file.toURI().toString());
        return splitImage(spriteImage,
                          spriteSheet.getFrameWidth(),
                          spriteSheet.getFrameHeight(),
                          spriteSheet.getCols(),
                          spriteSheet.getRows(),
                          spriteSheet.getHorizontalSpacing(),
                          spriteSheet.getVerticalSpacing());
    }

    /**
     * 切分图像（支持间距）
     */
    private List<Image> splitImage(Image image, int frameWidth, int frameHeight,
                                   int cols, int rows, int hSpacing, int vSpacing) {
        List<Image> frames = new ArrayList<>();
        PixelReader reader = image.getPixelReader();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                // 计算起始位置（包含间距）
                int x = col * (frameWidth + hSpacing);
                int y = row * (frameHeight + vSpacing);

                // 确保不超出图片边界
                if (x + frameWidth > (int) image.getWidth() ||
                    y + frameHeight > (int) image.getHeight()) {
                    // 创建空白帧或跳过
                    continue;
                }

                WritableImage frame = new WritableImage(frameWidth, frameHeight);
                PixelWriter writer = frame.getPixelWriter();

                for (int py = 0; py < frameHeight; py++) {
                    for (int px = 0; px < frameWidth; px++) {
                        writer.setArgb(px, py, reader.getArgb(x + px, y + py));
                    }
                }

                frames.add(frame);
            }
        }

        return frames;
    }

    /**
     * 切分图像（旧方法，无间距）
     */
    private List<Image> splitImage(Image image, int frameWidth, int frameHeight, int cols, int rows) {
        return splitImage(image, frameWidth, frameHeight, cols, rows, 0, 0);
    }

    /**
     * 加载帧替换图片
     * @param imagePath 图片路径
     * @return 加载的图片
     */
    public Image loadFrameImage(String imagePath) {
        if (imagePath == null) {
            return null;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            return null;
        }

        return new Image(file.toURI().toString());
    }

    /**
     * 加载完整的精灵图片
     * @param imagePath 图片路径
     * @return 加载的图片
     */
    public Image loadFullImage(String imagePath) {
        if (imagePath == null) {
            return null;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            return null;
        }

        return new Image(file.toURI().toString());
    }

    /**
     * 创建合并精灵表单
     * 根据动画分组的帧顺序重排帧图像
     * @param originalFrames 原始帧图像列表
     * @param frameOrder 帧顺序映射（原帧索引 -> 新帧索引）
     * @param frameWidth 帧宽度
     * @param frameHeight 帧高度
     * @param cols 列数
     * @return 合并后的精灵表单图像
     */
    public Image createMergedSpriteSheet(List<Image> originalFrames, Map<Integer, Integer> frameOrder,
                                          int frameWidth, int frameHeight, int cols) {
        int totalFrames = frameOrder.size();
        int rows = (totalFrames + cols - 1) / cols;

        WritableImage merged = new WritableImage(cols * frameWidth, rows * frameHeight);
        PixelWriter writer = merged.getPixelWriter();

        // 按新顺序填充帧
        for (Map.Entry<Integer, Integer> entry : frameOrder.entrySet()) {
            int originalIndex = entry.getKey();
            int newIndex = entry.getValue();

            if (originalIndex >= 0 && originalIndex < originalFrames.size()) {
                Image frame = originalFrames.get(originalIndex);
                if (frame != null) {
                    int newCol = newIndex % cols;
                    int newRow = newIndex / cols;
                    int startX = newCol * frameWidth;
                    int startY = newRow * frameHeight;

                    PixelReader reader = frame.getPixelReader();
                    for (int y = 0; y < frameHeight; y++) {
                        for (int x = 0; x < frameWidth; x++) {
                            if (x < frame.getWidth() && y < frame.getHeight()) {
                                writer.setArgb(startX + x, startY + y, reader.getArgb(x, y));
                            }
                        }
                    }
                }
            }
        }

        return merged;
    }

    /**
     * 保存图像到文件
     * @param image 图像
     * @param outputPath 输出路径
     * @return 是否成功
     */
    public boolean saveImage(Image image, String outputPath) {
        try {
            // 使用JavaFX Swing组件保存图像
            javafx.embed.swing.SwingFXUtils.fromFXImage(image, null);

            Path path = Paths.get(outputPath);
            Files.createDirectories(path.getParent());

            // 保存为PNG格式
            // 注意：这里需要额外的依赖 javafx-swing，已在build.gradle中配置
            javax.imageio.ImageIO.write(
                javafx.embed.swing.SwingFXUtils.fromFXImage(image, null),
                "PNG",
                new File(outputPath)
            );

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 复制原始精灵表单到导出目录
     * @param originalPath 原始路径
     * @param outputPath 输出路径
     * @return 是否成功
     */
    public boolean copyOriginalSpriteSheet(String originalPath, String outputPath) {
        try {
            Path src = Paths.get(originalPath);
            Path dest = Paths.get(outputPath);
            Files.createDirectories(dest.getParent());
            Files.copy(src, dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 创建帧缩略图
     * @param frame 原始帧图像
     * @param thumbnailSize 缩略图尺寸
     * @return 缩略图图像
     */
    public Image createThumbnail(Image frame, int thumbnailSize) {
        double scale = Math.min(
            thumbnailSize / frame.getWidth(),
            thumbnailSize / frame.getHeight()
        );

        int width = (int) (frame.getWidth() * scale);
        int height = (int) (frame.getHeight() * scale);

        WritableImage thumbnail = new WritableImage(width, height);
        PixelReader reader = frame.getPixelReader();
        PixelWriter writer = thumbnail.getPixelWriter();

        // 简单缩放（最近邻插值）
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int srcX = (int) (x / scale);
                int srcY = (int) (y / scale);
                if (srcX < frame.getWidth() && srcY < frame.getHeight()) {
                    writer.setArgb(x, y, reader.getArgb(srcX, srcY));
                }
            }
        }

        return thumbnail;
    }

    /**
     * 计算帧重排顺序
     * @param animations 动画分组列表
     * @param totalFrames 总帧数
     * @return 帧顺序映射（原帧索引 -> 新帧索引）
     */
    public Map<Integer, Integer> calculateFrameOrder(List<com.previewer.model.AnimationGroup> animations, int totalFrames) {
        Map<Integer, Integer> frameOrder = new java.util.HashMap<>();
        int newIndex = 0;

        // 按动画分组顺序分配帧索引
        for (com.previewer.model.AnimationGroup anim : animations) {
            for (int originalIndex : anim.getFrameIndices()) {
                if (originalIndex >= 0 && originalIndex < totalFrames) {
                    frameOrder.put(originalIndex, newIndex);
                    newIndex++;
                }
            }
        }

        // 剩余帧按原始顺序添加
        for (int i = 0; i < totalFrames; i++) {
            if (!frameOrder.containsKey(i)) {
                frameOrder.put(i, newIndex);
                newIndex++;
            }
        }

        return frameOrder;
    }
}