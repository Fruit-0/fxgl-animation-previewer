package com.previewer.model.command;

import com.previewer.model.Project;
import javafx.scene.image.Image;
import java.io.File;

/**
 * 替换帧图片命令
 */
public class ReplaceFrameCommand implements UndoableCommand {
    private final Project project;
    private final int frameIndex;
    private final String newImagePath;
    private String oldImagePath;
    private Image oldImage;

    public ReplaceFrameCommand(Project project, int frameIndex, String newImagePath) {
        this.project = project;
        this.frameIndex = frameIndex;
        this.newImagePath = newImagePath;
    }

    @Override
    public void execute() {
        // 保存旧值
        oldImagePath = project.getModifiedFramePath(frameIndex);
        if (project.hasSpriteSheet()) {
            oldImage = project.getSpriteSheet().getFrameImage(frameIndex);
        }

        // 设置新值
        project.setModifiedFrame(frameIndex, newImagePath);

        // 加载新图片到帧缓存
        if (project.hasSpriteSheet() && newImagePath != null) {
            File file = new File(newImagePath);
            if (file.exists()) {
                Image newImage = new Image(file.toURI().toString());
                project.getSpriteSheet().setFrameImage(frameIndex, newImage);
            }
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        // 恢复旧图片路径
        if (oldImagePath != null) {
            project.setModifiedFrame(frameIndex, oldImagePath);
        } else {
            project.removeModifiedFrame(frameIndex);
        }

        // 恢复旧图片
        if (project.hasSpriteSheet() && oldImage != null) {
            project.getSpriteSheet().setFrameImage(frameIndex, oldImage);
        }
        project.updateTimestamp();
    }

    @Override
    public String getDescription() {
        return "替换帧" + frameIndex + "图片";
    }
}