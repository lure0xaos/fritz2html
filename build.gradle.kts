plugins {
    kotlin("jvm") version "2.4.21"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "com.github.lure0xaos"
version = "1.0.1"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaUltimate("2026.3.2")
        bundledPlugins("org.jetbrains.kotlin")
//        plugins("io.data2viz.kotlinx.htmlplugin:1.1.2")
    }
    implementation("org.jsoup:jsoup:1.24.1")
    
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

intellijPlatform {
    pluginConfiguration {
        id = "com.github.lure0xaos.fritz2html"
        name = "HTML to Fritz2 DSL Converter"
        version = "1.0.0"
        ideaVersion {
            sinceBuild = "261"
            untilBuild = "264.*"
        }
    }
    publishing {
        token .set( providers.environmentVariable("JETBRAINS_MARKETPLACE_TOKEN"))
        channels = listOf("default")
    }
    signing {
        certificateChain.set(providers.environmentVariable("CERTIFICATE_CHAIN"))
        privateKey.set(providers.environmentVariable("PRIVATE_KEY"))
        password.set(providers.environmentVariable("PRIVATE_KEY_PASSWORD"))
    }
}

tasks.named<JavaExec>("verifyPlugin") {
    systemProperty("plugin.verifier.home.dir", layout.buildDirectory.dir("pluginVerifierHome").get().asFile.absolutePath)
}

tasks.test {
    useJUnitPlatform()
}
