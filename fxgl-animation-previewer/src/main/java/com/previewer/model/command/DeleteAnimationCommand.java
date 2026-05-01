package com.previewer.model.command;

import com.previewer.model.AnimationGroup;
import com.previewer.model.Project;

/**
 * 删除动画分组命令
 */
public class DeleteAnimationCommand implements UndoableCommand {
    private final Project project;
    private final int animationIndex;
    private AnimationGroup removedAnimation;

    public DeleteAnimationCommand(Project project, int animationIndex) {
        this.project = project;
        this.animationIndex = animationIndex;
    }

    @Override
    public void execute() {
        AnimationGroup anim = project.getAnimation(animationIndex);
        if (anim != null) {
            removedAnimation = new AnimationGroup(anim);
            project.removeAnimation(animationIndex);
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        if (removedAnimation != null) {
            project.getObservableAnimations().add(animationIndex, removedAnimation);
        }
        project.updateTimestamp();
    }

    @Override
    public String getDescription() {
        String name = removedAnimation != null ? removedAnimation.getName() : "未知";
        return "删除动画分组: " + name;
    }
}