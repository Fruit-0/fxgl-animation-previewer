package com.previewer.service;

import com.google.gson.*;
import com.previewer.model.*;

import javafx.geometry.Point2D;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * 项目服务
 * 处理项目文件的JSON序列化和反序列化
 */
public class ProjectService {

    private final Gson gson;

    public ProjectService() {
        gson = createGson();
    }

    /**
     * 创建配置好的Gson实例
     */
    private Gson createGson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(Point2D.class, new Point2DSerializer())
                .registerTypeAdapter(Point2D.class, new Point2DDeserializer())
                .registerTypeAdapter(Project.class, new ProjectSerializer())
                .registerTypeAdapter(Project.class, new ProjectDeserializer())
                .registerTypeAdapter(SpriteSheet.class, new SpriteSheetSerializer())
                .registerTypeAdapter(SpriteSheet.class, new SpriteSheetDeserializer())
                .registerTypeAdapter(AnimationGroup.class, new AnimationGroupSerializer())
                .registerTypeAdapter(AnimationGroup.class, new AnimationGroupDeserializer())
                .registerTypeAdapter(FrameCollisions.class, new FrameCollisionsSerializer())
                .registerTypeAdapter(FrameCollisions.class, new FrameCollisionsDeserializer())
                .registerTypeAdapter(CollisionPolygon.class, new CollisionPolygonSerializer())
                .registerTypeAdapter(CollisionPolygon.class, new CollisionPolygonDeserializer())
                .create();
    }

    /**
     * 保存项目到文件
     */
    public boolean saveProject(Project project, String filePath) {
        try {
            project.setProjectFilePath(filePath);
            project.updateTimestamp();

            String json = gson.toJson(project);

            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());
            Files.writeString(path, json, StandardCharsets.UTF_8);

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 加载项目从文件
     */
    public Project loadProject(String filePath) {
        try {
            String json = Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
            Project project = gson.fromJson(json, Project.class);

            if (project != null) {
                project.setProjectFilePath(filePath);
            }

            return project;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 创建新项目
     */
    public Project createNewProject(String name) {
        return new Project(name);
    }

    /**
     * 验证项目数据完整性
     */
    public boolean validateProject(Project project) {
        if (project == null || project.getName() == null || project.getName().isEmpty()) {
            return false;
        }

        if (project.hasSpriteSheet()) {
            SpriteSheet ss = project.getSpriteSheet();
            if (ss.getFrameWidth() <= 0 || ss.getFrameHeight() <= 0 ||
                ss.getCols() <= 0 || ss.getRows() <= 0) {
                return false;
            }
        }

        for (AnimationGroup anim : project.getAnimations()) {
            if (anim.getName() == null || anim.getName().isEmpty()) {
                return false;
            }
            if (anim.getFrameIndices().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    // ===== 序列化器 =====

    private static class Point2DSerializer implements JsonSerializer<Point2D> {
        @Override
        public JsonElement serialize(Point2D src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.addProperty("x", src.getX());
            obj.addProperty("y", src.getY());
            return obj;
        }
    }

    private static class Point2DDeserializer implements JsonDeserializer<Point2D> {
        @Override
        public Point2D deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject obj = json.getAsJsonObject();
            double x = obj.get("x").getAsDouble();
            double y = obj.get("y").getAsDouble();
            return new Point2D(x, y);
        }
    }

    private static class ProjectSerializer implements JsonSerializer<Project> {
        @Override
        public JsonElement serialize(Project src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.addProperty("projectName", src.getName());
            obj.addProperty("projectFilePath", src.getProjectFilePath());
            obj.addProperty("createdAt", src.getCreatedAt());
            obj.addProperty("updatedAt", src.getUpdatedAt());

            if (src.hasSpriteSheet()) {
                obj.add("spriteSheet", context.serialize(src.getSpriteSheet()));
            }

            obj.add("animations", context.serialize(src.getAnimations()));

            // frameCollisions
            JsonObject collisionsObj = new JsonObject();
            for (Map.Entry<Integer, FrameCollisions> entry : src.getFrameCollisions().entrySet()) {
                collisionsObj.add(String.valueOf(entry.getKey()), context.serialize(entry.getValue()));
            }
            obj.add("frameCollisions", collisionsObj);

            // modifiedFrames
            JsonObject modifiedObj = new JsonObject();
            for (Map.Entry<Integer, String> entry : src.getModifiedFrames().entrySet()) {
                modifiedObj.addProperty(String.valueOf(entry.getKey()), entry.getValue());
            }
            obj.add("modifiedFrames", modifiedObj);

            return obj;
        }
    }

    private static class ProjectDeserializer implements JsonDeserializer<Project> {
        @Override
        public Project deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject obj = json.getAsJsonObject();
            Project project = new Project();

            project.setName(obj.get("projectName").getAsString());
            if (obj.has("projectFilePath")) {
                project.setProjectFilePath(obj.get("projectFilePath").getAsString());
            }
            if (obj.has("createdAt")) {
                project.setCreatedAt(obj.get("createdAt").getAsString());
            }
            if (obj.has("updatedAt")) {
                project.setUpdatedAt(obj.get("updatedAt").getAsString());
            }
            if (obj.has("spriteSheet")) {
                project.setSpriteSheet(context.deserialize(obj.get("spriteSheet"), SpriteSheet.class));
            }
            if (obj.has("animations")) {
                project.setAnimations(context.deserialize(obj.get("animations"),
                    new com.google.gson.reflect.TypeToken<List<AnimationGroup>>(){}.getType()));
            }
            if (obj.has("frameCollisions")) {
                JsonObject collisionsObj = obj.getAsJsonObject("frameCollisions");
                Map<Integer, FrameCollisions> collisions = new HashMap<>();
                for (Map.Entry<String, JsonElement> entry : collisionsObj.entrySet()) {
                    int key = Integer.parseInt(entry.getKey());
                    FrameCollisions fc = context.deserialize(entry.getValue(), FrameCollisions.class);
                    collisions.put(key, fc);
                }
                project.setFrameCollisions(collisions);
            }
            if (obj.has("modifiedFrames")) {
                JsonObject modifiedObj = obj.getAsJsonObject("modifiedFrames");
                Map<Integer, String> modified = new HashMap<>();
                for (Map.Entry<String, JsonElement> entry : modifiedObj.entrySet()) {
                    modified.put(Integer.parseInt(entry.getKey()), entry.getValue().getAsString());
                }
                project.setModifiedFrames(modified);
            }

            return project;
        }
    }

    private static class SpriteSheetSerializer implements JsonSerializer<SpriteSheet> {
        @Override
        public JsonElement serialize(SpriteSheet src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.addProperty("originalPath", src.getOriginalPath());
            obj.addProperty("mergedPath", src.getMergedPath());
            obj.addProperty("frameWidth", src.getFrameWidth());
            obj.addProperty("frameHeight", src.getFrameHeight());
            obj.addProperty("cols", src.getCols());
            obj.addProperty("rows", src.getRows());
            obj.addProperty("totalFrames", src.getTotalFrames());
            return obj;
        }
    }

    private static class SpriteSheetDeserializer implements JsonDeserializer<SpriteSheet> {
        @Override
        public SpriteSheet deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject obj = json.getAsJsonObject();
            SpriteSheet ss = new SpriteSheet();

            if (obj.has("originalPath")) ss.setOriginalPath(obj.get("originalPath").getAsString());
            if (obj.has("mergedPath")) ss.setMergedPath(obj.get("mergedPath").getAsString());
            if (obj.has("frameWidth")) ss.setFrameWidth(obj.get("frameWidth").getAsInt());
            if (obj.has("frameHeight")) ss.setFrameHeight(obj.get("frameHeight").getAsInt());
            if (obj.has("cols")) ss.setCols(obj.get("cols").getAsInt());
            if (obj.has("rows")) ss.setRows(obj.get("rows").getAsInt());
            if (obj.has("totalFrames")) ss.setTotalFrames(obj.get("totalFrames").getAsInt());

            return ss;
        }
    }

    private static class AnimationGroupSerializer implements JsonSerializer<AnimationGroup> {
        @Override
        public JsonElement serialize(AnimationGroup src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.addProperty("name", src.getName());
            obj.add("frameIndices", context.serialize(src.getFrameIndices()));
            obj.addProperty("frameDuration", src.getFrameDuration());
            obj.addProperty("loop", src.isLoop());

            JsonObject pauseObj = new JsonObject();
            for (Map.Entry<Integer, Double> entry : src.getFramePauseMultipliers().entrySet()) {
                pauseObj.addProperty(String.valueOf(entry.getKey()), entry.getValue());
            }
            obj.add("framePauseMultipliers", pauseObj);

            JsonObject eventObj = new JsonObject();
            for (Map.Entry<Integer, String> entry : src.getFrameEvents().entrySet()) {
                eventObj.addProperty(String.valueOf(entry.getKey()), entry.getValue());
            }
            obj.add("frameEvents", eventObj);

            return obj;
        }
    }

    private static class AnimationGroupDeserializer implements JsonDeserializer<AnimationGroup> {
        @Override
        public AnimationGroup deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject obj = json.getAsJsonObject();
            AnimationGroup anim = new AnimationGroup();

            anim.setName(obj.get("name").getAsString());
            anim.setFrameIndices(context.deserialize(obj.get("frameIndices"),
                new com.google.gson.reflect.TypeToken<List<Integer>>(){}.getType()));
            anim.setFrameDuration(obj.get("frameDuration").getAsDouble());
            anim.setLoop(obj.get("loop").getAsBoolean());

            Map<Integer, Double> pauseMultipliers = new HashMap<>();
            if (obj.has("framePauseMultipliers")) {
                JsonObject pauseObj = obj.getAsJsonObject("framePauseMultipliers");
                for (Map.Entry<String, JsonElement> entry : pauseObj.entrySet()) {
                    pauseMultipliers.put(Integer.parseInt(entry.getKey()), entry.getValue().getAsDouble());
                }
            }
            anim.setFramePauseMultipliers(pauseMultipliers);

            Map<Integer, String> frameEvents = new HashMap<>();
            if (obj.has("frameEvents")) {
                JsonObject eventObj = obj.getAsJsonObject("frameEvents");
                for (Map.Entry<String, JsonElement> entry : eventObj.entrySet()) {
                    frameEvents.put(Integer.parseInt(entry.getKey()), entry.getValue().getAsString());
                }
            }
            anim.setFrameEvents(frameEvents);

            return anim;
        }
    }

    private static class FrameCollisionsSerializer implements JsonSerializer<FrameCollisions> {
        @Override
        public JsonElement serialize(FrameCollisions src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.add("hitboxes", context.serialize(src.getHitboxes()));
            obj.add("attackboxes", context.serialize(src.getAttackboxes()));
            return obj;
        }
    }

    private static class FrameCollisionsDeserializer implements JsonDeserializer<FrameCollisions> {
        @Override
        public FrameCollisions deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject obj = json.getAsJsonObject();
            FrameCollisions fc = new FrameCollisions();

            if (obj.has("hitboxes")) {
                fc.setHitboxes(context.deserialize(obj.get("hitboxes"),
                    new com.google.gson.reflect.TypeToken<List<CollisionPolygon>>(){}.getType()));
            }
            if (obj.has("attackboxes")) {
                fc.setAttackboxes(context.deserialize(obj.get("attackboxes"),
                    new com.google.gson.reflect.TypeToken<List<CollisionPolygon>>(){}.getType()));
            }

            return fc;
        }
    }

    private static class CollisionPolygonSerializer implements JsonSerializer<CollisionPolygon> {
        @Override
        public JsonElement serialize(CollisionPolygon src, Type typeOfSrc, JsonSerializationContext context) {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", src.getType().name());
            obj.add("vertices", context.serialize(src.getVertices()));
            return obj;
        }
    }

    private static class CollisionPolygonDeserializer implements JsonDeserializer<CollisionPolygon> {
        @Override
        public CollisionPolygon deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
            JsonObject obj = json.getAsJsonObject();
            CollisionPolygon poly = new CollisionPolygon();

            poly.setType(CollisionType.valueOf(obj.get("type").getAsString()));
            poly.setVertices(context.deserialize(obj.get("vertices"),
                new com.google.gson.reflect.TypeToken<List<Point2D>>(){}.getType()));

            return poly;
        }
    }
}