// Shared library: domain entity, repository, Redis cache, config. Both services
// depend on it. No `org.springframework.boot` plugin here (it's a library, not a
// runnable app) — we just import the Spring Boot BOM for dependency versions.
plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    kotlin("plugin.jpa")
    id("io.spring.dependency-management")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:3.3.4")
    }
}

dependencies {
    // `api` so downstream service modules inherit these transitively.
    api("org.springframework.boot:spring-boot-starter-data-jpa")
    api("org.springframework.boot:spring-boot-starter-data-redis")
    api("org.flywaydb:flyway-core")
    api("org.flywaydb:flyway-database-postgresql")
    api("com.fasterxml.jackson.module:jackson-module-kotlin")
    api("org.jetbrains.kotlin:kotlin-reflect")
    runtimeOnly("org.postgresql:postgresql")

    // Distributed (Redis-backed) rate limiting, shared across instances.
    api("com.bucket4j:bucket4j-core:8.10.1")
    api("com.bucket4j:bucket4j-redis:8.10.1")

    // Servlet API for the client-IP helper; provided at runtime by the web services.
    compileOnly("jakarta.servlet:jakarta.servlet-api")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}
