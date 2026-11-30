import org.jetbrains.changelog.ChangelogPluginConstants
import org.jetbrains.changelog.ChangelogSectionUrlBuilder
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

plugins {
    kotlin("jvm") version "1.9.22"
    kotlin("plugin.spring") version "1.9.22"
    kotlin("plugin.jpa") version "1.9.22"
    id("org.springframework.boot") version "3.2.1"
    id("io.spring.dependency-management") version "1.1.4"
    id("org.jlleitschuh.gradle.ktlint") version "12.1.0"
    id("net.researchgate.release") version "3.0.2"
    id("org.openapi.generator") version "7.4.0"
    id("org.jetbrains.changelog") version "2.2.0"
}

group = "com.noctuai"

java {
    sourceCompatibility = JavaVersion.VERSION_21
}

tasks.bootJar {
    archiveFileName = "nct-reporting-service.${archiveExtension.get()}"
}

repositories {
    nctMaven()
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.Embeddable")
    annotation("jakarta.persistence.MappedSuperclass")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("io.github.oshai:kotlin-logging-jvm:6.0.1")
    implementation("org.flywaydb:flyway-core")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.3.0")
    runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(group = "org.mockito")
    }
    testImplementation("org.springframework.kafka:spring-kafka-test")
    testImplementation("org.awaitility:awaitility-kotlin")
    testImplementation("com.ninja-squad:springmockk:4.0.2")
    testImplementation("io.rest-assured:spring-mock-mvc-kotlin-extensions")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:postgresql")
}

extra["kotlin-coroutines.version"] = "1.8.0"

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
        jvmTarget = JvmTarget.JVM_21
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

val generatedResourcesDir = layout.buildDirectory.dir("generated-resources").get().toString()
val staticResourcesDir = "$projectDir/src/main/resources/static"

openApiGenerate {
    val generatedPackageName = "generated.com.noctuai.reportingservice"
    inputSpec = "$staticResourcesDir/openapi/openapi.yaml"
    generatorName = "kotlin-spring"
    outputDir = generatedResourcesDir
    packageName = generatedPackageName
    apiPackage = "$generatedPackageName.api"
    modelPackage = "$generatedPackageName.model"
    configOptions = mapOf(
        "interfaceOnly" to "true",
        "skipDefaultInterface" to "true",
        "basePackage" to generatedPackageName,
        "useSpringBoot3" to "true",
        "exceptionHandler" to "false",
        "useTags" to "true",
        "enumPropertyNaming" to "original",
    )
}

tasks.register<GenerateTask>("generate-nct-standalone-client-openapi") {
    val generatedPackageName = "generated.com.noctuai.reportingservice.client.nctstandalone"
    inputSpec = "$staticResourcesDir/openapi/client/nct-standalone/nct-standalone-openapi.yaml"
    generatorName = "kotlin"
    outputDir = generatedResourcesDir
    packageName = generatedPackageName
    apiPackage = "$generatedPackageName.api"
    modelPackage = "$generatedPackageName.model"
    library = "jvm-spring-webclient"
    configOptions = mapOf(
        "enumPropertyNaming" to "original",
        "useSpringBoot3" to "true",
        "useTags" to "true",
        "serializationLibrary" to "jackson",
    )
}

kotlin.sourceSets.main {
    kotlin.srcDir("$generatedResourcesDir/src/main/kotlin")
}

tasks.compileKotlin {
    dependsOn(tasks.withType<GenerateTask>())
}

tasks.withType<BaseKtLintCheckTask> {
    dependsOn(tasks.withType<GenerateTask>())
}

ktlint {
    filter {
        exclude("**/generated/**")
    }
}

release {
    buildTasks = emptyList()
    git {
        requireBranch = ""
        pushToRemote = "origin"
    }
}

changelog {
    repositoryUrl = "https://bitbucket.org/noctuai/nct-reporting-service"
    introduction = """
        All notable changes to this project will be documented in this file.

        The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
        and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
    """.trimIndent()
    groups = ChangelogPluginConstants.GROUPS + "Maintenance"
    sectionUrlBuilder = ChangelogSectionUrlBuilder { url, currentVersion, previousVersion, isUnreleased ->
        url + when {
            isUnreleased -> previousVersion?.let { "/branches/compare/HEAD%0D$it" } ?: "/commits"
            previousVersion == null -> "/commits/$currentVersion"
            else -> "/branches/compare/$currentVersion%0D$previousVersion"
        }
    }
}

fun RepositoryHandler.nctMaven() = maven {
    url = uri("https://nexus.noctuai.com/repository/maven-public/")
    credentials {
        username = property("nctUser") as String
        password = property("nctPassword") as String
    }
}

tasks.processResources {
    from(rootProject.file("LICENSE")) {
        into("META-INF")
    }
}
