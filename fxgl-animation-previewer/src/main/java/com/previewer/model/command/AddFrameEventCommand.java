package com.previewer.model.command;

import com.previewer.model.Project;

/**
 * 添加帧事件命令
 */
public class AddFrameEventCommand implements UndoableCommand {
    private final Project project;
    private final int animationIndex;
    private final int frameIndex;
    private final String event;
    private String oldEvent;

    public AddFrameEventCommand(Project project, int animationIndex, int frameIndex, String event) {
        this.project = project;
        this.animationIndex = animationIndex;
        this.frameIndex = frameIndex;
        this.event = event;
    }

    @Override
    public void execute() {
        var anim = project.getAnimation(animationIndex);
        if (anim != null) {
            oldEvent = anim.getFrameEvents().get(frameIndex);
            anim.setFrameEvent(frameIndex, event);
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        var anim = project.getAnimation(animationIndex);
        if (anim != null) {
            if (oldEvent != null) {
                anim.setFrameEvent(frameIndex, oldEvent);
            } else {
                anim.removeFrameEvent(frameIndex);
            }
        }
        project.updateTimestamp();
    }

    @Override
    public String getDescription() {
        return "添加帧事件: " + event + " (帧" + frameIndex + ")";
    }
}