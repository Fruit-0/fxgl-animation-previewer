package com.previewer;

/**
 * JavaFX 应用启动器
 *
 * 这个类用于解决 IDE 直接运行时的模块加载问题。
 * JavaFX 11+ 不再包含在 JDK 中，直接运行 Application.launch() 会失败，
 * 因为 JavaFX 模块不在模块路径上。通过这个代理类启动，可以绕过这个限制。
 *
 * Maven 运行时（mvn javafx:run）会自动配置模块路径，所以不受影响。
 */
public class Launcher {
    public static void main(String[] args) {
        // 通过代理启动，JVM 会自动加载 JavaFX 模块
        PreviewerApp.main(args);
    }
}