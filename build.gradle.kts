import java.util.Properties

plugins {
    kotlin("jvm") version "2.2.21"
    kotlin("plugin.spring") version "2.2.21"
    kotlin("plugin.serialization") version "2.2.21"
    id("org.springframework.boot") version "4.0.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.github.catizard"
version = "0.0.1-SNAPSHOT"
description = "ginger"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webclient")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("io.projectreactor.kotlin:reactor-kotlin-extensions")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
    implementation("org.mybatis.spring.boot:mybatis-spring-boot-starter:4.0.0")
    implementation("tools.jackson.module:jackson-module-kotlin")
    implementation("io.github.pdvrieze.xmlutil:core-jdk:0.91.3")
    implementation("io.github.pdvrieze.xmlutil:serialization:0.91.3")
    implementation("io.github.oshai:kotlin-logging-jvm:7.0.3")
    implementation("com.github.Catizard:kbmstable-parser:1.0.1") {
        exclude(group = "org.slf4j", module = "slf4j-simple")
    }
    implementation("org.lionsoul:ip2region:3.3.7")

    runtimeOnly("org.mariadb.jdbc:mariadb-java-client")

    // Basic test stuff
    testImplementation("org.springframework.boot:spring-boot-starter-webclient-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
    // Mybatis
    testImplementation("org.mybatis.spring.boot:mybatis-spring-boot-starter-test:4.0.0")
    // Test database connection
    testImplementation("org.testcontainers:testcontainers:2.0.5")
    testImplementation("org.testcontainers:mariadb:1.17.4")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter:2.0.5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // JJWT
    implementation("io.jsonwebtoken:jjwt-api:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")
    // BCRYPT
    implementation("org.mindrot:jbcrypt:0.4")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()

    systemProperty("user.timezone", "Asia/Shanghai")

    val envFile = rootProject.file(".env")
    if (envFile.exists()) {
        val properties = Properties()
        envFile.inputStream().use { properties.load(it) }
        environment(properties.map { it.key.toString() to it.value.toString() }.toMap())
    }
}
