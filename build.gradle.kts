import org.gradle.external.javadoc.StandardJavadocDocletOptions

// ============== MAIN CONFIG ==============
group = "progmeth_2026_1"
version = "1"
// =========================================

application {
    mainClass.set("application.Main")
}

plugins {
    java
    application
    checkstyle
    id("org.openjfx.javafxplugin") version "0.1.0"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // TestFX dependencies
    testImplementation("org.testfx:testfx-core:4.0.17")
    testImplementation("org.testfx:testfx-junit5:4.0.17")
    testImplementation("org.hamcrest:hamcrest:2.2")

    // JUnit dependencies
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

javafx {
    version = "25.0.4"
    modules = listOf(
        "javafx.controls",
        "javafx.fxml",
        "javafx.graphics",
        "javafx.media",
        "javafx.web",
        "javafx.swing",
    )
}

checkstyle {
    toolVersion = "10.21.4"
    configFile = file("config/checkstyle/checkstyle.xml")
    isIgnoreFailures = false
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.register<JavaExec>("runCli") {
    group = "application"
    description = "Runs the terminal Sudoku Hint & Logic CLI."
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("application.SudokuCli")
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()

    // TestFX configuration for JavaFX 25
    systemProperty("testfx.robot", "glass")
    systemProperty("testfx.setup.timeout", "60000")
    systemProperty("testfx.launch.timeout", "60000")

    // Force test execution on every run for deterministic verification
    outputs.upToDateWhen { false }
}

tasks.jar {
    // Set duplicate handling strategy
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // Include compiled classes (default behavior)
    from(sourceSets.main.get().output)

    // Include source code (CU ProgMeth rubric/course convention)
    from(sourceSets.main.get().allSource)

    // Make it executable by setting the main class
    manifest {
        attributes("Main-Class" to application.mainClass.get())
    }

    archiveFileName = "${project.name}-${project.version}-with-sources.jar"
}

val detectedPlatformTag: String = run {
    val override = project.findProperty("platformTag") as String?
    if (!override.isNullOrBlank()) {
        override
    } else {
        val os = System.getProperty("os.name").lowercase()
        val arch = System.getProperty("os.arch").lowercase()
        when {
            os.contains("win") -> "windows"
            os.contains("mac") || os.contains("darwin") ->
                if (arch.contains("aarch64") || arch.contains("arm64")) "macos-arm64" else "macos-x64"
            else -> if (arch.contains("aarch64") || arch.contains("arm64")) "linux-arm64" else "linux"
        }
    }
}

// Builds a self-contained runnable fat JAR bundling JavaFX runtime + native libs for the host OS.
tasks.register<Jar>("fatJar") {
    group = "build"
    description = "Builds a runnable fat JAR with bundled JavaFX runtime for $detectedPlatformTag."
    dependsOn(tasks.classes)
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    archiveFileName.set("${project.name}-${project.version}-$detectedPlatformTag.jar")

    from(sourceSets.main.get().output)
    from(
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith(".jar") }
            .map { zipTree(it) },
    ) {
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "module-info.class")
    }

    manifest {
        attributes(
            "Main-Class" to "application.Launcher",
            "Implementation-Title" to "CP Sudoku Studio",
            "Implementation-Version" to project.version.toString(),
        )
    }
}

tasks.javadoc {
    val javadocOptions = options as StandardJavadocDocletOptions
    javadocOptions.encoding = "UTF-8"
    javadocOptions.charSet = "UTF-8"
    javadocOptions.docTitle = "Sudoku Studio API Documentation"
    javadocOptions.windowTitle = "Sudoku Studio API"
    javadocOptions.addBooleanOption("html5", true)
    javadocOptions.addStringOption("Xdoclint:all", "-quiet")
}

// Opens the normal and CP Figma layouts.
tasks.register<JavaExec>("runUiPreview") {
    group = "application"
    description = "Opens the normal and CP Sudoku UI preview"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("application.UiPreview")
    doFirst {
        jvmArgs(
            "--module-path", configurations.runtimeClasspath.get().asPath,
            "--add-modules", javafx.modules.joinToString(","),
        )
    }
}

// Opens the interactive Demo & Cheat Showcase runner for instant testing of all features and animations.
tasks.register<JavaExec>("runDemo") {
    group = "application"
    description = "Opens CP Sudoku with a Demo/Cheat toolbar to trigger every screen, theme, and animation"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("application.DemoShowcase")
    doFirst {
        jvmArgs(
            "--module-path", configurations.runtimeClasspath.get().asPath,
            "--add-modules", javafx.modules.joinToString(","),
        )
        val captureDir = project.findProperty("captureDir") as String?
        if (!captureDir.isNullOrBlank()) {
            args("--capture-dir=$captureDir")
        }
    }
}
