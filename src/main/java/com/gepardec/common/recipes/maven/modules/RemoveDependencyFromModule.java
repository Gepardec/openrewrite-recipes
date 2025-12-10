package com.gepardec.common.recipes.maven.modules;

import org.openrewrite.*;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

public class RemoveDependencyFromModule extends Recipe {
    @Option
    String moduleGroupId;
    @Option
    String moduleArtifactId;
    @Option
    String dependencyGroupId;
    @Option
    String dependencyArtifactId;

    public RemoveDependencyFromModule(String moduleGroupId, String moduleArtifactId, String dependencyGroupId, String dependencyArtifactId) {
        this.moduleGroupId = moduleGroupId;
        this.moduleArtifactId = moduleArtifactId;
        this.dependencyGroupId = dependencyGroupId;
        this.dependencyArtifactId = dependencyArtifactId;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Lösche eine Dependency eine Moduls";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Löscht die angegebene Dependency im angegebenen Maven-Modul.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                new FindModule(moduleGroupId, moduleArtifactId),
                new XmlIsoVisitor<>() {
                    @Override
                    public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                        tag = super.visitTag(tag, executionContext);
                        if (!tag.getName().equals("dependency")) {
                            return tag;
                        }

                        if (!isDependency(tag)) {
                            return tag;
                        }

                        return null;
                    }

                    private boolean isDependency(Xml.Tag tag) {
                        return tag.getChildValue("artifactId").map(dependencyArtifactId::equals).orElse(false)
                                && tag.getChildValue("groupId").map(dependencyGroupId::equals).orElse(false);
                    }
                }
        );
    }
}
