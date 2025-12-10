package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Xml;

import java.util.List;

public class RemoveDependencyVersion extends Recipe {

    @Option
    String groupId;
    @Option
    String artifactId;

    public RemoveDependencyVersion(String groupId, String artifactId) {
        this.groupId = groupId;
        this.artifactId = artifactId;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new MavenIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);

                if (!isDependencyTag(groupId, artifactId)) {
                    return tag;
                }

                List<Xml.Tag> gavWithoutVersion =
                        ListUtils.map(tag.getChildren(), child -> child.getName().equals("version") ? null : child);

                return tag.withContent(gavWithoutVersion);
            }
        };
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Lösche eine Dependency-Version";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Lösche eine Dependency-Version";
    }
}
