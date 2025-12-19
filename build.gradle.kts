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
<<<<<<< HEAD

    // Spring Boot test starter (includes JUnit 5, Mockito, etc.)
=======
    implementation("org.apache.httpcomponents.client5:httpclient5:5.3")
    implementation("org.apache.httpcomponents.core5:httpcore5:5.2.4")
>>>>>>> feature_create
    testImplementation("org.springframework.boot:spring-boot-starter-test")

    // Optional: JUnit platform launcher for IDE/CLI test discovery
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Add Mockito Inline to enable inline mock maker and supposed to avoid self-attaching warnings
    testImplementation("org.mockito:mockito-inline:5.2.0")
}

tasks.withType<Test> {
    useJUnitPlatform()
}