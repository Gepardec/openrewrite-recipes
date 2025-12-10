package com.gepardec.common.recipes.maven.dependencies.impl;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.ExecutionContext;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.maven.tree.*;
import org.openrewrite.xml.XPathMatcher;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import java.util.*;

public class AddDependenciesByTypesVisitor extends MavenIsoVisitor<ExecutionContext> {
    private static final XPathMatcher DEPENDENCIES_MATCHER = new XPathMatcher("/project/dependencies");
    private static final String DEPENDENCY_TEMPLATE = "<dependency>\n" +
            "            <groupId>%s</groupId>\n" +
            "            <artifactId>%s</artifactId>\n" +
            "            <version>%s</version>\n" +
            "%s" +
            "        </dependency>";

    private static final String SCOPE_TEMPLATE = "            <scope>%s</scope>\n";

    private final Set<DependenciesUsedByProject> acc;

    public AddDependenciesByTypesVisitor(Set<DependenciesUsedByProject> acc) {
        this.acc = acc;
    }

    @Override
    public Xml.@NotNull Document visitDocument(Xml.@NotNull Document document, @NotNull ExecutionContext executionContext) {
        if (getDependenciesUsedByProject().isEmpty()) {
            return document;
        }

        if (document.getRoot().getChild("dependencies").isEmpty()) {
            Xml.Tag root = document.getRoot();
            Xml.Tag dependencies = Xml.Tag.build("<dependencies>\n\t</dependencies>").withPrefix("\n\t");
            List<Xml.Tag> children = ListUtils.concat(root.getChildren(), dependencies);
            document = document.withRoot(root.withContent(children));
        }
        return super.visitDocument(document, executionContext);
    }

    @Override
    public Xml.@NotNull Tag visitTag(Xml.@NotNull Tag tag, @NotNull ExecutionContext executionContext) {
        Xml.Tag dependencies = super.visitTag(tag, executionContext);

        if (!DEPENDENCIES_MATCHER.matches(getCursor())) {
            return dependencies;
        }

        return getDependenciesUsedByProject()
                .map(usedDependencies -> addMissingDependencies(dependencies, usedDependencies))
                .orElse(dependencies);
    }

    private Xml.Tag addMissingDependencies(Xml.Tag dependencies, DependenciesUsedByProject dependenciesUsedByProject) {
        for (String usedDependency : dependenciesUsedByProject.getUsedDependenciesGav()) {
            dependencies = ensureDependencyExists(dependencies, usedDependency);
        }
        return dependencies;
    }

    private Xml.@NotNull Tag ensureDependencyExists(Xml.Tag dependencies, String usedDependency) {
        GroupArtifactVersion gav = buildGavObject(usedDependency);
        if (hasDependency(dependencies, gav)) {
            String scope = getScope(gav);
            return addDependency(dependencies, createDependencyTag(gav, scope));
        }
        return dependencies;
    }

    private String getScope(GroupArtifactVersion gav) {
        Map<Scope, List<ResolvedDependency>> dependencies = this.getResolutionResult().getDependencies();

        ResolvedDependency currentDependency = null;
        Scope currentScope = null;
        for (Scope scope : dependencies.keySet()) {
            Optional<ResolvedDependency> resolvedDependency = dependencies.get(scope).stream()
                    .filter(dependency -> isDependencyGav(dependency, gav))
                    .findFirst();

            if (resolvedDependency.isPresent()) {
                if (currentDependency == null) {
                    currentDependency = resolvedDependency.get();
                    currentScope = scope;
                } else {
                    if (resolvedDependency.get().getDepth() < currentDependency.getDepth()) {
                        currentDependency = resolvedDependency.get();
                        currentScope = scope;
                    } else {
                        currentScope = Scope.maxPrecedence(currentScope, scope);
                    }
                }
            }
        }
        return currentScope == null ? "compile" : currentScope.name().toLowerCase();
    }

    private Xml.@NotNull Tag addDependency(Xml.Tag dependencies, Xml.Tag dependencyTag) {
        List<Content> contents = dependencies.getContent() == null ? new ArrayList<>() : new ArrayList<>(dependencies.getContent());
        contents.add(dependencyTag);
        return dependencies.withContent(contents);
    }

    private static GroupArtifactVersion buildGavObject(String gav) {
        String[] gavParts = gav.split(":");
        return new GroupArtifactVersion(gavParts[0], gavParts[1], gavParts[2]);
    }

    private static boolean hasDependency(Xml.Tag dependencies, GroupArtifactVersion gav) {
        return dependencies.getChildren().stream()
                .filter(dependency -> isDependencyGroupArtifact(dependency, gav.asGroupArtifact()))
                .findFirst().isEmpty();
    }

    private static boolean isDependencyGroupArtifact(Xml.Tag dependency, GroupArtifact ga) {
        return dependency.getChildValue("groupId").map(ga.getGroupId()::equals).orElse(false) &&
                dependency.getChildValue("artifactId").map(ga.getArtifactId()::equals).orElse(false);
    }
    private static boolean isDependencyGav(ResolvedDependency dependency, GroupArtifactVersion gav) {
        return Objects.equals(dependency.getGroupId(), gav.getGroupId())
                &&  Objects.equals(dependency.getArtifactId(), gav.getArtifactId())
                &&  Objects.equals(dependency.getVersion(), gav.getVersion());
    }

    private static Xml.@NotNull Tag createDependencyTag(GroupArtifactVersion gav, String scope) {
        String scopeTag = scope.equals("compile") ? "" : String.format(SCOPE_TEMPLATE, scope);
        return Xml.Tag
                .build(createDependencyTagSource(gav, scopeTag))
                .withPrefix("\n\t\t");
    }

    private static @NotNull String createDependencyTagSource(GroupArtifactVersion gav, String scopeTag) {
        return String.format(DEPENDENCY_TEMPLATE, gav.getGroupId(), gav.getArtifactId(), gav.getVersion(), scopeTag);
    }


    private @NotNull Optional<DependenciesUsedByProject> getDependenciesUsedByProject() {
        ResolvedPom pom = getResolutionResult().getPom();
        return acc.stream()
                .filter(d -> d.getGroupId().equals(pom.getGroupId()))
                .filter(d -> d.getArtifactId().equals(pom.getArtifactId()))
                .findFirst();
    }

}
