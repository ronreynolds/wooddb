plugins {
    id("java")
}

group = "com.ronreynolds"
version = "1.0-SNAPSHOT"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

repositories {
    mavenLocal()    // MUST come before mavenCentral (IntelliJ bug)
    mavenCentral()
}

fun DependencyHandlerScope.lombok() {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)
}

dependencies {
    implementation(libs.apache.commons.lang3)
    implementation(libs.apache.dbcp2)
    implementation(libs.guava)
    implementation(libs.j2html)
    implementation(libs.jackson.core)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.yaml) // YAMLFactory
    implementation(platform(libs.jdbi.bom))
    implementation(libs.jdbi.core)
    implementation(libs.jdbi.mysql)
    implementation(libs.jdbi.sqlobject)
    implementation(libs.jsoup)
    implementation(libs.mariadb.client)
    implementation(libs.slf4j.api)
    implementation(libs.util.core)

    runtimeOnly(libs.logback.classic)

    // Lombok dependencies
    lombok()

    // test dependencies
    testImplementation(libs.assertj.core)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

interface InjectedExecOps {
    @get:javax.inject.Inject val execOps: ExecOperations
}

tasks.register<Copy>("deployWeb") {
    description = "copies files from web directory to local html/woods directory"
    from("web")
    into("/var/www/html/woods")
    doNotTrackState("Destination is a system directory with unrelated files")

    val injected = objects.newInstance<InjectedExecOps>()
    doLast {
        injected.execOps.exec {
            commandLine("ln", "-sf", "wood-import-list.php", "/var/www/html/woods/index.php")
        }
    }
}