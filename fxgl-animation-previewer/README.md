# FXGL Animation Previewer

FXGL帧动画预览器 - 用于在FXGL游戏开发中预览和编辑像素帧动画的独立JavaFX桌面应用程序。

## 功能特性

- **精灵表单导入**: 支持导入PNG/JPG/BMP格式精灵表单，自动切分帧图像
- **动画分组管理**: 创建、编辑、删除动画分组，设置帧时长、循环、停顿倍数
- **碰撞区域编辑**: 支持多边形碰撞区域编辑，预设形状（矩形、圆形、三角形、菱形）
- **撤销/重做**: 支持30步历史记录的撤销和重做操作
- **动画预览**: 实时预览动画播放效果
- **FXGL代码导出**: 自动生成可直接用于FXGL 21项目的Java代码

## 技术栈

- FXGL 21
- JavaFX 17
- Java 21
- Maven

## 构建和运行

```bash
# 编译项目
mvn compile

# 运行应用
mvn javafx:run

# 打包可执行JAR
mvn package

# 运行测试
mvn test

# 清理构建
mvn clean
```

## 项目结构

```
fxgl-animation-previewer/
├── src/main/java/com/previewer/
│   ├── PreviewerApp.java          # 应用入口
│   ├── controller/                # 控制器层
│   │   ├── MainController.java
│   │   ├── FrameController.java
│   │   ├── CollisionController.java
│   │   └── ExportController.java
│   ├── model/                     # 数据模型层
│   │   ├── Project.java
│   │   ├── SpriteSheet.java
│   │   ├── AnimationGroup.java
│   │   ├── FrameCollisions.java
│   │   ├── CollisionPolygon.java
│   │   └── command/               # 命令模式
│   ├── service/                   # 服务层
│   │   ├── ImageService.java
│   │   ├── ExportService.java
│   │   └── ProjectService.java
│   └── view/                      # 视图层
│       ├── MainWindow.java
│       ├── PreviewCanvas.java
│       ├── FrameTimeline.java
│       ├── PropertyPanel.java
│       └── dialog/
├── src/main/resources/
│   └── styles/main.css            # CSS样式
├── src/test/java/                 # 单元测试
└── build.gradle
```

## 使用说明

### 1. 新建项目

使用 `Ctrl+N` 或菜单 `文件 -> 新建项目` 创建新项目，输入项目名称后导入精灵表单。

### 2. 导入精灵表单

设置精灵表单参数：
- 图片路径
- 帧宽度（像素）
- 帧高度（像素）
- 列数
- 行数

### 3. 创建动画分组

创建动画分组如 `idle`, `attack`, `walk` 等，设置：
- 包含的帧索引
- 帧时长（秒）
- 是否循环播放
- 帧停顿倍数（可选）
- 帧事件标记（可选）

### 4. 编辑碰撞区域

选择帧后，使用预设形状或自由绘制碰撞多边形：
- 被攻击碰撞（蓝色显示）
- 攻击碰撞（红色显示）

### 5. 导出资源

导出生成以下文件：
- `{name}_original.png` - 原始精灵表单
- `{name}_merged.png` - 合并精灵表单（帧已重排）
- `{Name}AnimConfig.java` - 动画配置数据类
- `{Name}Factory.java` - Entity工厂类

## 导出代码使用

将导出的文件复制到FXGL项目中：

```java
// 在游戏初始化中注册工厂
FXGL.getGameWorld().addEntityFactory(new SlimeFactory());

// 生成实体
Entity slime = FXGL.getGameWorld().spawn("slime", 100, 100);

// 播放动画
slimeFactory.playAnimation(slime, "attack");
```

## 键盘快捷键

| 快捷键 | 功能 |
|--------|------|
| Ctrl+N | 新建项目 |
| Ctrl+O | 打开项目 |
| Ctrl+S | 保存项目 |
| Ctrl+E | 导出资源 |
| Ctrl+Z | 撤销 |
| Ctrl+Y | 重做 |
| Ctrl++ | 放大预览 |
| Ctrl+- | 缩小预览 |
| Ctrl+0 | 重置缩放 |
| Left/Right | 切换帧 |
| Space | 播放/停止动画 |
| Delete | 删除选中顶点 |
| Escape | 停止动画 |

## 许可证

MIT License