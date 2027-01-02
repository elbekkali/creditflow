package fr.creditflow.contrat;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String DOMAINE = "fr.creditflow.contrat.domain..";
    private static final String APPLICATION = "fr.creditflow.contrat.application..";

    private final JavaClasses classes = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("fr.creditflow.contrat");

    @Test
    void leDomaineNeDependQueDeJava() {
        classes().that().resideInAPackage(DOMAINE)
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(DOMAINE, "java..")
                .check(classes);
    }

    @Test
    void lApplicationNeDependQueDuDomaine() {
        classes().that().resideInAPackage(APPLICATION)
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(APPLICATION, DOMAINE, "java..")
                .check(classes);
    }
}
