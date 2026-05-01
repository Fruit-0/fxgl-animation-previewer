package com.previewer.view.dialog;

/**
 * 新建项目结果数据类（简化版）
 * 仅包含项目名称和项目文件路径
 * 精灵图片在主界面选择
 */
public class NewProjectResult {
    private final String projectName;
    private final String projectFilePath;

    public NewProjectResult(String projectName, String projectFilePath) {
        this.projectName = projectName;
        this.projectFilePath = projectFilePath;
    }

    public String getProjectName() { return projectName; }
    public String getProjectFilePath() { return projectFilePath; }
}