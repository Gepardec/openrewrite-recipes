package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.maven.ChangeDependencyScope;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Xml;

import java.util.Optional;

public class SetJakartaDependenciesProvided extends Recipe {
    @Override
    public String getDisplayName() {
        return "Setze den Scope aller Jakarta Dependencies auf provided";
    }

    @Override
    public String getDescription() {
        return "Da Dependencies zu Teilen der Jakarta EE API i.d.R. von einem Applikationsserver bereitgestellt werden, " +
                "sollten diese Dependencies den \"provided\" Scope deklarieren. Dieses Rezept setzt alle Dependencies, " +
                "in dessen groupId \"jakarta\" vorkommt, auf provided.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new MavenIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);
                if (!isDependencyTag()) {
                    return tag;
                }

                Optional<String> groupId = tag.getChildValue("groupId");
                if (groupId.isEmpty()) {
                    return tag;
                }
                if (!groupId.get().contains("jakarta")) {
                    return tag;
                }
                String artifactId = tag.getChildValue("artifactId").orElseThrow();
                doAfterVisit(new ChangeDependencyScope(groupId.get(), artifactId, "provided")
                        .getVisitor());
                return tag;
            }
        };
    }
}
