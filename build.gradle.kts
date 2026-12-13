import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.getSupportedKotlinVersion
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.5.0"
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
    jacoco
    application
}

repositories {
    mavenCentral()
}

// The system tests read the same input files as the unit tests, and the README's example from examples/.
val systemtest: SourceSet = sourceSets.create("systemtest") {
    resources.setSrcDirs(listOf("src/test/resources"))
}

tasks.named<ProcessResources>(systemtest.processResourcesTaskName) {
    from("examples") { into("examples") }
}

dependencies {
    implementation("org.json:json:20260814")
    implementation("com.github.erosb:json-sKema:0.33.0")

    testImplementation(kotlin("test"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    "systemtestImplementation"(kotlin("test-junit5"))
    "systemtestRuntimeOnly"("org.junit.platform:junit-platform-launcher")

    detektPlugins("io.gitlab.arturbosch.detekt:detekt-formatting:1.23.8")
}

// Compile for Java 17 with whichever JDK (17 or newer) runs Gradle, so the tests also run on that JDK.
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        freeCompilerArgs.add("-Xjdk-release=17")
        allWarningsAsErrors = true
    }
}

application {
    mainClass = "saardives.MainKt"
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("failed")
        exceptionFormat = TestExceptionFormat.FULL
    }
}

jacoco {
    toolVersion = "0.8.16"
}

val systemTest = tasks.register<Test>("systemTest") {
    description = "Runs the simulator's command line on example input and checks the log line by line."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    testClassesDirs = systemtest.output.classesDirs
    classpath = systemtest.runtimeClasspath
    shouldRunAfter(tasks.test)

    // Each test starts the simulator in its own JVM, so it needs the simulator's classpath and main class. That JVM
    // also gets this task's coverage agent, which appends to the same execution data file as the other JVMs.
    val simulatorClasspath = sourceSets.main.get().runtimeClasspath
    val simulatorMainClass = application.mainClass
    val coverage = extensions.getByType<JacocoTaskExtension>()
    inputs.files(simulatorClasspath).withPropertyName("simulatorClasspath").withNormalizer(ClasspathNormalizer::class)
    jvmArgumentProviders.add(
        CommandLineArgumentProvider {
            listOf(
                "-Dsimulator.classpath=${simulatorClasspath.asPath}",
                "-Dsimulator.mainClass=${simulatorMainClass.get()}",
                "-Dsimulator.jvmArg=${coverage.asJvmArg}",
            )
        }
    )
    systemProperty("junit.jupiter.execution.parallel.enabled", "true")
    systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
}

// detekt runs without type resolution: detekt 1.23 cannot read the metadata of Kotlin 2.5 libraries, so its
// type-aware rules would report false positives. The `detekt` task checks all source sets and `check` runs it.
detekt {
    source.setFrom("src/main/kotlin", "src/test/kotlin", "src/systemtest/kotlin")
    config.setFrom("config/detekt/detekt.yml")
    buildUponDefaultConfig = true
}

// detekt 1.23 is built on Kotlin 2.0; keep its own compiler on that version.
configurations.matching { it.name == "detekt" }.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains.kotlin") {
            useVersion(getSupportedKotlinVersion())
        }
    }
}

// detekt's compiler only knows JVM targets up to 22, and by default it uses the JDK that runs Gradle. It also
// cannot start on JDK 25 or newer; lint results do not depend on the JDK, so CI lints on JDK 17 and 21.
tasks.withType<Detekt>().configureEach {
    jvmTarget = "17"
    onlyIf("detekt 1.23 runs on JDK 24 or older") { JavaVersion.current() < JavaVersion.VERSION_25 }
}

val detectSuppressions = tasks.register("detectSuppressions") {
    description = "Fails if a source file suppresses a lint rule instead of fixing the code."
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    val sources = fileTree("src") { include("**/*.kt") }
    inputs.files(sources).withPropertyName("sources")
    doLast {
        val suppression = Regex("@.*suppress(.*)")
        val offenders = sources.filter { file -> file.readLines().any { suppression.containsMatchIn(it.lowercase()) } }
        if (!offenders.isEmpty) {
            throw GradleException("Lint suppressions found in: ${offenders.files.joinToString()}")
        }
    }
}

tasks.check {
    dependsOn(systemTest, detectSuppressions)
}

// One coverage report for the unit and the system tests; `build` writes it to build/reports/jacoco/test.
tasks.jacocoTestReport {
    dependsOn(tasks.test, systemTest)
    executionData(fileTree(layout.buildDirectory).include("jacoco/test.exec", "jacoco/systemTest.exec"))
    reports {
        csv.required = true
    }
}

tasks.build {
    dependsOn(tasks.jacocoTestReport)
}

// One runnable jar with the libraries inside, for `java -jar`, and their licences in META-INF. Kotlin, org.json and
// SnakeYAML are multi-release jars, so this jar is one too. The libraries' module descriptors stay out: they would
// describe a library, not this jar.
tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes(
            "Main-Class" to application.mainClass,
            "Implementation-Title" to "SaarDives",
            "Implementation-Version" to project.version,
            "Multi-Release" to "true",
        )
    }

    val runtimeLibraries = configurations.runtimeClasspath
    dependsOn(runtimeLibraries)
    from({ runtimeLibraries.get().filter { it.name.endsWith("jar") }.map { zipTree(it) } })
    from("THIRD-PARTY-NOTICES.txt") { into("META-INF") }
    exclude("module-info.class", "META-INF/versions/*/module-info.class")
}
