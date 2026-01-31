plugins {
    kotlin("jvm")
    kotlin("plugin.allopen")
    id("io.quarkus")
}

val quarkusPlatformGroupId: String by project
val quarkusPlatformArtifactId: String by project
val quarkusPlatformVersion: String by project

dependencies {
    // Wires all modules together
    implementation(project(":domain"))
    implementation(project(":rest"))
    implementation(project(":data"))

    // Kotlin Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    // Quarkus BOM
    implementation(enforcedPlatform("${quarkusPlatformGroupId}:${quarkusPlatformArtifactId}:${quarkusPlatformVersion}"))

    // Quarkus Core
    implementation("io.quarkus:quarkus-kotlin")
    implementation("io.quarkus:quarkus-arc")
    implementation("io.quarkus:quarkus-rest-jackson")

    // Quarkus Hibernate Reactive with Panache (R2DBC/Reactive)
    implementation("io.quarkus:quarkus-hibernate-reactive-panache-kotlin")
    implementation("io.quarkus:quarkus-reactive-pg-client")
    implementation("io.quarkus:quarkus-vertx")

    // Mutiny Kotlin extensions for coroutines integration
    implementation("io.smallrye.reactive:mutiny-kotlin")

    // Flyway Database Migrations (requires JDBC)
    implementation("io.quarkus:quarkus-flyway")
    implementation("io.quarkus:quarkus-jdbc-postgresql")

    // OpenAPI / Swagger UI
    implementation("io.quarkus:quarkus-smallrye-openapi")
    implementation("io.quarkus:quarkus-swagger-ui")

    // Kotlin
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")

    // Jackson Kotlin Module for proper Kotlin data class serialization
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    // Testing
    testImplementation("io.quarkus:quarkus-junit5")
    testImplementation("io.rest-assured:rest-assured")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}

allOpen {
    annotation("jakarta.ws.rs.Path")
    annotation("jakarta.enterprise.context.ApplicationScoped")
    annotation("jakarta.enterprise.context.RequestScoped")
    annotation("jakarta.persistence.Entity")
}

tasks.withType<Test> {
    useJUnitPlatform()
    systemProperty("java.util.logging.manager", "org.jboss.logmanager.LogManager")
}

// ==========================================
// Native Image Build Configuration
// ==========================================

// Task to build native image locally (requires GraalVM with native-image)
tasks.register<Exec>("nativeBuild") {
    group = "build"
    description = "Build native executable (requires GraalVM with native-image installed)"

    workingDir = rootDir
    commandLine = listOf(
        "./gradlew",
        ":app:build",
        "-Dquarkus.native.enabled=true",
        "-Dquarkus.package.jar.enabled=false",
        "-x", "test"
    )
}

// Task to build native image using Docker (no GraalVM required)
tasks.register<Exec>("nativeBuildDocker") {
    group = "build"
    description = "Build native executable using Docker container (no local GraalVM required)"

    workingDir = rootDir
    commandLine = listOf(
        "./gradlew",
        ":app:build",
        "-Dquarkus.native.enabled=true",
        "-Dquarkus.package.jar.enabled=false",
        "-Dquarkus.native.container-build=true",
        "-x", "test"
    )
}

// Task to run the native executable
tasks.register<Exec>("nativeRun") {
    group = "application"
    description = "Run the native executable"

    workingDir = projectDir
    commandLine = listOf("${layout.buildDirectory.get()}/app-0.1-runner")
}