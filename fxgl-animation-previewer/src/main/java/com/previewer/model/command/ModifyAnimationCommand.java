package com.previewer.model.command;

import com.previewer.model.AnimationGroup;
import com.previewer.model.Project;
import java.util.List;
import java.util.Map;

/**
 * 修改动画参数命令
 */
public class ModifyAnimationCommand implements UndoableCommand {
    private final Project project;
    private final int animationIndex;

    // 新值
    private final String newName;
    private final List<Integer> newFrameIndices;
    private final double newFrameDuration;
    private final boolean newLoop;
    private final Map<Integer, Double> newPauseMultipliers;
    private final Map<Integer, String> newEvents;

    // 旧值
    private String oldName;
    private List<Integer> oldFrameIndices;
    private double oldFrameDuration;
    private boolean oldLoop;
    private Map<Integer, Double> oldPauseMultipliers;
    private Map<Integer, String> oldEvents;

    public ModifyAnimationCommand(Project project, int animationIndex,
                                   String newName, List<Integer> newFrameIndices,
                                   double newFrameDuration, boolean newLoop,
                                   Map<Integer, Double> newPauseMultipliers,
                                   Map<Integer, String> newEvents) {
        this.project = project;
        this.animationIndex = animationIndex;
        this.newName = newName;
        this.newFrameIndices = newFrameIndices;
        this.newFrameDuration = newFrameDuration;
        this.newLoop = newLoop;
        this.newPauseMultipliers = newPauseMultipliers;
        this.newEvents = newEvents;
    }

    @Override
    public void execute() {
        AnimationGroup anim = project.getAnimation(animationIndex);
        if (anim != null) {
            // 保存旧值
            oldName = anim.getName();
            oldFrameIndices = anim.getFrameIndices();
            oldFrameDuration = anim.getFrameDuration();
            oldLoop = anim.isLoop();
            oldPauseMultipliers = anim.getFramePauseMultipliers();
            oldEvents = anim.getFrameEvents();

            // 设置新值
            anim.setName(newName);
            anim.setFrameIndices(newFrameIndices);
            anim.setFrameDuration(newFrameDuration);
            anim.setLoop(newLoop);
            anim.setFramePauseMultipliers(newPauseMultipliers);
            anim.setFrameEvents(newEvents);
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        AnimationGroup anim = project.getAnimation(animationIndex);
        if (anim != null) {
            anim.setName(oldName);
            anim.setFrameIndices(oldFrameIndices);
            anim.setFrameDuration(oldFrameDuration);
            anim.setLoop(oldLoop);
            anim.setFramePauseMultipliers(oldPauseMultipliers);
            anim.setFrameEvents(oldEvents);
        }
        project.updateTimestamp();
    }

    @Override
    public String getDescription() {
        return "修改动画分组: " + (newName != null ? newName : "帧配置");
    }
}