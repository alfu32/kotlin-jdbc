import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm") version "1.9.24"
    id("org.jetbrains.dokka") version "1.9.20"
    `maven-publish`
}

repositories {
    mavenCentral()
}

dependencies {
    api("org.jetbrains.kotlin:kotlin-reflect:1.9.24")
    api("com.zaxxer:HikariCP:3.1.0")
    api("org.jetbrains:annotations:15.0")
    api("com.vladsch.boxed-json:boxed-json:0.5.32")
    api("joda-time:joda-time:2.9.9")
    api("org.slf4j:slf4j-api:1.7.25")

    testImplementation(kotlin("test-junit"))
    testImplementation("junit:junit:4.12")
    testImplementation("org.hamcrest:hamcrest-core:1.3")
    testImplementation("com.h2database:h2:1.4.196")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
    withSourcesJar()
}

tasks.withType<KotlinCompile>().configureEach {
    kotlinOptions.jvmTarget = "1.8"
}

tasks.test {
    useJUnit()
    testLogging { events("failed"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}

val javadocJar by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    from(tasks.dokkaJavadoc)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifact(javadocJar)
            pom {
                name.set("Kotlin-JDBC")
                description.set("A thin library that exposes JDBC API with the convenience of Kotlin and gets out of the way when not needed.")
                url.set("https://github.com/alfu32/kotlin-jdbc")
                licenses {
                    license {
                        name.set("MIT")
                        url.set("https://github.com/alfu32/kotlin-jdbc/blob/master/LICENSE")
                    }
                }
                developers {
                    developer {
                        name.set("Vladimir Schneider")
                        organization.set("vladsch.com")
                    }
                }
                scm {
                    connection.set("scm:git:git@github.com:alfu32/kotlin-jdbc.git")
                    url.set("https://github.com/alfu32/kotlin-jdbc")
                }
            }
        }
    }
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/alfu32/kotlin-jdbc")
            credentials {
                username = System.getenv("GITHUB_ACTOR") ?: findProperty("gpr.user") as String?
                password = System.getenv("GITHUB_TOKEN") ?: findProperty("gpr.key") as String?
            }
        }
    }
}
