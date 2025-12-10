package com.gepardec.common.recipes.maven.dependencies.impl;

import com.gepardec.common.recipes.maven.dependencies.UsedUndeclaredDependencies;
import org.jetbrains.annotations.NotNull;
import org.openrewrite.ExecutionContext;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.marker.JavaProject;
import org.openrewrite.java.marker.JavaSourceSet;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeUtils;

import java.util.*;
import java.util.stream.Collectors;

public class FindUsedDependenciesVisitor extends JavaIsoVisitor<ExecutionContext> {
    private final Set<DependenciesUsedByProject> acc;

    private final UsedUndeclaredDependencies dependencies = null;


    public FindUsedDependenciesVisitor(Set<DependenciesUsedByProject> acc) {
        this.acc = acc;
    }

    @Override
    public J.@NotNull CompilationUnit visitCompilationUnit(J.@NotNull CompilationUnit cu, @NotNull ExecutionContext executionContext) {
        DependenciesUsedByProject newProject = extractUsedDependencies(cu);

        retrieveMatchingProject(acc, newProject)
                .ifPresentOrElse(
                        project -> mergeProject(project, newProject),
                        () -> acc.add(newProject));

        return super.visitCompilationUnit(cu, executionContext);
    }

    private static void mergeProject(DependenciesUsedByProject project, DependenciesUsedByProject usedDependencies) {
        project.getUsedDependenciesGav().addAll(usedDependencies.getUsedDependenciesGav());
    }

    private static Optional<DependenciesUsedByProject> retrieveMatchingProject(Set<DependenciesUsedByProject> projects, DependenciesUsedByProject project) {
        return projects.stream().filter(project::equals).findFirst();
    }

    private static @NotNull DependenciesUsedByProject extractUsedDependencies(J.CompilationUnit cu) {
        Set<String> usedDependencies = extractUsedDependenciesGav(cu);
        return buildUsedDependenciesByProject(cu, usedDependencies);
    }

    @SuppressWarnings("ConstantConditions")
    private static @NotNull DependenciesUsedByProject buildUsedDependenciesByProject(J.CompilationUnit cu, Set<String> usedDependencies) {
        JavaProject.Publication publication = cu.getMarkers().findFirst(JavaProject.class)
                .orElseThrow()
                .getPublication();

        return new DependenciesUsedByProject(
                publication.getArtifactId(),
                publication.getGroupId(),
                usedDependencies);
    }

    private static @NotNull Set<String> extractUsedDependenciesGav(J.CompilationUnit cu) {
        var gavToTypes = extractGavToTypes(cu);
        Set<JavaType> usedTypes = extractUsedTypes(cu);
        return extractDependenciesOfUsedTypes(usedTypes, gavToTypes);
    }

    private static @NotNull Set<String> extractDependenciesOfUsedTypes(Set<JavaType> usedTypes, Map<String, List<JavaType.FullyQualified>> gavToTypes) {
        return usedTypes.stream()
                .map(FindUsedDependenciesVisitor::normalizeType)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(t -> getGavFromType(t, gavToTypes))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toSet());
    }

    private static @NotNull Set<JavaType> extractUsedTypes(J.CompilationUnit cu) {
        Set<JavaType> usedTypes =  new LinkedHashSet<>(cu.getTypesInUse().getTypesInUse());
        usedTypes.addAll(extractStaticImportedTypes(cu));
        return usedTypes;
    }

    private static @NotNull Map<String, List<JavaType.FullyQualified>> extractGavToTypes(J.CompilationUnit cu) {
        return cu.getMarkers().findFirst(JavaSourceSet.class)
                .map(JavaSourceSet::getGavToTypes)
                .orElseGet(() -> {
                    System.out.println("JavaSourceSet Marker missing for " + cu.getSourcePath());
                    return new HashMap<>();
                });
    }

    private static @NotNull Set<JavaType> extractStaticImportedTypes(J.CompilationUnit cu) {
        return cu.getImports().stream()
                .filter(J.Import::isStatic)
                .map(J.Import::getTypeName)
                .map(JavaType::buildType)
                .collect(Collectors.toSet());
    }

    public static Optional<String> getGavFromType(JavaType type, Map<String, List<JavaType.FullyQualified>> gavToTypes) {
        Set<String> gavSet = gavToTypes.keySet();
        for (String gav : gavSet) {
            List<JavaType.FullyQualified> types = gavToTypes.get(gav);
            if (types.stream().anyMatch(t -> TypeUtils.isOfType(t, type))) {
                return Optional.of(gav);
            }
        }
        return Optional.empty();
    }

    public static Optional<JavaType> normalizeType(JavaType type) {
        if (type instanceof JavaType.Primitive) {
            return Optional.empty();
        }

        if (type instanceof JavaType.Parameterized) {
            JavaType.Parameterized parameterized = (JavaType.Parameterized) type;
            return Optional.of(parameterized.getType());
        }

        return Optional.of(type);
    }
}
