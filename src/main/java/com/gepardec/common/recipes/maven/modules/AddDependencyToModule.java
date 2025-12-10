package com.gepardec.common.recipes.maven.modules;

import org.openrewrite.*;
import org.openrewrite.maven.AddDependencyVisitor;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.maven.tree.Scope;
import org.openrewrite.xml.tree.Xml;

import jakarta.annotation.Nullable;

public class AddDependencyToModule extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Füge eine Dependency zu einem Maven-Modul hinzu";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Im POM des angegebenen Maven-Moduls wird die angegebene Dependency hinzugefügt.";
    }

    @Option
    String moduleGroupId;
    @Option
    String moduleArtifactId;
    @Option
    String dependencyGroupId;
    @Option
    String dependencyArtifactId;

    @Option(required = false)
    String dependencyVersion;
    @Option(required = false) @Nullable
    String dependencyScope;

    @Option(required = false) @Nullable
    String dependencyClassifier;

    @Option(required = false) @Nullable
    String dependencyType;

    @Option(required = false) @Nullable
    Boolean dependencyOptional;


    public AddDependencyToModule(String moduleGroupId, String moduleArtifactId, String dependencyGroupId, String dependencyArtifactId, String dependencyVersion, String dependencyScope, String dependencyClassifier, String dependencyType, Boolean dependencyOptional) {
        this.moduleGroupId = moduleGroupId;
        this.moduleArtifactId = moduleArtifactId;
        this.dependencyGroupId = dependencyGroupId;
        this.dependencyArtifactId = dependencyArtifactId;
        this.dependencyVersion = dependencyVersion;
        this.dependencyScope = dependencyScope;
        this.dependencyClassifier = dependencyClassifier;
        this.dependencyType = dependencyType;
        this.dependencyOptional = dependencyOptional;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                new FindModule(moduleGroupId, moduleArtifactId),
                new MavenIsoVisitor<>() {
                    @Override
                    public Xml.Document visitDocument(Xml.Document document, ExecutionContext executionContext) {
                        document = super.visitDocument(document, executionContext);
                        if (dependencyExists()) {
                            return document;
                        }

                        doAfterVisit(new AddDependencyVisitor(dependencyGroupId, dependencyArtifactId, dependencyVersion,
                                null, dependencyScope, null,
                                dependencyType, dependencyClassifier, dependencyOptional, null));
                        return document;
                    }

                    private boolean dependencyExists() {
                        return getResolutionResult()
                                .findDependencies(dependencyGroupId, dependencyArtifactId,
                                        dependencyScope == null ? null : Scope.fromName(dependencyScope))
                                .stream()
                                .anyMatch(dependency -> dependency.getDepth() == 0);
                    }
                });
    }
}
