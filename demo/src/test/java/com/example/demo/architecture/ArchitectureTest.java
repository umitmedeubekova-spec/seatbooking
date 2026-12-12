package com.example.demo.architecture;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class ArchitectureTest {

    @Test
    void bookingOnlyAccessesExternalIntegrationsThroughDomainPorts() {
        noClasses().that().resideInAPackage("..booking..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..integration..", "org.springframework.web.client..",
                        "io.github.resilience4j..")
                .check(new ClassFileImporter()
                        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                        .importPackages("com.example.demo"));
    }
}
