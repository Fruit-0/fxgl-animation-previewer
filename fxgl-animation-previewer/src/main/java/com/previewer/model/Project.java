package com.previewer.model;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 项目文件根对象
 * 存储整个项目的所有数据
 */
public class Project {
    private final StringProperty projectName = new SimpleStringProperty("Untitled");
    private final StringProperty projectFilePath = new SimpleStringProperty();
    private final ObjectProperty<SpriteSheet> spriteSheet = new SimpleObjectProperty<>();
    private final ObservableList<AnimationGroup> animations = FXCollections.observableArrayList();
    private final ObservableMap<Integer, FrameCollisions> frameCollisions = FXCollections.observableHashMap();
    private final ObservableMap<Integer, String> modifiedFrames = FXCollections.observableHashMap();
    private final StringProperty createdAt = new SimpleStringProperty();
    private final StringProperty updatedAt = new SimpleStringProperty();

    // 未保存更改标记
    private final BooleanProperty dirty = new SimpleBooleanProperty(false);

    // 当前选中帧索引
    private final IntegerProperty currentFrameIndex = new SimpleIntegerProperty(0);

    /**
     * 默认构造器
     */
    public Project() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        createdAt.set(now);
        updatedAt.set(now);
    }

    /**
     * 构造器
     * @param name 项目名称
     */
    public Project(String name) {
        setName(name);
        String now = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        createdAt.set(now);
        updatedAt.set(now);
    }

    // Property getters
    public StringProperty projectNameProperty() { return projectName; }
    public StringProperty projectFilePathProperty() { return projectFilePath; }
    public ObjectProperty<SpriteSheet> spriteSheetProperty() { return spriteSheet; }
    public StringProperty createdAtProperty() { return createdAt; }
    public StringProperty updatedAtProperty() { return updatedAt; }
    public IntegerProperty currentFrameIndexProperty() { return currentFrameIndex; }
    public BooleanProperty dirtyProperty() { return dirty; }

    // Value getters
    public String getName() { return projectName.get(); }
    public String getProjectFilePath() { return projectFilePath.get(); }
    public SpriteSheet getSpriteSheet() { return spriteSheet.get(); }
    public List<AnimationGroup> getAnimations() { return new ArrayList<>(animations); }
    public Map<Integer, FrameCollisions> getFrameCollisions() { return new HashMap<>(frameCollisions); }
    public Map<Integer, String> getModifiedFrames() { return new HashMap<>(modifiedFrames); }
    public String getCreatedAt() { return createdAt.get(); }
    public String getUpdatedAt() { return updatedAt.get(); }
    public int getCurrentFrameIndex() { return currentFrameIndex.get(); }
    public boolean isDirty() { return dirty.get(); }

    // Observable getters for UI binding
    public ObservableList<AnimationGroup> getObservableAnimations() { return animations; }
    public ObservableMap<Integer, FrameCollisions> getObservableFrameCollisions() { return frameCollisions; }
    public ObservableMap<Integer, String> getObservableModifiedFrames() { return modifiedFrames; }

    // Setters
    public void setName(String name) { projectName.set(name); markDirty(); }
    public void setProjectFilePath(String path) { projectFilePath.set(path); }
    public void setSpriteSheet(SpriteSheet sheet) { spriteSheet.set(sheet); markDirty(); }
    public void setCreatedAt(String time) { createdAt.set(time); }
    public void setUpdatedAt(String time) { updatedAt.set(time); }
    public void setCurrentFrameIndex(int index) { currentFrameIndex.set(index); }
    public void setDirty(boolean value) { dirty.set(value); }

    public void setAnimations(List<AnimationGroup> anims) {
        animations.clear();
        animations.addAll(anims);
    }

    public void setFrameCollisions(Map<Integer, FrameCollisions> collisions) {
        frameCollisions.clear();
        frameCollisions.putAll(collisions);
    }

    public void setModifiedFrames(Map<Integer, String> frames) {
        modifiedFrames.clear();
        modifiedFrames.putAll(frames);
    }

    /**
     * 更新时间戳
     */
    public void updateTimestamp() {
        updatedAt.set(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
    }

    /**
     * 标记项目已修改
     */
    public void markDirty() {
        dirty.set(true);
        updateTimestamp();
    }

    /**
     * 标记项目已保存（清除dirty标记）
     */
    public void markSaved() {
        dirty.set(false);
    }

    /**
     * 添加动画分组
     */
    public void addAnimation(AnimationGroup animation) {
        animations.add(animation);
        markDirty();
    }

    /**
     * 移除动画分组
     */
    public void removeAnimation(AnimationGroup animation) {
        animations.remove(animation);
        markDirty();
    }

    /**
     * 移除动画分组（按索引）
     */
    public void removeAnimation(int index) {
        if (index >= 0 && index < animations.size()) {
            animations.remove(index);
            markDirty();
        }
    }

    /**
     * 获取动画分组（按名称）
     */
    public AnimationGroup getAnimationByName(String name) {
        for (AnimationGroup anim : animations) {
            if (anim.getName().equals(name)) {
                return anim;
            }
        }
        return null;
    }

    /**
     * 获取动画分组（按索引）
     */
    public AnimationGroup getAnimation(int index) {
        if (index >= 0 && index < animations.size()) {
            return animations.get(index);
        }
        return null;
    }

    /**
     * 获取动画分组数量
     */
    public int getAnimationCount() {
        return animations.size();
    }

    /**
     * 获取指定帧的碰撞数据
     */
    public FrameCollisions getFrameCollision(int frameIndex) {
        return frameCollisions.get(frameIndex);
    }

    /**
     * 设置指定帧的碰撞数据
     */
    public void setFrameCollision(int frameIndex, FrameCollisions collisions) {
        frameCollisions.put(frameIndex, collisions);
        markDirty();
    }

    /**
     * 移除指定帧的碰撞数据
     */
    public void removeFrameCollision(int frameIndex) {
        frameCollisions.remove(frameIndex);
        markDirty();
    }

    /**
     * 检查帧是否有碰撞数据
     */
    public boolean hasFrameCollision(int frameIndex) {
        FrameCollisions fc = frameCollisions.get(frameIndex);
        return fc != null && fc.hasCollisions();
    }

    /**
     * 设置替换帧路径
     */
    public void setModifiedFrame(int frameIndex, String path) {
        modifiedFrames.put(frameIndex, path);
        markDirty();
    }

    /**
     * 移除替换帧
     */
    public void removeModifiedFrame(int frameIndex) {
        modifiedFrames.remove(frameIndex);
        markDirty();
    }

    /**
     * 获取替换帧路径
     */
    public String getModifiedFramePath(int frameIndex) {
        return modifiedFrames.get(frameIndex);
    }

    /**
     * 检查帧是否被替换
     */
    public boolean isFrameModified(int frameIndex) {
        return modifiedFrames.containsKey(frameIndex);
    }

    /**
     * 检查项目是否有精灵表单
     */
    public boolean hasSpriteSheet() {
        return spriteSheet.get() != null;
    }

    /**
     * 获取总帧数
     */
    public int getTotalFrames() {
        if (hasSpriteSheet()) {
            return spriteSheet.get().getTotalFrames();
        }
        return 0;
    }

    @Override
    public String toString() {
        return "Project{" +
                "name='" + getName() + '\'' +
                ", animations=" + animations.size() +
                ", collisions=" + frameCollisions.size() +
                '}';
    }
}