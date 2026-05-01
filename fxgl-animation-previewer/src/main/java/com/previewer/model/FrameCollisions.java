package com.previewer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 单帧碰撞数据
 * 存储单个帧的所有碰撞区域
 */
public class FrameCollisions {
    private List<CollisionPolygon> hitboxes;
    private List<CollisionPolygon> attackboxes;

    /**
     * 默认构造器
     */
    public FrameCollisions() {
        this.hitboxes = new ArrayList<>();
        this.attackboxes = new ArrayList<>();
    }

    /**
     * 复制构造器
     */
    public FrameCollisions(FrameCollisions other) {
        this.hitboxes = new ArrayList<>();
        for (CollisionPolygon p : other.hitboxes) {
            this.hitboxes.add(new CollisionPolygon(p));
        }
        this.attackboxes = new ArrayList<>();
        for (CollisionPolygon p : other.attackboxes) {
            this.attackboxes.add(new CollisionPolygon(p));
        }
    }

    public List<CollisionPolygon> getHitboxes() {
        return hitboxes;
    }

    public void setHitboxes(List<CollisionPolygon> hitboxes) {
        this.hitboxes = hitboxes;
    }

    public List<CollisionPolygon> getAttackboxes() {
        return attackboxes;
    }

    public void setAttackboxes(List<CollisionPolygon> attackboxes) {
        this.attackboxes = attackboxes;
    }

    /**
     * 添加碰撞多边形
     */
    public void addCollision(CollisionPolygon polygon) {
        if (polygon.getType() == CollisionType.HITBOX) {
            hitboxes.add(polygon);
        } else {
            attackboxes.add(polygon);
        }
    }

    /**
     * 移除碰撞多边形
     */
    public void removeCollision(CollisionPolygon polygon) {
        if (polygon.getType() == CollisionType.HITBOX) {
            hitboxes.remove(polygon);
        } else {
            attackboxes.remove(polygon);
        }
    }

    /**
     * 移除指定索引的碰撞多边形
     */
    public void removeCollision(CollisionType type, int index) {
        if (type == CollisionType.HITBOX) {
            if (index >= 0 && index < hitboxes.size()) {
                hitboxes.remove(index);
            }
        } else {
            if (index >= 0 && index < attackboxes.size()) {
                attackboxes.remove(index);
            }
        }
    }

    /**
     * 获取所有碰撞多边形
     */
    public List<CollisionPolygon> getAllCollisions() {
        List<CollisionPolygon> all = new ArrayList<>();
        all.addAll(hitboxes);
        all.addAll(attackboxes);
        return all;
    }

    /**
     * 检查是否有任何碰撞数据
     */
    public boolean hasCollisions() {
        return !hitboxes.isEmpty() || !attackboxes.isEmpty();
    }

    /**
     * 清空所有碰撞数据
     */
    public void clear() {
        hitboxes.clear();
        attackboxes.clear();
    }

    @Override
    public String toString() {
        return "FrameCollisions{" +
                "hitboxes=" + hitboxes.size() +
                ", attackboxes=" + attackboxes.size() +
                '}';
    }
}