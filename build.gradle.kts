import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import io.izzel.taboolib.gradle.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_1_8


plugins {
    java
    id("io.izzel.taboolib") version "2.0.36"
    id("org.jetbrains.kotlin.jvm") version "2.2.0"
}

taboolib {
    env {
        install(Basic)
        install(Bukkit)
        install(Kether)
        install(JavaScript)
        install(Jexl)
        install(MinecraftChat)
        install(MinecraftEffect)
        install(BukkitHook)
        install(BukkitNMS, BukkitNMSUtil)
    }
    description {
        name = "BaikirutoKether"
        dependencies {
            name("Baikiruto")
        }
    }
    version { taboolib = "6.2.4-e7fd043" }
}

repositories {
    maven("https://repo.aeoliancloud.com/repository/releases")
    mavenCentral()
}

dependencies {
    compileOnly("org.tabooproject.baikiruto:Baikiruto:1.4.0:api")
    compileOnly("org.tabooproject.baikiruto:Baikiruto:1.4.0:sources")
    compileOnly("ink.ptms.core:v12004:12004:mapped")
    compileOnly("ink.ptms.core:v12004:12004:universal")
    compileOnly(kotlin("stdlib"))
    compileOnly(fileTree("libs"))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        jvmTarget.set(JVM_1_8)
        freeCompilerArgs.add("-Xjvm-default=all")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}