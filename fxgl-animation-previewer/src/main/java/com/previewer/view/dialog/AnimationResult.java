package com.previewer.view.dialog;

/**
 * 动画结果数据类
 */
public class AnimationResult {
    private final String name;
    private final double frameDuration;
    private final boolean loop;
    private final java.util.List<Integer> frameIndices;
    private final java.util.Map<Integer, String> frameEvents;

    public AnimationResult(String name, double frameDuration, boolean loop,
                           java.util.List<Integer> frameIndices,
                           java.util.Map<Integer, String> frameEvents) {
        this.name = name;
        this.frameDuration = frameDuration;
        this.loop = loop;
        this.frameIndices = frameIndices;
        this.frameEvents = frameEvents;
    }

    public String getName() { return name; }
    public double getFrameDuration() { return frameDuration; }
    public boolean isLoop() { return loop; }
    public java.util.List<Integer> getFrameIndices() { return frameIndices; }
    public java.util.Map<Integer, String> getFrameEvents() { return frameEvents; }
}