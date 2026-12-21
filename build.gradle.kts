import dev.detekt.gradle.plugin.getSupportedKotlinVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType

val ktlintVersion = "1.8.0"
val mockkVersion = "1.14.13"
val klageAuthVersion = "0.4.0"
val logstashVersion = "9.0"
val springMockkVersion = "5.0.1"
val springDocVersion = "3.3.0"
val testContainersVersion = "2.0.5"
val threeTenExtraVersion = "1.11.0"
val archunitVersion = "1.5.1"
val opensearchVersion = "3.10.0"
val reactorSpringVersion = "1.0.1.RELEASE"
val kodeverkVersion = "4.0.4"
val ehcacheVersion = "3.12.0"
val logbackSyslog4jVersion = "1.0.0"
val otelVersion = "1.69.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

plugins {
    val kotlinVersion = "2.5.0"
    id("org.springframework.boot") version "4.2.1"
    kotlin("jvm") version kotlinVersion
    kotlin("plugin.spring") version kotlinVersion
    id("org.jlleitschuh.gradle.ktlint") version "15.0.1"
    id("dev.detekt") version "2.0.0-alpha.8"
    idea
}

apply(plugin = "io.spring.dependency-management")

repositories {
    mavenCentral()
    maven("https://github-package-registry-mirror.gc.nav.no/cached/maven-release")
    maven("https://packages.confluent.io/maven/")
}

dependencies {
    constraints {
        implementation("org.xerial.snappy:snappy-java:1.1.10.12") {
            because("CVE-2026-93451, CVE-2026-108106")
        }
        implementation("at.yawk.lz4:lz4-java:1.16.0") {
            because("CVE-2026-106451")
        }
    }

    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")

    // Managed by Spring:
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.kafka:spring-kafka")
    implementation("javax.cache:cache-api")
    implementation("ch.qos.logback:logback-classic")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("tools.jackson.module:jackson-module-kotlin")

    // Not managed by Spring:
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("com.papertrailapp:logback-syslog4j:$logbackSyslog4jVersion")
    implementation("org.ehcache:ehcache:$ehcacheVersion")
    implementation("org.opensearch.client:opensearch-rest-high-level-client:$opensearchVersion")
    implementation("org.threeten:threeten-extra:$threeTenExtraVersion")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springDocVersion")
    implementation("net.logstash.logback:logstash-logback-encoder:$logstashVersion")
    implementation("no.nav.klage:klage-auth:$klageAuthVersion")
    implementation("no.nav.klage:klage-kodeverk:$kodeverkVersion") {
        exclude(group = "jakarta.persistence")
    }
    implementation("io.opentelemetry:opentelemetry-api:$otelVersion")

    // Test
    // Managed by Spring:
    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(group = "org.junit.vintage")
        exclude(group = "org.mockito")
    }
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.kafka:spring-kafka-test")
    testImplementation("no.nav.klage:klage-auth-test:$klageAuthVersion")

    testImplementation("org.testcontainers:testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-elasticsearch")
    testImplementation("com.tngtech.archunit:archunit-junit5:$archunitVersion")
    testImplementation("io.mockk:mockk:$mockkVersion")
    testImplementation("com.ninja-squad:springmockk:$springMockkVersion")
}

idea {
    module {
        isDownloadJavadoc = true
    }
}

ktlint {
    version.set(ktlintVersion)
    ignoreFailures.set(false)
    reporters {
        reporter(ReporterType.PLAIN)
        reporter(ReporterType.CHECKSTYLE)
    }
    filter {
        exclude { it.file.path.contains("${File.separator}build${File.separator}") }
    }
}

detekt {
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    buildUponDefaultConfig.set(true)
    ignoreFailures.set(false)
}

// io.spring.dependency-management applies the Kotlin BOM to every configuration,
// which would force the linters onto the project's Kotlin compiler. Both tools are
// built against a specific compiler version and break when it changes.
configurations.matching { it.name == "detekt" }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(getSupportedKotlinVersion())
        }
    }
}

// ktlint-gradle has no equivalent of getSupportedKotlinVersion(), so keep the
// version that ktlint itself declares instead of the one forced by the BOM.
configurations.matching { it.name.startsWith("ktlint") }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(requested.version!!)
        }
    }
}

// NamedArguments implements RequiresAnalysisApi, so it only reports when detekt
// runs with a compile classpath. The plain `detekt` task has no classpath and
// would silently pass, hence the analysis aware tasks are wired into `check`
// and the plain one is disabled.
tasks.named("detekt") {
    enabled = false
}

tasks.withType<dev.detekt.gradle.Detekt>().configureEach {
    jvmTarget.set(JvmTarget.JVM_25.target)
    reports {
        html.required.set(true)
        checkstyle.required.set(true)
        sarif.required.set(false)
        markdown.required.set(false)
    }
}

tasks.named("check") {
    dependsOn("detektMain", "detektTest")
}

tasks.withType<KotlinCompile> {
    compilerOptions {
        freeCompilerArgs = listOf("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}

tasks.getByName<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    this.archiveFileName.set("app.jar")
}
