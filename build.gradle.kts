val gsonVersion = "2.15.0"
val junitJupiterVersion = "6.1.3"
val kafkaClientsVersion = "4.4.0"
val kotestVersion = "6.2.7"
val ktorVersion = "3.6.2"
val kotlinxCoroutinesTestVersion = "1.11.0"
val logbackClassicVersion = "1.6.8"
val logbackEncoderVersion = "9.0"
val testcontainersVersion = "2.0.5"
val wiremockVersion = "3.13.2"

plugins {
    application
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
}

group = "no.navikt"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation("io.ktor:ktor-client-logging-jvm:$ktorVersion")
    implementation("io.ktor:ktor-client-core:$ktorVersion")
    implementation("io.ktor:ktor-client-cio:$ktorVersion")
    implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")

    // Kafka
    implementation("at.yawk.lz4:lz4-java:1.15.0")
    implementation("org.apache.kafka:kafka-clients:$kafkaClientsVersion") {
        // "Fikser CVE-2025-12183 - lz4-java >1.8.1 har sårbar versjon (transitive dependency fra kafka-clients:4.1.0)"
        exclude("org.lz4", "lz4-java")
    }

    implementation("ch.qos.logback:logback-classic:$logbackClassicVersion")
    implementation("net.logstash.logback:logstash-logback-encoder:$logbackEncoderVersion")
    implementation("com.google.code.gson:gson:$gsonVersion")

    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:$junitJupiterVersion")
    testImplementation("io.ktor:ktor-client-mock:$ktorVersion")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:$kotlinxCoroutinesTestVersion")
    testImplementation("org.testcontainers:testcontainers:$testcontainersVersion")
    testImplementation("org.testcontainers:testcontainers-kafka:$testcontainersVersion")
    testImplementation("io.kotest:kotest-assertions-core:$kotestVersion")
    testImplementation("io.kotest:kotest-assertions-json:$kotestVersion")
    testImplementation("org.wiremock:wiremock-standalone:$wiremockVersion")

    constraints {
        implementation("org.jetbrains.kotlinx:kotlinx-datetime") {
            version { require("0.8.0-0.6.x-compat") }
            because("Beholder kompatibilitetsvarianten ved oppgradering av Ktor")
        }
        implementation("org.xerial.snappy:snappy-java") {
            version { require("1.1.10.12") }
            because("Sikkerhetsoppdatering av transitiv avhengighet")
        }
        implementation("tools.jackson.core:jackson-core") {
            version { require("3.3.0") }
            because("versjoner <= 3.2.0 har sårbarhet. inkludert i logstash-logback-encoder:9.0")
        }
        testImplementation("org.apache.commons:commons-lang3") {
            version { require("3.22.0") }
            because("Oppdaterer transitiv testavhengighet")
        }
        testImplementation("net.minidev:json-smart") {
            version { require("2.6.1") }
            because("Oppdaterer transitiv testavhengighet")
        }
    }
}

kotlin {
    jvmToolchain(21)
}

tasks {
    test {
        dependsOn(installDist)
        useJUnitPlatform()
    }
}

application {
    mainClass.set("JobKt")
}
