plugins {
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.kotlin.plugin.spring)
	alias(libs.plugins.kotlin.plugin.jpa)
	alias(libs.plugins.spring.boot)
	alias(libs.plugins.spring.dependency.management)
}

group = "com.pipeline"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()
}

dependencies {
	implementation(libs.spring.boot.starter.actuator)
	implementation(libs.spring.boot.starter.webmvc)
	implementation(libs.spring.boot.starter.data.jpa)
	implementation(libs.kotlin.reflect)
	implementation(libs.jackson.module.kotlin)
	runtimeOnly(libs.postgresql)
	runtimeOnly(libs.micrometer.registry.prometheus)
	implementation(libs.spring.boot.starter.flyway)
	implementation(libs.flyway.database.postgresql)
	implementation(libs.spring.boot.starter.kafka)
	implementation(libs.spring.boot.starter.validation)

	testImplementation(libs.spring.boot.starter.actuator.test)
	testImplementation(libs.spring.boot.starter.webmvc.test)
	testImplementation(libs.kotlin.test.junit5)
	testImplementation(platform(libs.testcontainers.bom))
	testImplementation(libs.testcontainers.postgresql)
	testImplementation(libs.testcontainers.kafka)
	testImplementation(libs.awaitility)
	testImplementation(libs.spring.boot.testcontainers)
	testImplementation(libs.spring.boot.starter.data.jpa.test)
	testImplementation(libs.json.schema.validator)
	testRuntimeOnly(libs.junit.platform.launcher)
}

kotlin {
	compilerOptions {
		freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
	}
}

val alertContractsDirectory = layout.projectDirectory.dir("../../contracts/alerts")

tasks.withType<Test> {
	useJUnitPlatform()
	inputs.dir(alertContractsDirectory).withPathSensitivity(PathSensitivity.RELATIVE)
	systemProperty("alertContractsDirectory", alertContractsDirectory.asFile.absolutePath)
	testLogging {
		events("passed", "skipped", "failed")
	}
}
