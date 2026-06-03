// =============================================================================
// 小伴 App - 项目级别 build.gradle.kts
// =============================================================================
// 顶层构建文件，声明所有子模块共用的插件版本。
// 使用 Version Catalog（libs.versions.toml）统一管理版本号。
// =============================================================================

plugins {
    // 声明插件但不在根项目应用（apply = false），子模块按需引用
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
