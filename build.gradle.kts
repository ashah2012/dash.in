plugins {
    val kotlinVersion = "1.9.25"
    id("org.springframework.boot") version "3.3.4" apply false
    id("io.spring.dependency-management") version "1.1.6" apply false
    kotlin("jvm") version kotlinVersion apply false
    kotlin("plugin.spring") version kotlinVersion apply false
    kotlin("plugin.jpa") version kotlinVersion apply false
}

subprojects {
    group = "dev.dashin"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }
}
