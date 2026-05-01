package com.previewer.view.dialog;

/**
 * 导出结果数据类
 */
public class ExportResult {
    private final String exportDir;
    private final String characterName;

    public ExportResult(String exportDir, String characterName) {
        this.exportDir = exportDir;
        this.characterName = characterName;
    }

    public String getExportDir() { return exportDir; }
    public String getCharacterName() { return characterName; }
}