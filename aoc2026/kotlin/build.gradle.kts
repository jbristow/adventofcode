plugins {
    kotlin("jvm") version "2.5.0"
    id("dev.detekt") version "2.0.0-alpha.7"
    id("org.jlleitschuh.gradle.ktlint") version "14.2.0"
}

version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}
kotlin {
    jvmToolchain(25)
}


dependencies {
    implementation(kotlin("stdlib"))
    implementation(kotlin("reflect"))
    testImplementation(kotlin("test"))
    implementation("io.arrow-kt:arrow-core:2.3.0")
}

