package com.previewer.model.command;

import com.previewer.model.CollisionPolygon;
import com.previewer.model.CollisionType;
import com.previewer.model.FrameCollisions;
import com.previewer.model.Project;

/**
 * 添加碰撞多边形命令
 */
public class AddCollisionCommand implements UndoableCommand {
    private final Project project;
    private final int frameIndex;
    private final CollisionPolygon polygon;
    private CollisionPolygon addedPolygon;

    public AddCollisionCommand(Project project, int frameIndex, CollisionPolygon polygon) {
        this.project = project;
        this.frameIndex = frameIndex;
        this.polygon = polygon;
    }

    @Override
    public void execute() {
        // 获取或创建帧碰撞数据
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions == null) {
            collisions = new FrameCollisions();
            project.setFrameCollision(frameIndex, collisions);
        }

        // 添加碰撞多边形（使用副本）
        addedPolygon = new CollisionPolygon(polygon);
        collisions.addCollision(addedPolygon);
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions != null && addedPolygon != null) {
            collisions.removeCollision(addedPolygon);
            // 如果帧碰撞数据为空，移除该帧的碰撞记录
            if (!collisions.hasCollisions()) {
                project.removeFrameCollision(frameIndex);
            }
        }
        project.updateTimestamp();
    }

    @Override
    public String getDescription() {
        String type = polygon.getType() == CollisionType.HITBOX ? "被攻击碰撞" : "攻击碰撞";
        return "添加" + type + "区域到帧" + frameIndex;
    }
}