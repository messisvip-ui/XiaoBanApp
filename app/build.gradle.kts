// =============================================================================
// 小伴 App - App Module build.gradle.kts
// =============================================================================
// 应用模块的构建配置，包含 Android 编译参数、Compose 设置、以及全部依赖。
// 使用 Version Catalog（libs.versions.toml）引用依赖版本。
// =============================================================================

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    // kapt 仍用于 Hilt 注解处理（Hilt 尚未完全迁移到 KSP）
    kotlin("kapt")
}

android {
    namespace = "com.xiaoban.app"
    compileSdk = 34

    // APK 输出文件名设为 xiaobanplus.apk
    applicationVariants.all {
        outputs.all {
            if (this is com.android.build.gradle.internal.api.BaseVariantOutputImpl) {
                outputFileName = "xiaobanplus.apk"
            }
        }
    }

    signingConfigs {
        create("release") {
            storeFile = signingConfigs.getByName("debug").storeFile
            storePassword = signingConfigs.getByName("debug").storePassword
            keyAlias = signingConfigs.getByName("debug").keyAlias
            keyPassword = signingConfigs.getByName("debug").keyPassword
        }
    }

    defaultConfig {
        applicationId = "com.xiaoban.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.0.1"

        // 测试 instrumentation runner
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 构建配置字段（BuildConfig）
        buildConfigField("String", "API_BASE_URL", "\"https://api.deepseek.com/\"")
        buildConfigField("String", "DEFAULT_MODEL", "\"deepseek-v4-flash\"")
        buildConfigField("Boolean", "ENABLE_LOG", "true")
    }

    buildTypes {
        // 调试构建配置
        debug {
            isDebuggable = true
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            buildConfigField("Boolean", "ENABLE_LOG", "true")
        }

        // 正式发布构建配置
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("Boolean", "ENABLE_LOG", "false")
        }
    }

    // Java/Kotlin 编译选项
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    // Compose 配置
    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        // Compose Compiler 版本需与 Kotlin 版本匹配
        // 参见：https://developer.android.com/jetpack/androidx/releases/compose-kotlin
        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
    }

    // 打包排除规则（避免重复文件冲突）
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/LICENSE*"
            excludes += "/META-INF/NOTICE*"
        }
    }
}

// Hilt KAPT 配置：允许 Hilt 通过 kapt 注入到非 Kotlin 类
kapt {
    correctErrorTypes = true
}

dependencies {
    // =========================================================================
    // AndroidX 核心
    // =========================================================================
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // =========================================================================
    // Jetpack Compose（使用 BOM 统一版本）
    // =========================================================================
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.foundation)
    // Compose 调试工具（仅在 debug 构建中包含）
    debugImplementation(libs.androidx.compose.ui.tooling)

    // =========================================================================
    // Navigation Compose（页面导航）
    // =========================================================================
    implementation(libs.androidx.navigation.compose)

    // =========================================================================
    // Room（本地数据库，用于存储对话记录、心情数据等）
    // =========================================================================
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    // Room 编译器使用 KSP（替代 kapt，编译更快）
    ksp(libs.androidx.room.compiler)

    // =========================================================================
    // Hilt（依赖注入框架）
    // =========================================================================
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    // Hilt 与 Navigation Compose 的集成（hiltViewModel()）
    implementation(libs.androidx.hilt.navigation.compose)

    // =========================================================================
    // 网络请求（Retrofit + OkHttp）
    // =========================================================================
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.gson)

    // =========================================================================
    // DataStore Preferences（键值对存储，用于用户设置）
    // =========================================================================
    implementation(libs.androidx.datastore.preferences)

    // =========================================================================
    // WorkManager（后台任务，用于定时提醒、数据同步等）
    // =========================================================================
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.work.runtime.ktx)

    // =========================================================================
    // Kotlinx Coroutines（协程）
    // =========================================================================
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // =========================================================================
    // Kotlinx Serialization JSON（JSON 序列化/反序列化）
    // =========================================================================
    implementation(libs.kotlinx.serialization.json)

    // =========================================================================
    // Lottie Compose（动画效果，如宠物动画、加载动画）
    // =========================================================================
    implementation(libs.lottie.compose)

    // =========================================================================
    // Accompanist（Compose 辅助库）
    // =========================================================================
    // 权限请求（相机、通知等权限管理）
    implementation(libs.accompanist.permissions)
    // 系统 UI 控制（状态栏、导航栏透明化）
    implementation(libs.accompanist.systemuicontroller)

    // =========================================================================
    // Coil Compose（异步图片加载，用于头像、宠物图片等）
    // =========================================================================
    implementation(libs.coil.compose)

    // =========================================================================
    // Vico（Compose 图表库，用于心情趋势折线图/柱状图）
    // ⚠️ 暂时注释：MVP 阶段使用 Compose Canvas 自绘心情趋势图
    // =========================================================================
    // implementation(libs.vico.compose)
    // implementation(libs.vico.compose.m3)

    // =========================================================================
    // Hilt WorkManager 集成（Worker 中使用 Hilt 注入）
    // =========================================================================
    implementation(libs.androidx.hilt.work)
    kapt(libs.androidx.hilt.work.compiler)

    // =========================================================================
    // Splash Screen API（启动画面）
    // =========================================================================
    implementation(libs.androidx.core.splashscreen)

    // =========================================================================
    // 测试依赖
    // =========================================================================
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
