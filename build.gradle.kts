plugins {
    java
    id("org.springframework.boot") version "4.0.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.itsm"
version = "0.0.1-SNAPSHOT"
description = "itsm-beleg"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter") // Core
    implementation("org.springframework.boot:spring-boot-starter-web") // MVC, synchron
    implementation("io.github.cdimascio:dotenv-java:3.2.0") // Dotenv
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
