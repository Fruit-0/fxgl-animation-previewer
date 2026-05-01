package com.previewer.model.command;

import com.previewer.model.CollisionPolygon;
import com.previewer.model.CollisionType;
import com.previewer.model.FrameCollisions;
import com.previewer.model.Project;
import javafx.geometry.Point2D;

/**
 * 移动顶点位置命令
 */
public class MoveVertexCommand implements UndoableCommand {
    private final Project project;
    private final int frameIndex;
    private final CollisionType collisionType;
    private final int polygonIndex;
    private final int vertexIndex;
    private final Point2D newPosition;
    private Point2D oldPosition;

    public MoveVertexCommand(Project project, int frameIndex, CollisionType collisionType,
                             int polygonIndex, int vertexIndex, Point2D newPosition) {
        this.project = project;
        this.frameIndex = frameIndex;
        this.collisionType = collisionType;
        this.polygonIndex = polygonIndex;
        this.vertexIndex = vertexIndex;
        this.newPosition = newPosition;
    }

    @Override
    public void execute() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions != null) {
            CollisionPolygon polygon = getPolygon(collisions);
            if (polygon != null && vertexIndex >= 0 && vertexIndex < polygon.getVertexCount()) {
                oldPosition = polygon.getVertices().get(vertexIndex);
                polygon.moveVertex(vertexIndex, newPosition);
            }
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions != null && oldPosition != null) {
            CollisionPolygon polygon = getPolygon(collisions);
            if (polygon != null) {
                polygon.moveVertex(vertexIndex, oldPosition);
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
        return "移动帧" + frameIndex + "碰撞顶点";
    }
}