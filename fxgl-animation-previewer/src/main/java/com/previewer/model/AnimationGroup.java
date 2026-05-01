package com.previewer.model;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;

import java.util.*;

/**
 * 动画分组数据
 * 表示一个动画序列的配置信息
 */
public class AnimationGroup {
    private final StringProperty name = new SimpleStringProperty();
    private final ObservableList<Integer> frameIndices = FXCollections.observableArrayList();
    private final DoubleProperty frameDuration = new SimpleDoubleProperty(0.1);
    private final BooleanProperty loop = new SimpleBooleanProperty(true);
    private final ObservableMap<Integer, Double> framePauseMultipliers = FXCollections.observableHashMap();
    private final ObservableMap<Integer, String> frameEvents = FXCollections.observableHashMap();

    /**
     * 默认构造器
     */
    public AnimationGroup() {
    }

    /**
     * 构造器
     * @param name 动画名称
     */
    public AnimationGroup(String name) {
        setName(name);
    }

    /**
     * 复制构造器
     */
    public AnimationGroup(AnimationGroup other) {
        setName(other.getName());
        setFrameIndices(new ArrayList<>(other.getFrameIndices()));
        setFrameDuration(other.getFrameDuration());
        setLoop(other.isLoop());
        setFramePauseMultipliers(new HashMap<>(other.getFramePauseMultipliers()));
        setFrameEvents(new HashMap<>(other.getFrameEvents()));
    }

    // Property getters
    public StringProperty nameProperty() { return name; }
    public DoubleProperty frameDurationProperty() { return frameDuration; }
    public BooleanProperty loopProperty() { return loop; }

    // Value getters
    public String getName() { return name.get(); }
    public List<Integer> getFrameIndices() { return new ArrayList<>(frameIndices); }
    public double getFrameDuration() { return frameDuration.get(); }
    public boolean isLoop() { return loop.get(); }
    public Map<Integer, Double> getFramePauseMultipliers() { return new HashMap<>(framePauseMultipliers); }
    public Map<Integer, String> getFrameEvents() { return new HashMap<>(frameEvents); }

    // Setters
    public void setName(String name) { this.name.set(name); }
    public void setFrameIndices(List<Integer> indices) {
        this.frameIndices.clear();
        this.frameIndices.addAll(indices);
    }
    public void setFrameDuration(double duration) { this.frameDuration.set(duration); }
    public void setLoop(boolean loop) { this.loop.set(loop); }
    public void setFramePauseMultipliers(Map<Integer, Double> multipliers) {
        this.framePauseMultipliers.clear();
        this.framePauseMultipliers.putAll(multipliers);
    }
    public void setFrameEvents(Map<Integer, String> events) {
        this.frameEvents.clear();
        this.frameEvents.putAll(events);
    }

    // Observable getters for UI binding
    public ObservableList<Integer> getObservableFrameIndices() { return frameIndices; }
    public ObservableMap<Integer, Double> getObservableFramePauseMultipliers() { return framePauseMultipliers; }
    public ObservableMap<Integer, String> getObservableFrameEvents() { return frameEvents; }

    /**
     * 添加帧索引
     */
    public void addFrameIndex(int frameIndex) {
        if (!frameIndices.contains(frameIndex)) {
            frameIndices.add(frameIndex);
        }
    }

    /**
     * 移除帧索引
     */
    public void removeFrameIndex(int frameIndex) {
        frameIndices.remove(Integer.valueOf(frameIndex));
    }

    /**
     * 设置帧停顿倍数
     */
    public void setPauseMultiplier(int frameIndex, double multiplier) {
        framePauseMultipliers.put(frameIndex, multiplier);
    }

    /**
     * 移除帧停顿倍数
     */
    public void removePauseMultiplier(int frameIndex) {
        framePauseMultipliers.remove(frameIndex);
    }

    /**
     * 设置帧事件
     */
    public void setFrameEvent(int frameIndex, String event) {
        frameEvents.put(frameIndex, event);
    }

    /**
     * 移除帧事件
     */
    public void removeFrameEvent(int frameIndex) {
        frameEvents.remove(frameIndex);
    }

    /**
     * 获取帧数量
     */
    public int getFrameCount() {
        return frameIndices.size();
    }

    /**
     * 添加帧（带时长）
     */
    public void addFrame(int frameIndex, int durationMs) {
        if (!frameIndices.contains(frameIndex)) {
            frameIndices.add(frameIndex);
            // 时长转换为秒存储
            framePauseMultipliers.put(frameIndex, durationMs / 1000.0 / getFrameDuration());
        }
    }

    /**
     * 移除帧
     */
    public void removeFrame(int frameIndex) {
        frameIndices.remove(Integer.valueOf(frameIndex));
        framePauseMultipliers.remove(frameIndex);
        frameEvents.remove(frameIndex);
    }

    /**
     * 检查是否包含帧
     */
    public boolean containsFrame(int frameIndex) {
        return frameIndices.contains(frameIndex);
    }

    /**
     * 获取总时长（毫秒）
     */
    public int getTotalDuration() {
        double totalMs = 0;
        for (int frameIndex : frameIndices) {
            double baseMs = getFrameDuration() * 1000;
            Double multiplier = framePauseMultipliers.get(frameIndex);
            if (multiplier != null) {
                totalMs += baseMs * multiplier;
            } else {
                totalMs += baseMs;
            }
        }
        return (int) totalMs;
    }

    /**
     * 获取特定帧的时长（毫秒）
     */
    public int getFrameDuration(int frameIndex) {
        double baseMs = getFrameDuration() * 1000;
        Double multiplier = framePauseMultipliers.get(frameIndex);
        if (multiplier != null) {
            return (int) (baseMs * multiplier);
        }
        return (int) baseMs;
    }

    /**
     * 设置特定帧的时长（毫秒）
     */
    public void setFrameDuration(int frameIndex, int durationMs) {
        if (frameIndices.contains(frameIndex)) {
            double baseMs = getFrameDuration() * 1000;
            framePauseMultipliers.put(frameIndex, durationMs / baseMs);
        }
    }

    @Override
    public String toString() {
        return "AnimationGroup{" +
                "name='" + getName() + '\'' +
                ", frames=" + frameIndices +
                ", duration=" + getFrameDuration() +
                ", loop=" + isLoop() +
                '}';
    }
}