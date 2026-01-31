plugins {
    kotlin("jvm")
}

// Domain module: PURE Kotlin with coroutines and logging
dependencies {
    // Kotlin Coroutines for async support
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    // SLF4J API for logging (no implementation - provided at runtime)
    implementation("org.slf4j:slf4j-api:2.0.12")
}