import io.github.rwx.build.AssetListGenerationSupport
import java.util.*
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose)
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25)
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

val lwjglVersion = libs.versions.lwjglVersion.get()
val webrtcJavaVersion = libs.versions.webrtcJavaVersion.get()

val hostOsName = System.getProperty("os.name").lowercase(Locale.ROOT)
val hostOsArch = System.getProperty("os.arch").lowercase(Locale.ROOT)
val isHostArm64 = hostOsArch.contains("aarch64") || hostOsArch.contains("arm64")
val isHostWindows = hostOsName.contains("win")
val isHostMac = hostOsName.contains("mac") || hostOsName.contains("darwin")
val lwjglClassifier = when {
    isHostWindows -> "natives-windows"
    isHostMac && isHostArm64 -> "natives-macos-arm64"
    isHostMac -> "natives-macos"
    isHostArm64 -> "natives-linux-arm64"
    else -> "natives-linux"
}
val webrtcClassifier = when {
    isHostWindows -> "windows-x86_64"
    isHostMac && isHostArm64 -> "macos-aarch64"
    isHostMac -> "macos-x86_64"
    isHostArm64 -> "linux-aarch64"
    else -> "linux-x86_64"
}

val assetListGeneration = AssetListGenerationSupport.register(project)

dependencies {
    implementation(project(":mod-api"))
    implementation(project(":core"))
    implementation(project(":slick2d-lwjgl3"))
    implementation(project(":ui"))
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.httpclient)
    implementation("org.jetbrains.compose.ui:ui-desktop:${libs.versions.composeVersion.get()}")
    implementation(libs.webrtc.java)
    runtimeOnly("dev.onvoid.webrtc:webrtc-java:$webrtcJavaVersion:$webrtcClassifier")
    implementation(libs.lwjgl3.awt) {
        exclude(group = "org.lwjgl")
    }
    val lwjglModules = listOf("lwjgl", "lwjgl-glfw", "lwjgl-opengl", "lwjgl-openal", "lwjgl-jawt")
    lwjglModules.forEach { module ->
        implementation("org.lwjgl:$module:$lwjglVersion")
    }
    val lwjglNativeModules = lwjglModules - "lwjgl-jawt"
    lwjglNativeModules.forEach { module ->
        runtimeOnly("org.lwjgl:$module:$lwjglVersion:$lwjglClassifier")
    }
    implementation(libs.slf4j.api)
    implementation(libs.steamworks4j)
    implementation(libs.logback.classic)
    testImplementation(kotlin("test"))
    testRuntimeOnly(libs.junit.platform.launcher)
}

val appName: String = project.property("appName") as String
val desktopMainClass = "io.github.rwx.DesktopMain"
val packageVersion = project.version.toString().substringBefore('-').substringBefore('+')

// assets/ 随运行时发布：打进 uber jar（DesktopPlatformStorage.extractBundledAssets
// 可从 jar 解包），同时经 compose.desktop.application.fromFiles 进 app-image。
tasks.named<Copy>("processResources") {
    dependsOn(assetListGeneration.task)
    from(rootProject.layout.projectDirectory.dir("assets")) {
        into("assets")
        exclude(AssetListGenerationSupport.runtimeAssetExcludes)
    }
}

afterEvaluate {
    // IDE/Gradle 直接跑时 $ROOTDIR 占位符不会被替换，显式覆写避免落到字面 $ROOTDIR
    tasks.findByName("run")?.let { task ->
        (task as JavaExec).apply {
            workingDir = project.file("..")
            jvmArgs = jvmArgs.filterNot { it.contains("launch.dir") }
            systemProperty("launch.dir", project.file("..").absolutePath)
        }
    }
}

val generatedMacIcon = layout.buildDirectory.file("generated-icons/logo.icns")
val generateMacOsIcns = tasks.register<Exec>("generateMacOsIcns") {
    group = "build setup"
    description = "Generates the macOS ICNS app icon with iconutil."
    val iconSet = layout.projectDirectory.dir("src/main/resources/icons/logo.iconset")
    inputs.dir(iconSet)
    outputs.file(generatedMacIcon)
    doFirst {
        generatedMacIcon.get().asFile.parentFile.mkdirs()
    }
    commandLine(
        "iconutil",
        "--convert", "icns",
        "--output", generatedMacIcon.get().asFile.absolutePath,
        iconSet.asFile.absolutePath,
    )
}

compose {
    desktop {
        application {
            mainClass = desktopMainClass
            jvmArgs.addAll(
                listOf(
                    "-Dfile.encoding=UTF-8",
                    "-Dorg.lwjgl.opengl.contextAPI=native",
                    "-Dorg.lwjgl.system.stackSize=512",
                    "--enable-native-access=ALL-UNNAMED",
                    "--sun-misc-unsafe-memory-access=allow",
                    "-Dlaunch.dir=\$ROOTDIR",
                ),
            )
            fromFiles(rootProject.layout.projectDirectory.dir("assets").asFile)
            nativeDistributions {
                packageName = appName
                vendor = "RWX"
                description = "Cross-platform real-time strategy game"
                modules(
                    "java.compiler",
                    "java.instrument",
                    "java.management",
                    "java.naming",
                    "java.net.http",
                    "java.security.jgss",
                    "java.sql",
                    "jdk.charsets",
                    "jdk.localedata",
                    "jdk.unsupported",
                    "jdk.zipfs",
                )
                if (isHostWindows) {
                    targetFormats(TargetFormat.AppImage, TargetFormat.Exe)
                } else if (isHostMac) {
                    targetFormats(TargetFormat.AppImage, TargetFormat.Dmg)
                } else {
                    targetFormats(TargetFormat.AppImage, TargetFormat.Deb)
                }
                windows {
                    iconFile.set(layout.projectDirectory.file("src/main/resources/icons/logo.ico"))
                    console = false
                    shortcut = true
                    menu = true
                }
                linux {
                    iconFile.set(layout.projectDirectory.file("src/main/resources/icons/logo.png"))
                }
                macOS {
                    iconFile.set(generatedMacIcon)
                    bundleID = "io.github.rwx"
                }
            }
        }
    }
}

afterEvaluate {
    tasks.matching {
        it.name in listOf("packageDmg", "packageDeb", "packageExe")
    }.configureEach {
        dependsOn("packageAppImage")
    }
    tasks.matching {
        it.name in listOf(
            "createDistributable",
            "createReleaseDistributable",
            "packageDistributionForCurrentOS",
            "packageReleaseDistributionForCurrentOS",
        )
    }.configureEach {
        if (isHostMac) {
            dependsOn(generateMacOsIcns)
        }
    }
    // UberJar 合并多方已签名 jar，必须剥离签名否则 java -jar 报 Invalid signature file digest。
    tasks.matching { it.name in listOf("packageUberJarForCurrentOS", "packageReleaseUberJarForCurrentOS") }
        .configureEach {
            (this as org.gradle.jvm.tasks.Jar).apply {
                exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
            }
        }
}

// ---- 无头验证：启动测试、存档往返、原版存档读取 ----------------------------
// CI 拿不到原版 classes，所以这里只跑重写版：
//   1) HeadlessBoot 启动引擎并运行内置逻辑测试
//   2) SaveRoundTrip roundtrip：进一局、存档、新进程读档、比较状态哈希
//   3) SaveRoundTrip golden：读取原版生成的存档，比较状态哈希
// 整局金标轨迹用的重写版运行时 classpath。scripts/run-match-differential.sh --golden
// 只跑重写版，CI 不需要原版 classes，也不必构建 fat jar。
val writeMatchRuntimeClasspath by tasks.registering {
    group = "verification"
    description = "写出重写版运行时 classpath，供 scripts/run-match-differential.sh --golden 使用"
    val output = layout.buildDirectory.file("match-runtime-classpath.txt")
    outputs.file(output)
    dependsOn(tasks.named("classes"))
    doLast {
        val file = output.get().asFile
        file.parentFile.mkdirs()
        file.writeText(sourceSets["main"].runtimeClasspath.asPath)
    }
}

val headlessTestsDir = layout.buildDirectory.dir("headless-tests")
// debug/test 已移到 :core 的 test 源集，HeadlessBoot 依赖这些测试类。
val coreTestClasses = rootProject.project(":core").layout.buildDirectory.dir("classes/java/test")

val compileHeadlessTests by tasks.registering(JavaCompile::class) {
    dependsOn(":core:testClasses")
    source = rootProject.fileTree("tests") {
        include("HeadlessBoot.java", "SaveRoundTrip.java")
    }
    classpath = sourceSets["main"].runtimeClasspath + files(coreTestClasses)
    destinationDirectory.set(headlessTestsDir)
    options.encoding = "UTF-8"
}

fun JavaExec.configureHeadless(main: String, vararg runArgs: String) {
    dependsOn(compileHeadlessTests)
    classpath = files(headlessTestsDir) + sourceSets["main"].runtimeClasspath + files(coreTestClasses)
    mainClass.set(main)
    workingDir = rootProject.projectDir
    jvmArgs("-Djava.awt.headless=true", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    args = runArgs.toList()
}

val headlessBoot by tasks.registering(JavaExec::class) {
    configureHeadless("HeadlessBoot")
}

val saveRoundTrip by tasks.registering(JavaExec::class) {
    // 无头引擎一个进程一个会话，这些任务共享 saves/ 目录，必须串行执行。
    mustRunAfter(headlessBoot)
    configureHeadless(
        "SaveRoundTrip", "roundtrip",
        "maps/normal/l010;[demo]mission_1__-__Dividing_River.tmx", "60"
    )
}

val saveGolden by tasks.registering(JavaExec::class) {
    mustRunAfter(saveRoundTrip)
    configureHeadless(
        "SaveRoundTrip", "golden",
        "tests/saves/original-mission1-60.rwsave", "ce53b219108f3acc"
    )
}

val headlessVerification by tasks.registering {
    group = "verification"
    description = "无头启动、存档往返与原版存档读取"
    dependsOn(headlessBoot, saveRoundTrip, saveGolden)
}
