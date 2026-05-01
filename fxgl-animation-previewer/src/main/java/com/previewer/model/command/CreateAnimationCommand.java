package com.previewer.model.command;

import com.previewer.model.AnimationGroup;
import com.previewer.model.Project;

/**
 * 创建动画分组命令
 */
public class CreateAnimationCommand implements UndoableCommand {
    private final Project project;
    private final AnimationGroup animation;
    private int addedIndex = -1;

    public CreateAnimationCommand(Project project, AnimationGroup animation) {
        this.project = project;
        this.animation = new AnimationGroup(animation);
    }

    @Override
    public void execute() {
        project.addAnimation(animation);
        addedIndex = project.getAnimationCount() - 1;
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        if (addedIndex >= 0) {
            project.removeAnimation(addedIndex);
        }
        project.updateTimestamp();
    }

    @Override
    public String getDescription() {
        return "创建动画分组: " + animation.getName();
    }
}