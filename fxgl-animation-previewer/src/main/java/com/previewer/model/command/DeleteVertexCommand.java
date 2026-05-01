package com.previewer.model.command;

import com.previewer.model.CollisionPolygon;
import com.previewer.model.CollisionType;
import com.previewer.model.FrameCollisions;
import com.previewer.model.Project;
import javafx.geometry.Point2D;

/**
 * 删除顶点命令
 */
public class DeleteVertexCommand implements UndoableCommand {
    private final Project project;
    private final int frameIndex;
    private final CollisionType collisionType;
    private final int polygonIndex;
    private final int vertexIndex;
    private Point2D removedVertex;

    public DeleteVertexCommand(Project project, int frameIndex, CollisionType collisionType,
                               int polygonIndex, int vertexIndex) {
        this.project = project;
        this.frameIndex = frameIndex;
        this.collisionType = collisionType;
        this.polygonIndex = polygonIndex;
        this.vertexIndex = vertexIndex;
    }

    @Override
    public void execute() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions != null) {
            CollisionPolygon polygon = getPolygon(collisions);
            if (polygon != null && vertexIndex >= 0 && vertexIndex < polygon.getVertexCount()) {
                removedVertex = polygon.getVertices().get(vertexIndex);
                polygon.removeVertex(vertexIndex);

                // 如果多边形顶点少于3个，移除整个多边形
                if (!polygon.isValid()) {
                    collisions.removeCollision(collisionType, polygonIndex);
                    if (!collisions.hasCollisions()) {
                        project.removeFrameCollision(frameIndex);
                    }
                }
            }
        }
        project.updateTimestamp();
    }

    @Override
    public void undo() {
        FrameCollisions collisions = project.getFrameCollision(frameIndex);
        if (collisions == null && removedVertex != null) {
            collisions = new FrameCollisions();
            project.setFrameCollision(frameIndex, collisions);
        }

        if (collisions != null && removedVertex != null) {
            CollisionPolygon polygon = getPolygon(collisions);
            if (polygon == null) {
                // 需要重新创建多边形
                polygon = new CollisionPolygon();
                polygon.setType(collisionType);
                collisions.addCollision(polygon);
            }
            polygon.addVertex(vertexIndex, removedVertex);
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
        return "删除帧" + frameIndex + "碰撞顶点";
    }
}