package com.previewer.controller;

import com.previewer.model.AnimationGroup;
import com.previewer.model.Project;
import com.previewer.model.command.*;

import java.util.List;
import java.util.Map;

/**
 * 帧控制器
 * 处理帧选择、动画播放、动画分组管理
 */
public class FrameController {
    private final Project project;
    private final UndoManager undoManager;

    private FrameChangeListener frameChangeListener;
    private AnimationPlaybackListener playbackListener;

    // 动画播放状态
    private boolean isPlaying = false;
    private AnimationGroup currentAnimation = null;
    private int currentPlayFrame = 0;
    private long lastFrameTime = 0;

    public FrameController(Project project, UndoManager undoManager) {
        this.project = project;
        this.undoManager = undoManager;
    }

    /**
     * 设置帧变更监听器
     */
    public void setFrameChangeListener(FrameChangeListener listener) {
        this.frameChangeListener = listener;
    }

    /**
     * 设置动画播放监听器
     */
    public void setPlaybackListener(AnimationPlaybackListener listener) {
        this.playbackListener = listener;
    }

    /**
     * 选择帧
     * @param frameIndex 帧索引
     */
    public void selectFrame(int frameIndex) {
        if (project.hasSpriteSheet() && frameIndex >= 0 && frameIndex < project.getTotalFrames()) {
            project.setCurrentFrameIndex(frameIndex);
            notifyFrameChanged(frameIndex);
        }
    }

    /**
     * 获取当前帧索引
     */
    public int getCurrentFrameIndex() {
        return project.getCurrentFrameIndex();
    }

    /**
     * 下一帧
     */
    public void nextFrame() {
        int current = getCurrentFrameIndex();
        if (current < project.getTotalFrames() - 1) {
            selectFrame(current + 1);
        }
    }

    /**
     * 上一帧
     */
    public void previousFrame() {
        int current = getCurrentFrameIndex();
        if (current > 0) {
            selectFrame(current - 1);
        }
    }

    /**
     * 创建动画分组
     * @param name 动画名称
     * @return 创建的动画分组
     */
    public AnimationGroup createAnimation(String name) {
        AnimationGroup anim = new AnimationGroup(name);

        CreateAnimationCommand command = new CreateAnimationCommand(project, anim);
        undoManager.executeCommand(command);

        notifyAnimationsChanged();
        return anim;
    }

    /**
     * 删除动画分组
     * @param animationIndex 动画索引
     */
    public void deleteAnimation(int animationIndex) {
        DeleteAnimationCommand command = new DeleteAnimationCommand(project, animationIndex);
        undoManager.executeCommand(command);

        notifyAnimationsChanged();
    }

    /**
     * 修改动画分组
     * @param animationIndex 动画索引
     * @param name 新名称
     * @param frameIndices 帧索引列表
     * @param frameDuration 帧时长
     * @param loop 是否循环
     * @param pauseMultipliers 帧停顿倍数
     * @param events 帧事件
     */
    public void modifyAnimation(int animationIndex, String name, List<Integer> frameIndices,
                                double frameDuration, boolean loop,
                                Map<Integer, Double> pauseMultipliers,
                                Map<Integer, String> events) {
        ModifyAnimationCommand command = new ModifyAnimationCommand(
            project, animationIndex, name, frameIndices, frameDuration, loop, pauseMultipliers, events
        );
        undoManager.executeCommand(command);

        notifyAnimationsChanged();
    }

    /**
     * 添加帧到动画分组
     * @param animationIndex 动画索引
     * @param frameIndex 帧索引
     */
    public void addFrameToAnimation(int animationIndex, int frameIndex) {
        AnimationGroup anim = project.getAnimation(animationIndex);
        if (anim != null) {
            List<Integer> newIndices = anim.getFrameIndices();
            newIndices.add(frameIndex);

            ModifyAnimationCommand command = new ModifyAnimationCommand(
                project, animationIndex, anim.getName(), newIndices,
                anim.getFrameDuration(), anim.isLoop(),
                anim.getFramePauseMultipliers(), anim.getFrameEvents()
            );
            undoManager.executeCommand(command);

            notifyAnimationsChanged();
        }
    }

    /**
     * 从动画分组移除帧
     * @param animationIndex 动画索引
     * @param frameIndex 帧索引
     */
    public void removeFrameFromAnimation(int animationIndex, int frameIndex) {
        AnimationGroup anim = project.getAnimation(animationIndex);
        if (anim != null) {
            List<Integer> newIndices = anim.getFrameIndices();
            newIndices.remove(Integer.valueOf(frameIndex));

            ModifyAnimationCommand command = new ModifyAnimationCommand(
                project, animationIndex, anim.getName(), newIndices,
                anim.getFrameDuration(), anim.isLoop(),
                anim.getFramePauseMultipliers(), anim.getFrameEvents()
            );
            undoManager.executeCommand(command);

            notifyAnimationsChanged();
        }
    }

    /**
     * 获取动画分组列表
     */
    public List<AnimationGroup> getAnimations() {
        return project.getAnimations();
    }

    /**
     * 获取动画分组
     * @param index 索引
     */
    public AnimationGroup getAnimation(int index) {
        return project.getAnimation(index);
    }

    /**
     * 获取动画分组（按名称）
     */
    public AnimationGroup getAnimationByName(String name) {
        return project.getAnimationByName(name);
    }

    /**
     * 添加帧事件
     * @param animationIndex 动画索引
     * @param frameIndex 帧索引
     * @param event 事件名称
     */
    public void addFrameEvent(int animationIndex, int frameIndex, String event) {
        AddFrameEventCommand command = new AddFrameEventCommand(project, animationIndex, frameIndex, event);
        undoManager.executeCommand(command);

        notifyAnimationsChanged();
    }

    /**
     * 播放动画
     * @param animationName 动画名称
     */
    public void playAnimation(String animationName) {
        currentAnimation = getAnimationByName(animationName);
        if (currentAnimation != null && !currentAnimation.getFrameIndices().isEmpty()) {
            isPlaying = true;
            currentPlayFrame = 0;
            lastFrameTime = System.currentTimeMillis();

            selectFrame(currentAnimation.getFrameIndices().get(0));
            notifyPlaybackStarted(animationName);
        }
    }

    /**
     * 播放动画（直接传入动画对象）
     */
    public void playAnimation(AnimationGroup animation) {
        currentAnimation = animation;
        if (currentAnimation != null && !currentAnimation.getFrameIndices().isEmpty()) {
            isPlaying = true;
            currentPlayFrame = 0;
            lastFrameTime = System.currentTimeMillis();

            selectFrame(currentAnimation.getFrameIndices().get(0));
            notifyPlaybackStarted(currentAnimation.getName());
        }
    }

    /**
     * 选择动画（不播放）
     */
    public void selectAnimation(AnimationGroup animation) {
        currentAnimation = animation;
        if (currentAnimation != null && !currentAnimation.getFrameIndices().isEmpty()) {
            selectFrame(currentAnimation.getFrameIndices().get(0));
        }
    }

    /**
     * 设置是否循环播放
     */
    public void setLooping(boolean looping) {
        if (currentAnimation != null) {
            currentAnimation.setLoop(looping);
        }
    }

    /**
     * 停止动画播放
     */
    public void stopAnimation() {
        isPlaying = false;
        currentAnimation = null;
        notifyPlaybackStopped();
    }

    /**
     * 暂停动画播放
     */
    public void pauseAnimation() {
        if (isPlaying) {
            isPlaying = false;
            notifyPlaybackPaused();
        }
    }

    /**
     * 继续动画播放
     */
    public void resumeAnimation() {
        if (currentAnimation != null && !isPlaying) {
            isPlaying = true;
            lastFrameTime = System.currentTimeMillis();
            notifyPlaybackResumed();
        }
    }

    /**
     * 更新动画播放
     * 在动画播放过程中调用此方法来推进帧
     */
    public void updatePlayback() {
        if (!isPlaying || currentAnimation == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        double frameDurationMs = currentAnimation.getFrameDuration() * 1000;

        // 检查帧停顿倍数
        int currentOriginalFrame = currentAnimation.getFrameIndices().get(currentPlayFrame);
        Double multiplier = currentAnimation.getFramePauseMultipliers().get(currentOriginalFrame);
        if (multiplier != null) {
            frameDurationMs *= multiplier;
        }

        if (currentTime - lastFrameTime >= frameDurationMs) {
            lastFrameTime = currentTime;
            currentPlayFrame++;

            if (currentPlayFrame >= currentAnimation.getFrameIndices().size()) {
                if (currentAnimation.isLoop()) {
                    currentPlayFrame = 0;
                } else {
                    stopAnimation();
                    return;
                }
            }

            selectFrame(currentAnimation.getFrameIndices().get(currentPlayFrame));

            // 检查帧事件
            int frameIdx = currentAnimation.getFrameIndices().get(currentPlayFrame);
            String event = currentAnimation.getFrameEvents().get(frameIdx);
            if (event != null && playbackListener != null) {
                playbackListener.onFrameEvent(event);
            }
        }
    }

    /**
     * 检查是否正在播放
     */
    public boolean isPlaying() {
        return isPlaying;
    }

    /**
     * 通知帧变更
     */
    private void notifyFrameChanged(int frameIndex) {
        if (frameChangeListener != null) {
            frameChangeListener.onFrameChanged(frameIndex);
        }
    }

    /**
     * 通知动画分组变更
     */
    private void notifyAnimationsChanged() {
        if (frameChangeListener != null) {
            frameChangeListener.onAnimationsChanged();
        }
    }

    /**
     * 通知播放开始
     */
    private void notifyPlaybackStarted(String animationName) {
        if (playbackListener != null) {
            playbackListener.onPlaybackStarted(animationName);
        }
    }

    /**
     * 通知播放停止
     */
    private void notifyPlaybackStopped() {
        if (playbackListener != null) {
            playbackListener.onPlaybackStopped();
        }
    }

    /**
     * 通知播放暂停
     */
    private void notifyPlaybackPaused() {
        if (playbackListener != null) {
            playbackListener.onPlaybackPaused();
        }
    }

    /**
     * 通知播放继续
     */
    private void notifyPlaybackResumed() {
        if (playbackListener != null) {
            playbackListener.onPlaybackResumed();
        }
    }

    /**
     * 帧变更监听器接口
     */
    public interface FrameChangeListener {
        void onFrameChanged(int frameIndex);
        void onAnimationsChanged();
    }

    /**
     * 动画播放监听器接口
     */
    public interface AnimationPlaybackListener {
        void onPlaybackStarted(String animationName);
        void onPlaybackStopped();
        void onPlaybackPaused();
        void onPlaybackResumed();
        void onFrameEvent(String event);
    }
}