package org.etudiantsci.adapters;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Règle de dépendance de l'architecture hexagonale : adapters -> domain, jamais l'inverse.
 */
@AnalyzeClasses(packages = "org.etudiantsci", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule le_domaine_ne_depend_pas_des_adaptateurs = noClasses()
            .that().resideInAPackage("org.etudiantsci.domain..")
            .should().dependOnClassesThat().resideInAPackage("org.etudiantsci.adapters..");

    @ArchTest
    static final ArchRule le_domaine_ne_depend_pas_des_frameworks = noClasses()
            .that().resideInAPackage("org.etudiantsci.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "org.hibernate..", "lombok..");
}
