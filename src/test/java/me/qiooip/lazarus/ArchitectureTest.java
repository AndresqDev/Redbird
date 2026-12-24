package me.qiooip.lazarus;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.fields;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "me.qiooip.lazarus", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule coreDoesNotDependOnModulesPlatformOrPlugin = noClasses()
        .that().resideInAPackage("..core..")
        .should().dependOnClassesThat().resideInAnyPackage("..modules..", "..platform..", "me.qiooip.lazarus.Lazarus");

    @ArchTest
    static final ArchRule coreDoesNotDependOnBukkit = noClasses()
        .that().resideInAPackage("..core..")
        .should().dependOnClassesThat().resideInAPackage("org.bukkit..");

    @ArchTest
    static final ArchRule kitDomainDoesNotDependOnBukkit = noClasses()
        .that().resideInAPackage("..modules.kits.domain..")
        .should().dependOnClassesThat().resideInAPackage("org.bukkit..");

    @ArchTest
    static final ArchRule newPackagesHaveNoMutableStaticFields = fields()
        .that().areStatic()
        .and().areDeclaredInClassesThat().resideInAnyPackage("..core..", "..modules..", "..platform..")
        .should().beFinal();

    @ArchTest
    static final ArchRule newPackagesDoNotUseLombok = noClasses()
        .that().resideInAnyPackage("..core..", "..modules..", "..platform..")
        .should().dependOnClassesThat().resideInAPackage("lombok..");
}
