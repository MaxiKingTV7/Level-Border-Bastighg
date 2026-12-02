// Basic Gradle configuration for LevelBorder-Bastighg
// This file is kept minimal since Maven (pom.xml) manages the build.
// Uncomment or adjust if you want to use Gradle directly.

plugins {
    // Java plugin if needed
    // id("java-library")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

// Dependencies are defined in pom.xml
// Uncomment if you need Gradle-specific dependencies
// dependencies {
//     compileOnly("io.papermc.paper:paper-api:26.3.build.+")
// }