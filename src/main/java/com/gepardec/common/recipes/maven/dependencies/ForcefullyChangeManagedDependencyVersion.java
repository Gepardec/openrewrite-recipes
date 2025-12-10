package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Xml;

public class ForcefullyChangeManagedDependencyVersion extends Recipe {
    String artifactId;
    String groupId;

    String newVersion;

    public ForcefullyChangeManagedDependencyVersion(String artifactId, String groupId, String newVersion) {
        this.artifactId = artifactId;
        this.groupId = groupId;
        this.newVersion = newVersion;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Ändere IMMER die Version einer managed Dependency";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Ändert immer die Version einer Dependency im dependencyManagement. Das Standard-Rezept von OpenRewrite " +
                "validiert die Versionen und basiert auf einem Maven-Metamodell, was in manchen Fällen eine korrekte Änderung " +
                "verhindert. Dieses Rezept setzt einfach nur die Version, daher ist auch ein Dependency-Downgrade möglich.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new MavenIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);

                if (!"dependency".equals(tag.getName())) {
                    return tag;
                }

                if (isManagedDependency()) {
                    return tag;
                }


                if (!isSearchedDependency(tag)) {
                    return tag;
                }

                return tag.withChildValue("version", newVersion);
            }

            private boolean isManagedDependency() {
                return getCursor().getPathAsStream()
                        .filter(Xml.Tag.class::isInstance)
                        .map(Xml.Tag.class::cast)
                        .map(Xml.Tag::getName)
                        .noneMatch("dependencyManagement"::equals);
            }

            private boolean isSearchedDependency(Xml.Tag tag) {
                String actualGroupId = tag.getChildValue("groupId").orElse("");
                String actualArtifactId = tag.getChildValue("artifactId").orElse("");
                return groupId.equals(actualGroupId) && artifactId.equals(actualArtifactId);
            }
        };
    }
}
