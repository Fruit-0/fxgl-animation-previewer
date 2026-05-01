package com.previewer.model.command;

import com.previewer.model.CollisionPolygon;
import com.previewer.model.CollisionType;
import com.previewer.model.FrameCollisions;
import com.previewer.model.Project;

/**
 * 删除碰撞多边形命令
 */
public class DeleteCollisionCommand implements UndoableCommand {
    private final Project project;
    private final int frameIndex;
    private final CollisionType type;
    private final int polygonIndex;
    private CollisionPolygon removedPolygon;

    public DeleteCollisionCommand(Project project, int frameIndex, CollisionType type, int polygonIndex) {
        this.project = project;
        this.frameIndex = frameIndex;
        this.type = type;
        this.polygonIndex = polygonIndex;
    }

    @Override
    public void execute() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions != null) {
            removedPolygon = new CollisionPolygon();
            removedPolygon.setType(type);

            if (type == CollisionType.HITBOX) {
                if (polygonIndex >= 0 && polygonIndex < collisions.getHitboxes().size()) {
                    CollisionPolygon original = collisions.getHitboxes().get(polygonIndex);
                    removedPolygon.setVertices(original.getVertices());
                    collisions.removeCollision(type, polygonIndex);
                }
            } else {
                if (polygonIndex >= 0 && polygonIndex < collisions.getAttackboxes().size()) {
                    CollisionPolygon original = collisions.getAttackboxes().get(polygonIndex);
                    removedPolygon.setVertices(original.getVertices());
                    collisions.removeCollision(type, polygonIndex);
                }
            }

            // 如果帧碰撞数据为空，移除该帧的碰撞记录
            if (!collisions.hasCollisions()) {
                project.removeFrameCollision(frameIndex);
            }
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        if (removedPolygon != null && removedPolygon.isValid()) {
            FrameCollisions collisions = project.getFrameCollision(frameIndex);
            if (collisions == null) {
                collisions = new FrameCollisions();
                project.setFrameCollision(frameIndex, collisions);
            }
            collisions.addCollision(removedPolygon);
        }
        project.updateTimestamp();
    }

    @Override
    public String getDescription() {
        String typeStr = type == CollisionType.HITBOX ? "被攻击碰撞" : "攻击碰撞";
        return "删除帧" + frameIndex + "的" + typeStr + "区域";
    }
}