package com.previewer.controller;

import com.previewer.model.Project;
import com.previewer.service.ExportService;

/**
 * 导出控制器
 * 处理导出流程控制、参数收集
 */
public class ExportController {
    private final Project project;
    private final ExportService exportService;

    private ExportListener exportListener;

    public ExportController(Project project) {
        this.project = project;
        this.exportService = new ExportService();
    }

    /**
     * 设置导出监听器
     */
    public void setExportListener(ExportListener listener) {
        this.exportListener = listener;
    }

    /**
     * 导出项目资源
     * @param exportDir 导出目录
     * @param characterName 角色名称
     * @return 是否成功
     */
    public boolean export(String exportDir, String characterName) {
        if (!canExport()) {
            notifyExportFailed("项目数据不完整，无法导出");
            return false;
        }

        notifyExportStarted();

        boolean success = exportService.exportProject(project, exportDir, characterName);

        if (success) {
            notifyExportCompleted(exportDir, characterName);
        } else {
            notifyExportFailed("导出过程中发生错误");
        }

        return success;
    }

    /**
     * 检查是否可以导出
     */
    public boolean canExport() {
        if (project == null) {
            return false;
        }

        // 必须有精灵表单
        if (!project.hasSpriteSheet()) {
            return false;
        }

        // 必须至少有一个动画分组
        if (project.getAnimations().isEmpty()) {
            return false;
        }

        // 精灵表单必须有帧图像
        if (!project.getSpriteSheet().hasFrameImages()) {
            return false;
        }

        return true;
    }

    /**
     * 获取导出预览信息
     */
    public ExportPreviewInfo getExportPreviewInfo(String exportDir, String characterName) {
        ExportPreviewInfo info = new ExportPreviewInfo();

        info.setExportDirectory(exportDir);
        info.setCharacterName(characterName);
        info.setTotalFrames(project.getTotalFrames());
        info.setAnimationCount(project.getAnimationCount());
        info.setHasCollisions(!project.getFrameCollisions().isEmpty());

        // 计算导出文件列表
        java.util.List<String> files = new java.util.ArrayList<>();
        files.add(characterName.toLowerCase() + "_original.png");
        files.add(characterName.toLowerCase() + "_merged.png");
        files.add(characterName + "AnimConfig.java");
        files.add(characterName + "Factory.java");
        info.setExportFiles(files);

        return info;
    }

    /**
     * 通知导出开始
     */
    private void notifyExportStarted() {
        if (exportListener != null) {
            exportListener.onExportStarted();
        }
    }

    /**
     * 通知导出完成
     */
    private void notifyExportCompleted(String exportDir, String characterName) {
        if (exportListener != null) {
            exportListener.onExportCompleted(exportDir, characterName);
        }
    }

    /**
     * 通知导出失败
     */
    private void notifyExportFailed(String errorMessage) {
        if (exportListener != null) {
            exportListener.onExportFailed(errorMessage);
        }
    }

    /**
     * 导出监听器接口
     */
    public interface ExportListener {
        void onExportStarted();
        void onExportCompleted(String exportDir, String characterName);
        void onExportFailed(String errorMessage);
    }

    /**
     * 导出预览信息
     */
    public static class ExportPreviewInfo {
        private String exportDirectory;
        private String characterName;
        private int totalFrames;
        private int animationCount;
        private boolean hasCollisions;
        private java.util.List<String> exportFiles;

        public String getExportDirectory() { return exportDirectory; }
        public void setExportDirectory(String dir) { this.exportDirectory = dir; }

        public String getCharacterName() { return characterName; }
        public void setCharacterName(String name) { this.characterName = name; }

        public int getTotalFrames() { return totalFrames; }
        public void setTotalFrames(int frames) { this.totalFrames = frames; }

        public int getAnimationCount() { return animationCount; }
        public void setAnimationCount(int count) { this.animationCount = count; }

        public boolean hasCollisions() { return hasCollisions; }
        public void setHasCollisions(boolean has) { this.hasCollisions = has; }

        public java.util.List<String> getExportFiles() { return exportFiles; }
        public void setExportFiles(java.util.List<String> files) { this.exportFiles = files; }
    }
}