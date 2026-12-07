plugins {
    kotlin("jvm") version "2.4.10"
    kotlin("plugin.serialization") version "2.4.10"
    application
    jacoco
    // Documentation (lab 09)
    id("org.jetbrains.dokka") version "2.0.0"
    // Code style / linting (lab 09)
    id("org.jlleitschuh.gradle.ktlint") version "13.0.0"
}

group = "ie.setu"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // JSON persistence
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")

    testImplementation(kotlin("test"))
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("ie.setu.MainKt")
}

// Lets `./gradlew run` read from the keyboard.
tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

// ---------- Testing & coverage (lab 09) ----------

// The console UI and the entry point are verified manually; coverage is measured on the logic layers.
val coverageExcludes = listOf("**/ui/**", "**/MainKt*")

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
    classDirectories.setFrom(
        sourceSets.main.get().output.classesDirs.asFileTree.matching { exclude(coverageExcludes) }
    )
}

// ---------- Runnable jar with dependencies (lab 09) ----------

tasks.jar {
    manifest {
        attributes["Main-Class"] = "ie.setu.MainKt"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from({ configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) } })
}

// ---------- KDoc site (lab 09/10) ----------

dokka {
    moduleName.set("CineLog")
    dokkaSourceSets.main {
        includes.from("docs/module.md")
    }
}
