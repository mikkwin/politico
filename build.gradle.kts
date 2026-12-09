plugins {
    kotlin("jvm") version "2.4.10"
    java
    id("com.gradleup.shadow") version "9.2.2"
}

group = "me.user.politico"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.2.build.44-alpha")
    implementation("org.xerial:sqlite-jdbc:3.45.1.0")
    implementation("com.zaxxer:HikariCP:6.2.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
    testRuntimeOnly("io.papermc.paper:paper-api:26.2.build.44-alpha")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.11.4")
}

kotlin {
    jvmToolchain(25)
}

tasks.register<Copy>("copyJar") {
    dependsOn(tasks.shadowJar)

    from(tasks.shadowJar.get().archiveFile)
    into("/Users/mikkelwinther/Documents/personlig/minecraft_sjov/plugins")
}

tasks.jar {
    archiveClassifier.set("plain")
}

tasks.shadowJar {
    archiveClassifier.set("")
}

tasks.test {
    useJUnitPlatform()
}

tasks.build {
    dependsOn(tasks.shadowJar)
    finalizedBy("copyJar")
}
