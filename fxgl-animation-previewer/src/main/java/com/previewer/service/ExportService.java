package com.previewer.service;

import com.previewer.model.*;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.util.Duration;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 导出服务
 * 处理Java代码模板渲染和文件输出
 */
public class ExportService {

    private final ImageService imageService;

    public ExportService() {
        this.imageService = new ImageService();
    }

    /**
     * 导出项目资源
     * @param project 项目对象
     * @param exportDir 导出目录
     * @param characterName 角色名称（用于生成类名）
     * @return 导出是否成功
     */
    public boolean exportProject(Project project, String exportDir, String characterName) {
        if (!project.hasSpriteSheet() || project.getAnimations().isEmpty()) {
            return false;
        }

        try {
            Path basePath = Paths.get(exportDir, characterName);
            Files.createDirectories(basePath);

            SpriteSheet ss = project.getSpriteSheet();

            // 1. 计算帧重排顺序
            Map<Integer, Integer> frameOrder = imageService.calculateFrameOrder(
                project.getAnimations(), ss.getTotalFrames()
            );

            // 2. 复制原始精灵表单
            String originalOutputPath = basePath.resolve(characterName.toLowerCase() + "_original.png").toString();
            imageService.copyOriginalSpriteSheet(ss.getOriginalPath(), originalOutputPath);

            // 3. 创建并保存合并精灵表单
            int cols = Math.min(ss.getCols(), ss.getTotalFrames());
            Image mergedImage = imageService.createMergedSpriteSheet(
                ss.getFrameImages(), frameOrder, ss.getFrameWidth(), ss.getFrameHeight(), cols
            );
            String mergedOutputPath = basePath.resolve(characterName.toLowerCase() + "_merged.png").toString();
            imageService.saveImage(mergedImage, mergedOutputPath);

            // 4. 生成AnimConfig.java
            String animConfigContent = generateAnimConfig(project, characterName, frameOrder, cols);
            Path animConfigPath = basePath.resolve(characterName + "AnimConfig.java");
            Files.writeString(animConfigPath, animConfigContent, StandardCharsets.UTF_8);

            // 5. 生成Factory.java
            String factoryContent = generateFactory(project, characterName);
            Path factoryPath = basePath.resolve(characterName + "Factory.java");
            Files.writeString(factoryPath, factoryContent, StandardCharsets.UTF_8);

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 生成AnimConfig.java内容
     */
    private String generateAnimConfig(Project project, String characterName, Map<Integer, Integer> frameOrder, int cols) {
        SpriteSheet ss = project.getSpriteSheet();

        StringBuilder sb = new StringBuilder();
        sb.append("package com.yourgame.entities.config;\n\n");
        sb.append("import javafx.geometry.Point2D;\n");
        sb.append("import javafx.util.Duration;\n");
        sb.append("import java.util.List;\n");
        sb.append("import java.util.Map;\n\n");
        sb.append("/**\n");
        sb.append(" * ").append(characterName).append(" 动画配置数据类\n");
        sb.append(" * 由 FXGL Animation Previewer 自动生成\n");
        sb.append(" *\n");
        sb.append(" * 注意：碰撞数据为顶点坐标，游戏层需自行实现碰撞检测逻辑\n");
        sb.append(" */\n");
        sb.append("public class ").append(characterName).append("AnimConfig {\n\n");

        // 精灵表单参数
        sb.append("    // ========== 精灵表单参数 ==========\n");
        sb.append("    public static final String SPRITE_SHEET_PATH = \"assets/textures/")
          .append(characterName.toLowerCase()).append("_merged.png\";\n");
        sb.append("    public static final int FRAME_WIDTH = ").append(ss.getFrameWidth()).append(";\n");
        sb.append("    public static final int FRAME_HEIGHT = ").append(ss.getFrameHeight()).append(";\n");
        sb.append("    public static final int FRAMES_PER_ROW = ").append(cols).append(";\n");
        sb.append("    public static final int TOTAL_FRAMES = ").append(ss.getTotalFrames()).append(";\n\n");

        // 动画配置
        sb.append("    // ========== 动画配置 ==========\n\n");
        int animIndex = 0;
        for (AnimationGroup anim : project.getAnimations()) {
            String animNameUpper = anim.getName().toUpperCase();

            int startIndex = animIndex;
            int endIndex = startIndex + anim.getFrameIndices().size() - 1;

            sb.append("    public static final AnimData ").append(animNameUpper).append(" = new AnimData(\n");
            sb.append("        \"").append(anim.getName()).append("\",\n");
            sb.append("        ").append(startIndex).append(",\n");
            sb.append("        ").append(endIndex).append(",\n");
            sb.append("        Duration.seconds(").append(anim.getFrameDuration()).append("),\n");
            sb.append("        ").append(anim.isLoop()).append(",\n");
            sb.append("        ").append(formatMapDouble(anim.getFramePauseMultipliers())).append(",\n");
            sb.append("        ").append(formatMapString(anim.getFrameEvents())).append("\n");
            sb.append("    );\n\n");

            animIndex = endIndex + 1;
        }

        // 碰撞区域配置
        sb.append("    // ========== 碰撞区域配置（顶点坐标数据）==========\n\n");
        sb.append("    /**\n");
        sb.append("     * 获取指定帧的被攻击碰撞区域顶点\n");
        sb.append("     * @param frameIndex 重排后的帧序号\n");
        sb.append("     * @return 顶点坐标列表（相对于帧左上角）\n");
        sb.append("     */\n");
        sb.append("    public static List<List<Point2D>> getHitboxVertices(int frameIndex) {\n");
        sb.append("        return HITBOX_VERTICES.getOrDefault(frameIndex, List.of());\n");
        sb.append("    }\n\n");
        sb.append("    /**\n");
        sb.append("     * 获取指定帧的攻击碰撞区域顶点\n");
        sb.append("     * @param frameIndex 重排后的帧序号\n");
        sb.append("     * @return 顶点坐标列表\n");
        sb.append("     */\n");
        sb.append("    public static List<List<Point2D>> getAttackboxVertices(int frameIndex) {\n");
        sb.append("        return ATTACKBOX_VERTICES.getOrDefault(frameIndex, List.of());\n");
        sb.append("    }\n\n");

        // 碰撞数据存储
        sb.append("    // 碰撞顶点数据存储（导出时已根据重排帧序号更新索引）\n");
        sb.append(generateCollisionVertices(project, frameOrder));
        sb.append("\n");

        // AnimData内部类
        sb.append("    // ========== 动画数据内部类 ==========\n\n");
        sb.append("    public static class AnimData {\n");
        sb.append("        public final String name;\n");
        sb.append("        public final int startFrame;\n");
        sb.append("        public final int endFrame;\n");
        sb.append("        public final Duration frameDuration;\n");
        sb.append("        public final boolean loop;\n");
        sb.append("        public final Map<Integer, Double> framePauseMultipliers;\n");
        sb.append("        public final Map<Integer, String> frameEvents;\n\n");
        sb.append("        public AnimData(String name, int startFrame, int endFrame, Duration frameDuration,\n");
        sb.append("                        boolean loop,\n");
        sb.append("                        Map<Integer, Double> framePauseMultipliers,\n");
        sb.append("                        Map<Integer, String> frameEvents) {\n");
        sb.append("            this.name = name;\n");
        sb.append("            this.startFrame = startFrame;\n");
        sb.append("            this.endFrame = endFrame;\n");
        sb.append("            this.frameDuration = frameDuration;\n");
        sb.append("            this.loop = loop;\n");
        sb.append("            this.framePauseMultipliers = framePauseMultipliers;\n");
        sb.append("            this.frameEvents = frameEvents;\n");
        sb.append("        }\n");
        sb.append("    }\n");
        sb.append("}\n");

        return sb.toString();
    }

    /**
     * 生成碰撞顶点数据
     */
    private String generateCollisionVertices(Project project, Map<Integer, Integer> frameOrder) {
        StringBuilder sb = new StringBuilder();

        // HITBOX数据
        sb.append("    private static final Map<Integer, List<List<Point2D>>> HITBOX_VERTICES = Map.ofEntries(\n");
        List<String> hitboxEntries = new ArrayList<>();
        for (Map.Entry<Integer, FrameCollisions> entry : project.getFrameCollisions().entrySet()) {
            int originalFrame = entry.getKey();
            Integer newFrame = frameOrder.get(originalFrame);
            if (newFrame != null && !entry.getValue().getHitboxes().isEmpty()) {
                String verticesStr = formatPolygonVertices(entry.getValue().getHitboxes());
                hitboxEntries.add("        Map.entry(" + newFrame + ", " + verticesStr + ")");
            }
        }
        if (hitboxEntries.isEmpty()) {
            sb.append("        // 无碰撞数据\n");
        } else {
            sb.append(hitboxEntries.stream().collect(Collectors.joining(",\n"))).append("\n");
        }
        sb.append("    );\n\n");

        // ATTACKBOX数据
        sb.append("    private static final Map<Integer, List<List<Point2D>>> ATTACKBOX_VERTICES = Map.ofEntries(\n");
        List<String> attackboxEntries = new ArrayList<>();
        for (Map.Entry<Integer, FrameCollisions> entry : project.getFrameCollisions().entrySet()) {
            int originalFrame = entry.getKey();
            Integer newFrame = frameOrder.get(originalFrame);
            if (newFrame != null && !entry.getValue().getAttackboxes().isEmpty()) {
                String verticesStr = formatPolygonVertices(entry.getValue().getAttackboxes());
                attackboxEntries.add("        Map.entry(" + newFrame + ", " + verticesStr + ")");
            }
        }
        if (attackboxEntries.isEmpty()) {
            sb.append("        // 无碰撞数据\n");
        } else {
            sb.append(attackboxEntries.stream().collect(Collectors.joining(",\n"))).append("\n");
        }
        sb.append("    );\n");

        return sb.toString();
    }

    /**
     * 格式化多边形顶点列表
     */
    private String formatPolygonVertices(List<CollisionPolygon> polygons) {
        List<String> polygonStrs = new ArrayList<>();
        for (CollisionPolygon poly : polygons) {
            List<String> vertexStrs = new ArrayList<>();
            for (Point2D v : poly.getVertices()) {
                vertexStrs.add("new Point2D(" + v.getX() + ", " + v.getY() + ")");
            }
            polygonStrs.add("List.of(" + vertexStrs.stream().collect(Collectors.joining(", ")) + ")");
        }
        return "List.of(" + polygonStrs.stream().collect(Collectors.joining(", ")) + ")";
    }

    /**
     * 格式化Map<Integer, Double>
     */
    private String formatMapDouble(Map<Integer, Double> map) {
        if (map.isEmpty()) {
            return "Map.of()";
        }
        List<String> entries = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : map.entrySet()) {
            entries.add("Map.entry(" + entry.getKey() + ", " + entry.getValue() + ")");
        }
        return "Map.ofEntries(" + entries.stream().collect(Collectors.joining(", ")) + ")";
    }

    /**
     * 格式化Map<Integer, String>
     */
    private String formatMapString(Map<Integer, String> map) {
        if (map.isEmpty()) {
            return "Map.of()";
        }
        List<String> entries = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : map.entrySet()) {
            entries.add("Map.entry(" + entry.getKey() + ", \"" + entry.getValue() + "\")");
        }
        return "Map.ofEntries(" + entries.stream().collect(Collectors.joining(", ")) + ")";
    }

    /**
     * 生成Factory.java内容
     */
    private String generateFactory(Project project, String characterName) {
        StringBuilder sb = new StringBuilder();
        sb.append("package com.yourgame.entities.factory;\n\n");
        sb.append("import com.almasb.fxgl.anim.AnimationChannel;\n");
        sb.append("import com.almasb.fxgl.anim.AnimationComponent;\n");
        sb.append("import com.almasb.fxgl.dsl.FXGL;\n");
        sb.append("import com.almasb.fxgl.entity.Entity;\n");
        sb.append("import com.almasb.fxgl.entity.SpawnData;\n");
        sb.append("import com.almasb.fxgl.entity.EntityFactory;\n");
        sb.append("import javafx.scene.image.Image;\n");
        sb.append("import javafx.util.Duration;\n");
        sb.append("import com.yourgame.entities.config.").append(characterName).append("AnimConfig;\n\n");
        sb.append("/**\n");
        sb.append(" * ").append(characterName).append(" Entity 工厂类\n");
        sb.append(" * 由 FXGL Animation Previewer 自动生成\n");
        sb.append(" */\n");
        sb.append("public class ").append(characterName).append("Factory implements EntityFactory {\n\n");
        sb.append("    private Image spriteSheet;\n\n");
        sb.append("    public ").append(characterName).append("Factory() {\n");
        sb.append("        spriteSheet = new Image(").append(characterName).append("AnimConfig.SPRITE_SHEET_PATH);\n");
        sb.append("    }\n\n");
        sb.append("    /**\n");
        sb.append("     * 创建 ").append(characterName).append(" Entity\n");
        sb.append("     */\n");
        sb.append("    public Entity create").append(characterName).append("(SpawnData data) {\n");
        sb.append("        double x = data.getX();\n");
        sb.append("        double y = data.getY();\n\n");

        // 为每个动画创建AnimationChannel
        sb.append("        AnimationChannel idleChannel = createChannel(")
          .append(characterName).append("AnimConfig.").append(project.getAnimations().get(0).getName().toUpperCase())
          .append(");\n\n");

        sb.append("        Entity ").append(characterName.toLowerCase())
          .append(" = FXGL.entityBuilder()\n");
        sb.append("            .at(x, y)\n");
        sb.append("            .type(EntityType.").append(characterName.toUpperCase()).append(")\n");
        sb.append("            .with(new AnimationComponent(idleChannel))\n");
        sb.append("            .bbox(new HitBox(\"MAIN\", BoundingShape.box(\n");
        sb.append("                ").append(characterName).append("AnimConfig.FRAME_WIDTH,\n");
        sb.append("                ").append(characterName).append("AnimConfig.FRAME_HEIGHT\n");
        sb.append("            )))\n");
        sb.append("            .collidable()\n");
        sb.append("            .with(new ").append(characterName).append("HitboxComponent())\n");
        sb.append("            .build();\n\n");
        sb.append("        return ").append(characterName.toLowerCase()).append(";\n");
        sb.append("    }\n\n");

        sb.append("    /**\n");
        sb.append("     * 切换动画\n");
        sb.append("     */\n");
        sb.append("    public void playAnimation(Entity ").append(characterName.toLowerCase())
          .append(", String animName) {\n");
        sb.append("        AnimationComponent anim = ").append(characterName.toLowerCase())
          .append(".getComponent(AnimationComponent.class);\n\n");
        sb.append("        switch (animName) {\n");
        for (AnimationGroup anim : project.getAnimations()) {
            sb.append("            case \"").append(anim.getName()).append("\":\n");
            sb.append("                anim.playAnimationChannel(createChannel(")
              .append(characterName).append("AnimConfig.").append(anim.getName().toUpperCase()).append("));\n");
            sb.append("                break;\n");
        }
        sb.append("        }\n");
        sb.append("    }\n\n");

        sb.append("    private AnimationChannel createChannel(").append(characterName).append("AnimConfig.AnimData data) {\n");
        sb.append("        return new AnimationChannel(\n");
        sb.append("            spriteSheet,\n");
        sb.append("            data.frameDuration,\n");
        sb.append("            ").append(characterName).append("AnimConfig.FRAMES_PER_ROW,\n");
        sb.append("            ").append(characterName).append("AnimConfig.TOTAL_FRAMES,\n");
        sb.append("            data.startFrame,\n");
        sb.append("            data.endFrame\n");
        sb.append("        );\n");
        sb.append("    }\n");
        sb.append("}\n");

        return sb.toString();
    }
}