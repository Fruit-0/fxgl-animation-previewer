package com.previewer.model.command;

import com.previewer.model.CollisionPolygon;
import com.previewer.model.CollisionType;
import com.previewer.model.FrameCollisions;
import com.previewer.model.Project;
import javafx.geometry.Point2D;

/**
 * 添加顶点命令
 */
public class AddVertexCommand implements UndoableCommand {
    private final Project project;
    private final int frameIndex;
    private final CollisionType collisionType;
    private final int polygonIndex;
    private final Point2D vertex;
    private final int insertIndex;
    private boolean executed = false;

    public AddVertexCommand(Project project, int frameIndex, CollisionType collisionType,
                            int polygonIndex, Point2D vertex) {
        this.project = project;
        this.frameIndex = frameIndex;
        this.collisionType = collisionType;
        this.polygonIndex = polygonIndex;
        this.vertex = vertex;
        this.insertIndex = -1; // 添加到末尾
    }

    public AddVertexCommand(Project project, int frameIndex, CollisionType collisionType,
                            int polygonIndex, int insertIndex, Point2D vertex) {
        this.project = project;
        this.frameIndex = frameIndex;
        this.collisionType = collisionType;
        this.polygonIndex = polygonIndex;
        this.insertIndex = insertIndex;
        this.vertex = vertex;
    }

    @Override
    public void execute() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions != null) {
            CollisionPolygon polygon = getPolygon(collisions);
            if (polygon != null) {
                if (insertIndex >= 0 && insertIndex <= polygon.getVertexCount()) {
                    polygon.addVertex(insertIndex, vertex);
                } else {
                    polygon.addVertex(vertex);
                }
                executed = true;
            }
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions != null && executed) {
            CollisionPolygon polygon = getPolygon(collisions);
            if (polygon != null) {
                int index = insertIndex >= 0 ? insertIndex : polygon.getVertexCount() - 1;
                polygon.removeVertex(index);
            }
        }
        project.updateTimestamp();
    }

    private CollisionPolygon getPolygon(FrameCollisions collisions) {
        if (collisionType == CollisionType.HITBOX) {
            if (polygonIndex >= 0 && polygonIndex < collisions.getHitboxes().size()) {
                return collisions.getHitboxes().get(polygonIndex);
            }
        } else {
            if (polygonIndex >= 0 && polygonIndex < collisions.getAttackboxes().size()) {
                return collisions.getAttackboxes().get(polygonIndex);
            }
        }
        return null;
    }

    @Override
    public String getDescription() {
        return "添加顶点到帧" + frameIndex + "碰撞区域";
    }
}