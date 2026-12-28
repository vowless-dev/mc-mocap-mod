pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.fabricmc.net")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.kikugie.dev/releases")
    }
    plugins {
        id("net.fabricmc.fabric-loom") version "1.20.2"
        id("net.fabricmc.fabric-loom-remap") version "1.20.2"
        id("net.neoforged.moddev") version "2.0.151"
        id("net.neoforged.moddev.legacyforge") version "2.0.151"
        id("net.minecraftforge.gradle") version "[7.0.17,8)"
        id("net.minecraftforge.renamer") version "1.1.0"
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// every Minecraft version and loader is a node with its own build script (see genmulti.py), all of them share src/
stonecutter {
    create(rootProject) {
        version("1.20.1-fabric", "1.20.1").buildscript("build.fabric-1.20.1.gradle")
        version("1.20.1-forge", "1.20.1").buildscript("build.forge-1.20.1.gradle")
        version("1.20.2-fabric", "1.20.2").buildscript("build.fabric-1.20.1.gradle")
        version("1.20.2-neoforge", "1.20.2").buildscript("build.neoforge-1.20.2.gradle")
        version("1.20.2-forge", "1.20.2").buildscript("build.forge-1.20.2.gradle")
        version("1.20.4-fabric", "1.20.4").buildscript("build.fabric-1.20.1.gradle")
        version("1.20.4-neoforge", "1.20.4").buildscript("build.neoforge-1.20.4.gradle")
        version("1.20.4-forge", "1.20.4").buildscript("build.forge-1.20.4.gradle")
        version("1.20.6-fabric", "1.20.6").buildscript("build.fabric-1.20.1.gradle")
        version("1.20.6-neoforge", "1.20.6").buildscript("build.neoforge-1.20.4.gradle")
        version("1.20.6-forge", "1.20.6").buildscript("build.forge-1.20.6.gradle")
        version("1.21.1-fabric", "1.21.1").buildscript("build.fabric-1.20.1.gradle")
        version("1.21.1-neoforge", "1.21.1").buildscript("build.neoforge-1.20.4.gradle")
        version("1.21.1-forge", "1.21.1").buildscript("build.forge-1.20.6.gradle")
        version("1.21.3-fabric", "1.21.3").buildscript("build.fabric-1.20.1.gradle")
        version("1.21.3-neoforge", "1.21.3").buildscript("build.neoforge-1.20.4.gradle")
        version("1.21.3-forge", "1.21.3").buildscript("build.forge-1.20.6.gradle")
        version("1.21.4-fabric", "1.21.4").buildscript("build.fabric-1.21.4.gradle")
        version("1.21.4-neoforge", "1.21.4").buildscript("build.neoforge-1.20.4.gradle")
        version("1.21.4-forge", "1.21.4").buildscript("build.forge-1.20.6.gradle")
        version("1.21.5-fabric", "1.21.5").buildscript("build.fabric-1.21.4.gradle")
        version("1.21.5-neoforge", "1.21.5").buildscript("build.neoforge-1.20.4.gradle")
        version("1.21.5-forge", "1.21.5").buildscript("build.forge-1.20.6.gradle")
        version("1.21.8-fabric", "1.21.8").buildscript("build.fabric-1.21.4.gradle")
        version("1.21.8-neoforge", "1.21.8").buildscript("build.neoforge-1.20.4.gradle")
        version("1.21.8-forge", "1.21.8").buildscript("build.forge-1.20.6.gradle")
        version("1.21.10-fabric", "1.21.10").buildscript("build.fabric-1.21.4.gradle")
        version("1.21.10-neoforge", "1.21.10").buildscript("build.neoforge-1.20.4.gradle")
        version("1.21.10-forge", "1.21.10").buildscript("build.forge-1.20.6.gradle")
        version("1.21.11-fabric", "1.21.11").buildscript("build.fabric-1.21.4.gradle")
        version("1.21.11-neoforge", "1.21.11").buildscript("build.neoforge-1.20.4.gradle")
        version("1.21.11-forge", "1.21.11").buildscript("build.forge-1.20.6.gradle")
        version("26.1-fabric", "26.1").buildscript("build.fabric-26.1.gradle")
        version("26.1-neoforge", "26.1").buildscript("build.neoforge-1.20.4.gradle")
        version("26.1-forge", "26.1").buildscript("build.forge-26.1.gradle")
        version("26.2-fabric", "26.2").buildscript("build.fabric-26.1.gradle")
        version("26.2-neoforge", "26.2").buildscript("build.neoforge-1.20.4.gradle")
        version("26.2-forge", "26.2").buildscript("build.forge-26.1.gradle")
        version("26.3-fabric", "26.3").buildscript("build.fabric-26.1.gradle")
        version("26.3-neoforge", "26.3").buildscript("build.neoforge-1.20.4.gradle")
        version("26.3-forge", "26.3").buildscript("build.forge-26.1.gradle")
        version("26.4-fabric", "26.4").buildscript("build.fabric-26.1.gradle")
        version("26.4-neoforge", "26.4").buildscript("build.neoforge-1.20.4.gradle")
        version("26.4-forge", "26.4").buildscript("build.forge-26.1.gradle")
        vcsVersion = "26.4-forge"
    }
}

rootProject.name = "mocap-cpm"
