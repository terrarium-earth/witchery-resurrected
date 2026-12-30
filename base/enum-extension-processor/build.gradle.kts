plugins {
    kotlin("jvm")
    kotlin("plugin.serialization") version "2.2.0"
    id("com.google.devtools.ksp")
}

dependencies {
    implementation("com.google.devtools.ksp:symbol-processing-api:2.2.0-2.0.2")
    implementation("org.ow2.asm:asm-commons:9.9")
    implementation("com.google.guava:guava:33.5.0-jre")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")

    ksp(group = "dev.zacsweers.autoservice", name = "auto-service-ksp", version = "1.2.0")
    compileOnly(group = "com.google.auto.service", name = "auto-service-annotations", version = "1.1.1")
}
