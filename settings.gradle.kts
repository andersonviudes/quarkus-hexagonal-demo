rootProject.name = "quarkus-hexagonal-demo"

pluginManagement {
    val quarkusPluginVersion: String by settings
    val kotlinVersion: String by settings
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("io.quarkus") version quarkusPluginVersion
        kotlin("jvm") version kotlinVersion
        kotlin("plugin.allopen") version kotlinVersion
    }
}

include("domain")
include("rest")
project(":rest").projectDir = File("in/rest")
include("data")
project(":data").projectDir = File("out/data")
include("app")