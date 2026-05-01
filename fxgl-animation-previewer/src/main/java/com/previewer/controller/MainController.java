package com.previewer.controller;

import com.previewer.model.Project;
import com.previewer.model.SpriteSheet;
import com.previewer.model.command.UndoManager;
import com.previewer.service.ImageService;
import com.previewer.service.ProjectService;

import java.io.File;
import java.util.List;

/**
 * 主控制器
 * 处理文件操作、撤销重做调度、导出触发
 */
public class MainController {
    private Project project;
    private final UndoManager undoManager;
    private final ProjectService projectService;
    private final ImageService imageService;

    private ProjectChangeListener projectChangeListener;

    public MainController() {
        this.undoManager = new UndoManager();
        this.projectService = new ProjectService();
        this.imageService = new ImageService();
        this.project = null;
    }

    /**
     * 设置项目变更监听器
     */
    public void setProjectChangeListener(ProjectChangeListener listener) {
        this.projectChangeListener = listener;
    }

    /**
     * 获取撤销管理器
     */
    public UndoManager getUndoManager() {
        return undoManager;
    }

    /**
     * 获取当前项目
     */
    public Project getProject() {
        return project;
    }

    /**
     * 新建项目
     * @param name 项目名称
     * @return 是否成功
     */
    public boolean newProject(String name) {
        return newProject(name, null);
    }

    /**
     * 新建项目并指定保存路径
     * @param name 项目名称
     * @param projectFilePath 项目保存路径（可为null）
     * @return 是否成功
     */
    public boolean newProject(String name, String projectFilePath) {
        project = projectService.createNewProject(name);
        if (projectFilePath != null && !projectFilePath.isEmpty()) {
            project.setProjectFilePath(projectFilePath);
        }
        undoManager.clear();
        notifyProjectChanged();
        return true;
    }

    /**
     * 打开项目
     * @param filePath 项目文件路径
     * @return 是否成功
     */
    public boolean openProject(String filePath) {
        Project loaded = projectService.loadProject(filePath);
        if (loaded != null) {
            project = loaded;
            undoManager.clear();

            // 加载帧图像
            if (project.hasSpriteSheet()) {
                List<javafx.scene.image.Image> frames = imageService.splitSpriteSheet(project.getSpriteSheet());
                project.getSpriteSheet().setFrameImages(frames);
            }

            notifyProjectChanged();
            return true;
        }
        return false;
    }

    /**
     * 保存项目
     * @return 是否成功
     */
    public boolean saveProject() {
        if (project == null) {
            return false;
        }

        if (project.getProjectFilePath() == null || project.getProjectFilePath().isEmpty()) {
            return false;
        }

        boolean success = projectService.saveProject(project, project.getProjectFilePath());
        if (success) {
            project.markSaved();
        }
        return success;
    }

    /**
     * 保存项目到指定路径
     * @param filePath 文件路径
     * @return 是否成功
     */
    public boolean saveProjectAs(String filePath) {
        if (project == null) {
            return false;
        }

        boolean success = projectService.saveProject(project, filePath);
        if (success) {
            project.setProjectFilePath(filePath);
            project.markSaved();
        }
        return success;
    }

    /**
     * 检查是否有未保存的更改
     */
    public boolean hasUnsavedChanges() {
        return project != null && project.isDirty();
    }

    /**
     * 导入精灵表单
     * @param imagePath 图片路径
     * @param frameWidth 帧宽度
     * @param frameHeight 帧高度
     * @param cols 列数
     * @param rows 行数
     * @return 是否成功
     */
    public boolean importSpriteSheet(String imagePath, int frameWidth, int frameHeight, int cols, int rows) {
        if (project == null) {
            return false;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            return false;
        }

        SpriteSheet spriteSheet = new SpriteSheet(imagePath, frameWidth, frameHeight, cols, rows);
        List<javafx.scene.image.Image> frames = imageService.splitSpriteSheet(spriteSheet);
        spriteSheet.setFrameImages(frames);

        project.setSpriteSheet(spriteSheet);
        project.setCurrentFrameIndex(0);
        project.updateTimestamp();

        notifySpriteSheetChanged();
        return true;
    }

    /**
     * 导入精灵表单（支持间距）
     */
    public boolean importSpriteSheetWithSpacing(String imagePath, int frameWidth, int frameHeight,
                                                  int cols, int rows, int hSpacing, int vSpacing) {
        if (project == null) {
            return false;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            return false;
        }

        SpriteSheet spriteSheet = new SpriteSheet(imagePath, frameWidth, frameHeight, cols, rows, hSpacing, vSpacing);
        List<javafx.scene.image.Image> frames = imageService.splitSpriteSheet(spriteSheet);
        spriteSheet.setFrameImages(frames);

        project.setSpriteSheet(spriteSheet);
        project.setCurrentFrameIndex(0);
        project.updateTimestamp();

        notifySpriteSheetChanged();
        return true;
    }

    /**
     * 仅加载精灵图片（不分割）
     * 用于新建项目时，分割参数由用户后续配置
     * @param imagePath 图片路径
     * @return 是否成功
     */
    public boolean loadSpriteImage(String imagePath) {
        if (project == null) {
            return false;
        }

        File file = new File(imagePath);
        if (!file.exists()) {
            return false;
        }

        // 创建精灵表单但不分割（使用默认参数）
        SpriteSheet spriteSheet = new SpriteSheet(imagePath, 32, 32, 1, 1);

        // 加载原始图片
        javafx.scene.image.Image fullImage = imageService.loadFullImage(imagePath);
        if (fullImage != null) {
            List<javafx.scene.image.Image> frames = new java.util.ArrayList<>();
            frames.add(fullImage);
            spriteSheet.setFrameImages(frames);
        }

        project.setSpriteSheet(spriteSheet);
        project.setCurrentFrameIndex(0);
        project.updateTimestamp();

        notifySpriteSheetChanged();
        return true;
    }

    /**
     * 撤销
     */
    public void undo() {
        undoManager.undo();
        notifyProjectChanged();
    }

    /**
     * 重做
     */
    public void redo() {
        undoManager.redo();
        notifyProjectChanged();
    }

    /**
     * 检查是否可以撤销
     */
    public boolean canUndo() {
        return undoManager.canUndo();
    }

    /**
     * 检查是否可以重做
     */
    public boolean canRedo() {
        return undoManager.canRedo();
    }

    /**
     * 触发导出
     */
    public void triggerExport() {
        if (projectChangeListener != null) {
            projectChangeListener.onExportRequested();
        }
    }

    /**
     * 通知项目变更
     */
    private void notifyProjectChanged() {
        if (projectChangeListener != null) {
            projectChangeListener.onProjectChanged(project);
        }
    }

    /**
     * 通知精灵表单变更
     */
    private void notifySpriteSheetChanged() {
        if (projectChangeListener != null) {
            projectChangeListener.onSpriteSheetChanged(project);
        }
    }

    /**
     * 项目变更监听器接口
     */
    public interface ProjectChangeListener {
        void onProjectChanged(Project project);
        void onSpriteSheetChanged(Project project);
        void onExportRequested();
    }
}