plugins {
    id("org.jetbrains.kotlin.jvm")
}

group = "com.altarnik88.calculator"
extra["author"] = "Altarnik88"

kotlin {
    jvmToolchain(17)
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
    val fixture = file("src/test/resources/reference-cases.json")
    inputs.file(fixture)
    systemProperty("reference.cases", fixture.absolutePath)
}
