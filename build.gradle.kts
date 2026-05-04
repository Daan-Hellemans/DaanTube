    plugins {
        java
        id("org.springframework.boot") version "3.4.2"
        id("io.spring.dependency-management") version "1.1.7"
        jacoco
    }
    
    group = "be.kdg.programming5"
    version = "0.0.1-SNAPSHOT"
    description = "Programming5"
    
    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }
    
    repositories {
        mavenCentral()
    }
    
    dependencies {
        implementation("org.springframework.boot:spring-boot-starter-data-jpa")
        implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
        implementation("org.springframework.boot:spring-boot-starter-validation")
        implementation("org.springframework.boot:spring-boot-starter-web")
        implementation("org.mapstruct:mapstruct:1.6.3")
        annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")


        developmentOnly("org.springframework.boot:spring-boot-devtools")
        runtimeOnly("org.postgresql:postgresql")
        runtimeOnly("org.webjars:bootstrap:5.3.8")

        testImplementation("org.springframework.boot:spring-boot-starter-test")
        testImplementation("org.springframework.security:spring-security-test")
        implementation("org.springframework.boot:spring-boot-starter-security")
        runtimeOnly("org.thymeleaf.extras:thymeleaf-extras-springsecurity6")
    }
    
    tasks.withType<Test> {
        useJUnitPlatform()
        finalizedBy(tasks.jacocoTestReport)
    }

    tasks.jacocoTestReport {
        dependsOn(tasks.test)
        reports {
            xml.required.set(true)
            html.required.set(true)
        }
    }
