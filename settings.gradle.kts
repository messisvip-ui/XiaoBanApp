// =============================================================================
// 小伴 App - settings.gradle.kts
// =============================================================================
// 项目设置文件，配置仓库源、插件管理、以及子模块包含。
// =============================================================================

pluginManagement {
    repositories {
        // Google 仓库（AGP、AndroidX 等）
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        // Maven Central（Kotlin、主流开源库）
        mavenCentral()
        // Gradle 插件门户
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositories {
        google()
        mavenCentral()
        // JitPack（用于一些 GitHub 上的开源库）
        maven { url = uri("https://jitpack.io") }
    }
}

// 项目名称
rootProject.name = "XiaoBan"

// 包含的子模块
include(":app")
