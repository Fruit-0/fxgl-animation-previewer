# FXGL Animation Previewer 设计文档

## 项目概述

**项目名称：** FXGL Animation Previewer（帧动画预览器）

**项目目标：** 创建一个独立的JavaFX桌面应用程序，用于在FXGL游戏开发中预览和编辑像素帧动画，支持多边形碰撞区域编辑，并能导出可直接用于FXGL 21项目的Java代码。

**技术栈：**
- FXGL 21
- JavaFX 17
- Java 21
- Gradle（构建工具）

---

## 1. 架构设计

### 1.1 整体架构

采用 **MVC (Model-View-Controller)** 架构，四层结构：

```
Controller 层- 业务逻辑控制
    ├── MainController      - 文件操作、撤销重做调度、导出触发
    ├── FrameController     - 帧选择、动画播放、动画分组管理
    ├── CollisionController - 碰撞顶点添加/删除/拖拽、预设形状生成
    ├── ExportController    - 导出流程控制、参数收集
    └── UndoManager         - 命令模式实现，管理30步历史

Model 层- 数据模型
    ├── Project             - 项目数据（对应JSON项目文件）
    ├── SpriteSheet         - 精灵表单数据
    ├── AnimationGroup      - 动画分组数据
    ├── FrameCollisions     - 单帧碰撞数据
    ├── CollisionPolygon    - 碰撞多边形
    └── UndoableCommand     - 可撤销命令接口

View 层- UI界面
    ├── MainWindow          - 主窗口（JavaFX Stage）
    ├── PreviewCanvas       - 预览画布（可缩放、碰撞叠加显示）
    ├── FrameTimeline       - 帧时间轴（帧缩略图列表）
    ├── PropertyPanel       - 属性面板（帧信息、动画参数、碰撞工具）
    ├── ImportDialog        - 导入精灵表单对话框
    ├── ExportDialog        - 导出对话框
    └── AnimationDialog     - 动画分组设置对话框

Service 层- 辅助服务
    ├── ImageService        - 精灵表单切分、帧替换、图片合并、帧重排
    ├── ExportService       - Java代码模板渲染、文件输出
    └── ProjectService      - 项目文件JSON序列化/反序列化
```

### 1.2 模块职责

| 模块 | 职责描述 |
|------|----------|
| MainController | 文件菜单操作（新建/打开/保存）、撤销重做调度、导出流程启动 |
| FrameController | 帧切换、动画播放控制、动画分组创建/编辑/删除 |
| CollisionController | 碰撞多边形添加/删除、顶点拖拽、预设形状生成、碰撞类型切换 |
| ExportController | 收集导出参数、调用ImageService和ExportService、文件输出 |
| UndoManager | 维护撤销栈和重做栈（各30步）、执行undo/redo命令 |
| ImageService | 精灵表单切分算法、帧图片替换、导出时帧重排与精灵表单合并 |
| ExportService | Java代码模板填充、文件生成、目录结构创建 |
| ProjectService | 项目JSON文件读写、项目数据验证 |

---

## 2. 数据模型设计

### 2.1 核心类定义

```java
/**
 * 项目文件根对象
 */
public class Project {
    private String projectName;                              // 项目名称
    private String projectFilePath;                          // 项目文件保存路径
    private SpriteSheet spriteSheet;                         // 精灵表单数据
    private List<AnimationGroup> animations;                 // 动画分组列表
    private Map<Integer, FrameCollisions> frameCollisions;   // 按帧序号存储碰撞
    private Map<Integer, String> modifiedFrames;             // 替换帧的图片路径
    private String createdAt;                                // 创建时间
    private String updatedAt;                                // 更新时间
}

/**
 * 精灵表单数据
 */
public class SpriteSheet {
    private String originalPath;       // 原始精灵表单文件路径
    private String mergedPath;         // 合并后的精灵表单路径（导出时生成）
    private int frameWidth;            // 单帧宽度（像素）
    private int frameHeight;           // 单帧高度（像素）
    private int cols;                  // 列数
    private int rows;                  // 行数
    private int totalFrames;           // 总帧数
    private transient List<Image> frameImages;  // 切分后的帧图像缓存（不保存到JSON）
}

/**
 * 动画分组
 */
public class AnimationGroup {
    private String name;                              // 动画名称（如"idle", "attack"）
    private List<Integer> frameIndices;               // 包含的帧序号列表
    private double frameDuration;                     // 统一帧时长（秒）
    private boolean loop;                             // 是否循环播放
    private Map<Integer, Double> framePauseMultipliers; // 帧停顿倍数（可选）
    private Map<Integer, String> frameEvents;         // 帧事件标记（可选）
}

/**
 * 单帧碰撞数据
 */
public class FrameCollisions {
    private List<CollisionPolygon> hitboxes;      // 被攻击碰撞区域
    private List<CollisionPolygon> attackboxes;   // 攻击碰撞区域
}

/**
 * 碰撞多边形
 */
public class CollisionPolygon {
    private CollisionType type;                   // 碰撞类型
    private List<Point2D> vertices;               // 顶点坐标列表

    public enum CollisionType {
        HITBOX,      // 被攻击碰撞区域（蓝色显示）
        ATTACKBOX    // 攻击碰撞区域（红色显示）
    }
}

/**
 * 预设形状类型
 */
public enum PresetShape {
    RECTANGLE,       // 矩形
    CIRCLE_APPROX,   // 近似圆形（正多边形）
    TRIANGLE,        // 三角形
    DIAMOND          // 菱形
}
```

### 2.2 数据模型关系图

```
Project (1)
    │
    ├── SpriteSheet (1)──────────────> Image[frameIndex]
    │                                    (切分后的帧图像缓存)
    │
    ├── AnimationGroup (*)──────────> frameIndices: [0,1,2,3]
    │                                   frameEvents: {3: "attack_hit"}
    │
    ├── FrameCollisions {frameIndex}──> CollisionPolygon (*)
    │       │                                │
    │       ├── hitboxes: [poly1, poly2]     ├── type: HITBOX
    │       └── attackboxes: [poly3]         └── vertices: [(5,10), (25,10), ...]
    │
    └── modifiedFrames {frameIndex}────> "path/to/replacement.png"
```

---

## 3. UI界面设计

### 3.1 窗口布局（类Godot风格）

```
┌─────────────────────────────────────────────────────────────────────────────┐
│  菜单栏                                                                     │
│  [文件] [编辑] [视图] [动画] [导出]                [▶播放] [⏸暂停] [⏹停止] │
├─────────────────────────────────────────────────────────┬─────────────────┤
│                                                         │   属性面板     │
│                    主预览画布                            │  PropertyPanel │
│                 PreviewCanvas                           │                 │
│                                                         │  ┌───────────┐ │
│            [放大/缩小控件 +100%]                         │  │ 帧信息    │ │
│                                                         │  │ 当前帧: 3 │ │
│      ┌─────────────────────────────────┐               │  │ 总帧数: 8 │ │
│      │                                 │               │  │ 帧时长:   │ │
│      │   帧图像显示区域                 │               │  │ [0.1  s] │ │
│      │   （可缩放查看像素细节）         │               │  └───────────┘ │
│      │                                 │               │                 │
│      │   被攻击碰撞区域（蓝色边框）     │               │  ┌───────────┐ │
│      │   攻击碰撞区域（红色边框）       │               │  │ 动画分组│ │
│      │   选中顶点（绿色圆点）           │               │  │ 当前:     │ │
│      │   顶点可拖拽调整位置             │               │  │ [attack]▼ │ │
│      │                                 │               │  │ 帧列表:   │ │
│      └─────────────────────────────────┘               │  │ [4,5,6,7] │ │
│                                                         │  │ 循环: [✓] │ │
│                                                         │  └───────────┘ │
│                                                         │                 │
│                                                         │  ┌───────────┐ │
│                                                         │  │ 碰撞编辑  │ │
│                                                         │  │ 编辑模式: │ │
│                                                         │  │ [全部显示]▼│ │
│                                                         │  │ 预设形状: │ │
│                                                         │  │ [矩形][圆] │ │
│                                                         │  │ [三角][菱] │ │
│                                                         │  │ 碰撞类型: │ │
│                                                         │  │ [被攻击]▼ │ │
│                                                         │  │ 顶点列表: │ │
│                                                         │  │ (5,10)    │ │
│                                                         │  │ (25,10)   │ │
│                                                         │  │ [删除选中] │ │
│                                                         │  └───────────┘ │
├─────────────────────────────────────────────────────────┴─────────────────┤
│  帧时间轴 FrameTimeline                                                      │
│  [◀]  [帧0] [帧1] [帧2] [帧3] [帧4] [帧5] [帧6] [帧7]  [▶]                   │
│        ✓                                       ✓=有碰撞数据                 │
│        点击选择帧 | 双击替换帧图片 | 拖拽帧到动画分组                          │
│  动画分组指示条: [idle: 0-3] [attack: 4-7]                                     │
├─────────────────────────────────────────────────────────────────────────────┤
│  状态栏: 项目: slime.json | 帧: 3/8 | 缩放: 200% | [撤销: 5步可用]           │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 3.2 UI组件说明

| 组件 | 功能描述 |
|------|----------|
| PreviewCanvas | 显示当前帧图像，支持缩放（滚轮/按钮），叠加显示碰撞多边形，顶点可拖拽 |
| PropertyPanel | 三部分：帧信息区、动画分组选择区、碰撞编辑工具区 |
| FrameTimeline | 横向帧缩略图列表，点击切换帧，双击替换帧图片，显示碰撞标记和动画分组归属 |
| 碰撞颜色方案 | 被攻击碰撞=蓝色边框，攻击碰撞=红色边框，选中顶点=绿色圆点 |

### 3.3 交互操作

| 操作 | 行为 |
|------|------|
| 点击帧缩略图 | 切换到该帧，显示帧图像和碰撞数据 |
| 双击帧缩略图 | 打开文件选择器，替换该帧图片 |
| 点击预设形状按钮 | 在当前帧中心生成对应形状的碰撞多边形 |
| 拖拽顶点 | 调整碰撞多边形形状 |
| 点击画布空白处（编辑模式） | 添加新顶点到当前选中的多边形 |
| 右键点击顶点 | 删除该顶点 |
| Ctrl+Z / Ctrl+Y | 撤销/重做最近操作 |

---

## 4. 导出代码设计（修正版）

### 4.1 导出文件结构

```
exports/
└── Slime/                        ← 用户指定的角色名称
    ├── slime_original.png        ← 原始精灵表单
    ├── slime_merged.png          ← 合并并重排后的精灵表单
    ├── SlimeAnimConfig.java      ← 动画配置数据类
    └── SlimeFactory.java         ← Entity 工厂类
```

### 4.2 SlimeAnimConfig.java 模板（修正版）

```java
package com.yourgame.entities.config;

import javafx.geometry.Point2D;
import javafx.util.Duration;
import java.util.List;
import java.util.Map;

/**
 * Slime 动画配置数据类
 * 由 FXGL Animation Previewer 自动生成
 * 
 * 注意：碰撞数据为顶点坐标，游戏层需自行实现碰撞检测逻辑
 */
public class SlimeAnimConfig {
    
    // ========== 精灵表单参数 ==========
    public static final String SPRITE_SHEET_PATH = "assets/textures/slime_merged.png";
    public static final int FRAME_WIDTH = 32;
    public static final int FRAME_HEIGHT = 32;
    public static final int FRAMES_PER_ROW = 4;// 每行帧数（用于AnimationChannel）
    public static final int TOTAL_FRAMES = 8;
    
    // ========== 动画配置 ==========
    
    public static final AnimData IDLE = new AnimData(
        "idle",
        0,                          // 起始帧（重排后的连续帧序号）
        3,                          // 结束帧
        Duration.seconds(0.1),      // 帧时长
        true,                       // 是否循环
        Map.of(),                   // 帧停顿倍数
        Map.of()                    // 帧事件
    );
    
    public static final AnimData ATTACK = new AnimData(
        "attack",
        4,                          // 起始帧
        7,                          // 结束帧
        Duration.seconds(0.08),
        false,
        Map.of(5, 2.0),             // 第5帧停顿2倍时间
        Map.of(5, "attack_hit", 7, "attack_end")
    );
    
    // ========== 碰撞区域配置（顶点坐标数据）==========
    
    /**
     * 获取指定帧的被攻击碰撞区域顶点
     * @param frameIndex 重排后的帧序号
     * @return 顶点坐标列表（相对于帧左上角）
     */
    public static List<List<Point2D>> getHitboxVertices(int frameIndex) {
        return HITBOX_VERTICES.getOrDefault(frameIndex, List.of());
    }
    
    /**
     * 获取指定帧的攻击碰撞区域顶点
     * @param frameIndex 重排后的帧序号
     * @return 顶点坐标列表
     */
    public static List<List<Point2D>> getAttackboxVertices(int frameIndex) {
        return ATTACKBOX_VERTICES.getOrDefault(frameIndex, List.of());
    }
    
    // 碰撞顶点数据存储（导出时已根据重排帧序号更新索引）
    private static final Map<Integer, List<List<Point2D>>> HITBOX_VERTICES = Map.ofEntries(
        Map.entry(0, List.of(
            List.of(new Point2D(5, 10), new Point2D(25, 10), new Point2D(25, 30), new Point2D(5, 30))
        )),
        Map.entry(1, List.of(
            List.of(new Point2D(5, 10), new Point2D(25, 10), new Point2D(25, 30), new Point2D(5, 30))
        ))
        // ... 其他帧
    );
    
    private static final Map<Integer, List<List<Point2D>>> ATTACKBOX_VERTICES = Map.ofEntries(
        Map.entry(5, List.of(
            List.of(new Point2D(20, 5), new Point2D(40, 15), new Point2D(35, 25), new Point2D(15, 15))
        ))
        // ... 其他帧
    );
    
    // ========== 动画数据内部类 ==========
    
    public static class AnimData {
        public final String name;
        public final int startFrame;
        public final int endFrame;
        public final Duration frameDuration;
        public final boolean loop;
        public final Map<Integer, Double> framePauseMultipliers;
        public final Map<Integer, String> frameEvents;
        
        public AnimData(String name, int startFrame, int endFrame, Duration frameDuration,boolean loop,
                        Map<Integer, Double> framePauseMultipliers,
                        Map<Integer, String> frameEvents) {
            this.name = name;
            this.startFrame = startFrame;
            this.endFrame = endFrame;
            this.frameDuration = frameDuration;
            this.loop = loop;
            this.framePauseMultipliers = framePauseMultipliers;
            this.frameEvents = frameEvents;
        }
    }
}
```

### 4.3 SlimeFactory.java 模板（修正版）

```java
package com.yourgame.entities.factory;

import com.almasb.fxgl.anim.AnimationChannel;
import com.almasb.fxgl.anim.AnimationComponent;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.entity.SpawnData;
import com.almasb.fxgl.entity.EntityFactory;
import javafx.scene.image.Image;
import javafx.util.Duration;

/**
 * Slime Entity 工厂类
 * 由 FXGL Animation Previewer 自动生成
 */
public class SlimeFactory implements EntityFactory {
    
    private Image spriteSheet;
    
    public SlimeFactory() {
        spriteSheet = new Image(SlimeAnimConfig.SPRITE_SHEET_PATH);
    }
    
    /**
     * 创建 Slime Entity
     */
    public Entity createSlime(SpawnData data) {
        double x = data.getX();
        double y = data.getY();
        
        // 创建动画通道（使用修正后的API）
        AnimationChannel idleChannel = new AnimationChannel(
            spriteSheet,
            SlimeAnimConfig.IDLE.frameDuration,    // Duration 类型
            SlimeAnimConfig.FRAMES_PER_ROW,         // framesPerRow
            SlimeAnimConfig.TOTAL_FRAMES,           // totalFrames
            SlimeAnimConfig.IDLE.startFrame,        // startFrame
            SlimeAnimConfig.IDLE.endFrame           // endFrame
        );
        
        AnimationChannel attackChannel = new AnimationChannel(
            spriteSheet,
            SlimeAnimConfig.ATTACK.frameDuration,
            SlimeAnimConfig.FRAMES_PER_ROW,
            SlimeAnimConfig.TOTAL_FRAMES,
            SlimeAnimConfig.ATTACK.startFrame,
            SlimeAnimConfig.ATTACK.endFrame
        );
        
        // 创建Entity（使用矩形碰撞盒作为物理碰撞）
        Entity slime = FXGL.entityBuilder()
            .at(x, y)
            .type(EntityType.SLIME)
            .with(new AnimationComponent(idleChannel))
            .bbox(new HitBox("MAIN", BoundingShape.box(
                SlimeAnimConfig.FRAME_WIDTH,
                SlimeAnimConfig.FRAME_HEIGHT
            )))
            .collidable()
            .with(new SlimeHitboxComponent())// 自定义碰撞组件
            .build();
        
        return slime;
    }
    
    /**
     * 切换动画
     */
    public void playAnimation(Entity slime, String animName) {
        AnimationComponent anim = slime.getComponent(AnimationComponent.class);
        
        switch (animName) {
            case "idle":
                anim.playAnimationChannel(createChannel(SlimeAnimConfig.IDLE));
                break;
            case "attack":
                anim.playAnimationChannel(createChannel(SlimeAnimConfig.ATTACK));
                break;
        }
    }
    
    private AnimationChannel createChannel(SlimeAnimConfig.AnimData data) {
        return new AnimationChannel(
            spriteSheet,
            data.frameDuration,
            SlimeAnimConfig.FRAMES_PER_ROW,
            SlimeAnimConfig.TOTAL_FRAMES,
            data.startFrame,
            data.endFrame
        );
    }
}
```

### 4.4 帧重排机制说明

**问题：** FXGL AnimationChannel 要求动画帧在精灵表单中连续排列。

**解决方案：** 导出时重新排列精灵表单帧顺序：

1. 根据动画分组的帧索引列表确定每个动画的帧顺序
2. 生成新的精灵表单，帧按动画分组连续排列
3. 更新碰撞数据的帧索引映射

```
示例：
用户定义：
  idle: [0, 1, 2, 3]
  attack: [5, 4, 7, 6]（非原始顺序）

导出时重排：
  新精灵表单第0-3帧 = 原0,1,2,3帧（idle）
  新精灵表单第4-7帧 = 原5,4,7,6帧（attack按用户定义顺序）

碰撞数据索引同步更新：
  原帧5的碰撞 → 新帧4
  原帧4的碰撞 → 新帧5
  ...
```

---

## 5. 项目文件 JSON 结构

```json
{
  "projectName": "slime_animation",
  "projectFilePath": "projects/slime_animation.json",
  "createdAt": "2026-04-16T12:00:00",
  "updatedAt": "2026-04-16T14:30:00",
  
  "spriteSheet": {
    "originalPath": "assets/slime.png",
    "mergedPath": null,
    "frameWidth": 32,
    "frameHeight": 32,
    "cols": 4,
    "rows": 2,
    "totalFrames": 8
  },
  
  "animations": [
    {
      "name": "idle",
      "frameIndices": [0, 1, 2, 3],
      "frameDuration": 0.1,
      "loop": true,
      "framePauseMultipliers": {},
      "frameEvents": {}
    },
    {
      "name": "attack",
      "frameIndices": [4, 5, 6, 7],
      "frameDuration": 0.08,
      "loop": false,
      "framePauseMultipliers": {"5": 2.0},
      "frameEvents": {"5": "attack_hit", "7": "attack_end"}
    }
  ],
  
  "frameCollisions": {
    "0": {
      "hitboxes": [{"vertices": [{"x": 5.0, "y": 10.0}, {"x": 25.0, "y": 10.0}, {"x": 25.0, "y": 30.0}, {"x": 5.0, "y": 30.0}]}],
      "attackboxes": []
    },
    "5": {
      "hitboxes": [{"vertices": [{"x": 8.0, "y": 12.0}, ...]}],
      "attackboxes": [{"vertices": [{"x": 20.0, "y": 5.0}, ...]}]
    }
  },
  
  "modifiedFrames": {
    "4": "assets/custom_frame_4.png"
  }
}
```

---

## 6. 撤销/重做系统设计

### 6.1 命令模式架构

```java
/**
 * 可撤销命令接口
 */
public interface UndoableCommand {
    void execute();           // 执行命令
    void undo();              // 撤销命令
    String getDescription();  // 命令描述（用于UI显示）
}

/**
 * 撤销管理器
 */
public class UndoManager {
    private Deque<UndoableCommand> undoStack = new ArrayDeque<>();
    private Deque<UndoableCommand> redoStack = new ArrayDeque<>();
    private static final int MAX_HISTORY = 30;
    
    public void executeCommand(UndoableCommand command) {
        command.execute();
        undoStack.push(command);
        if (undoStack.size() > MAX_HISTORY) {
            undoStack.removeLast();
        }
        redoStack.clear();
        updateStatusBar();
    }
    
    public void undo() {
        if (undoStack.isEmpty()) return;
        UndoableCommand command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        updateStatusBar();
    }
    
    public void redo() {
        if (redoStack.isEmpty()) return;
        UndoableCommand command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        updateStatusBar();
    }
    
    public int getUndoCount() { return undoStack.size(); }
    public int getRedoCount() { return redoStack.size(); }
}
```

### 6.2 支持的命令类型

| 命令类 | 执行操作 | 撤销操作 |
|--------|----------|----------|
| AddCollisionCommand | 添加碰撞多边形 | 删除该多边形 |
| DeleteCollisionCommand | 删除碰撞多边形 | 添加该多边形（恢复） |
| MoveVertexCommand | 移动顶点位置 | 移回原位置 |
| AddVertexCommand | 添加顶点 | 删除该顶点 |
| DeleteVertexCommand | 删除顶点 | 添加该顶点（恢复） |
| ReplaceFrameCommand | 替换帧图片 | 恢复原图片 |
| CreateAnimationCommand | 创建动画分组 | 删除该分组 |
| DeleteAnimationCommand | 删除动画分组 | 恢复该分组 |
| ModifyAnimationCommand | 修改动画参数 | 恢复原参数 |
| AddFrameEventCommand | 添加帧事件 | 删除该事件 |

---

## 7. 核心工作流程

```
用户工作流程：

1. 启动预览器
2. 新建/打开项目
   - [新建] → 设置项目名称 → 导入精灵表单
   - [打开] → 选择.json项目文件 → 加载所有数据

3. 导入精灵表单（新建项目时）
   - 选择精灵表单图片文件
   - 设置切分参数（帧宽、帧高、列数、行数）
   - 系统自动切分并显示帧缩略图

4. 编辑动画分组
   - 创建动画分组（idle, attack, walk...）
   - 将帧分配到分组
   - 设置帧时长、循环、停顿倍数、帧事件

5. 编辑碰撞区域
   - 选择帧和碰撞类型
   - [预设形状] → 选择形状 → 在帧中心生成 → 拖拽调整
   - [自由绘制] → 点击添加顶点 → 连接成多边形

6. 预览动画播放
   - 选择动画分组 → 点击播放 → 观察效果

7. 调整修改（循环步骤4-6）
   - 撤销/重做操作
   - 替换单帧图片

8. 保存项目（Ctrl+S）
   - 生成.json项目文件

9. 导出资源
   - 选择导出目录
   - 设置角色名称
   - 系统执行帧重排、生成合并精灵表单、生成Java代码

10. 复制导出文件到游戏项目
```

---

## 8. 技术要点总结

| 要点 | 说明 |
|------|------|
| FXGL 21 AnimationChannel API | 参数顺序：image, frameDuration(Duration), framesPerRow, totalFrames, startFrame, endFrame |
| 多边形碰撞实现 | 导出顶点坐标数据，游戏层自行实现碰撞检测逻辑 |
| 帧重排机制 | 导出时重新排列精灵表单，确保动画帧连续 |
| JavaFX属性绑定 | 使用JavaFX Properties实现Model与View的数据同步 |
| 像素缩放预览 | PreviewCanvas支持放大查看像素细节（最高800%） |

---

## 9. 项目目录结构（建议）

```
fxgl-animation-previewer/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── previewer/
│   │   │           ├── PreviewerApp.java          # 应用入口
│   │   │           ├── controller/
│   │   │           │   ├── MainController.java
│   │   │           │   ├── FrameController.java
│   │   │           │   ├── CollisionController.java
│   │   │           │   ├── ExportController.java
│   │   │           │   └── UndoManager.java
│   │   │           ├── model/
│   │   │           │   ├── Project.java
│   │   │           │   ├── SpriteSheet.java
│   │   │           │   ├── AnimationGroup.java
│   │   │           │   ├── FrameCollisions.java
│   │   │           │   ├── CollisionPolygon.java
│   │   │           │   ├── PresetShape.java
│   │   │           │   └── command/
│   │   │           │       ├── UndoableCommand.java
│   │   │           │       ├── AddCollisionCommand.java
│   │   │           │       ├── ...其他命令类
│   │   │           ├── view/
│   │   │           │   ├── MainWindow.java
│   │   │           │   ├── PreviewCanvas.java
│   │   │           │   ├── FrameTimeline.java
│   │   │           │   ├── PropertyPanel.java
│   │   │           │   └── dialog/
│   │   │           │       ├── ImportDialog.java
│   │   │           │       ├── ExportDialog.java
│   │   │           │       └── AnimationDialog.java
│   │   │           └── service/
│   │   │               ├── ImageService.java
│   │   │               ├── ExportService.java
│   │   │               └── ProjectService.java
│   │   └── resources/
│   │       ├── fxml/                               # FXML布局文件（可选）
│   │       ├── styles/
│   │       │   └── main.css                        # 样式文件
│   │       └── templates/
│   │           ├── AnimConfigTemplate.java.txt     # 代码模板
│   │           └── FactoryTemplate.java.txt
│   └── test/
│       └── java/
│           └── com/
│               └── previewer/
│                   ├── service/
│                   │   ├── ImageServiceTest.java
│                   │   ├── ExportServiceTest.java
│                   │   └── ProjectServiceTest.java
│                   └── model/
│                       └── ProjectTest.java
├── build.gradle
├── settings.gradle
└── README.md
```