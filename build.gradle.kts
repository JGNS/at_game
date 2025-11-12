buildscript {
    //repositories 可以省略
    repositories {
        mavenCentral()
    }
    //必须添加
    dependencies {
        classpath("com.tencent.vasdolly:plugin:3.0.6")
    }
}

plugins {
    @Suppress("DSL_SCOPE_VIOLATION")
    alias(libs.plugins.com.android.application) apply false
    alias(libs.plugins.org.jetbrains.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.com.android.library) apply false
    alias(libs.plugins.ksp) apply false
}

// kotiln-dsl
tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}