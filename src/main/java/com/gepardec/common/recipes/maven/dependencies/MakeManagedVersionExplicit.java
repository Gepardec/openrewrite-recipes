package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.*;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.maven.tree.ResolvedDependency;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import jakarta.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class MakeManagedVersionExplicit extends Recipe {

    @Option
    String groupId;

    @Option
    String artifactId;

    @Option(required = false)
    String versionOverride;

    public MakeManagedVersionExplicit(String groupId, String artifactId, @Nullable String versionOverride) {
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.versionOverride = versionOverride;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Setze die Version bei allen Deklarationen einer managed Dependency";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Dieses Rezept setzt die Version einer Dependency auf jene, die im dependencyManagement angegeben wird. " +
                "Das ist u.a. dann nützlich, wenn sich nach einem Upgrade ein Parent-Pom ändert und gewisse Dependencies keine managed " +
                "Versionen mehr haben. Maven wirft hier einen Syntax-Fehler. Mit dem Argument \"versionOverride\" kann " +
                "direkt eine neue Version angegeben werden.";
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

                if (!(tag.getChildValue("groupId").map(groupId::equals).orElse(false)
                        && tag.getChildValue("artifactId").map(artifactId::equals).orElse(false))) {
                    return tag;
                }

                if (tag.getChildValue("version").isPresent()) {
                    return tag;
                }

                List<ResolvedDependency> resolvedDependencies = getResolutionResult().findDependencies(groupId, artifactId, null);
                if (resolvedDependencies.isEmpty()) {
                    return tag;
                }

                String version = versionOverride == null ? resolvedDependencies.get(0).getVersion() : versionOverride;
                Xml.Tag versionTag = Xml.Tag.build("<version>" + version + "</version>")
                        .withPrefix(tag.getChildren().get(tag.getChildren().size() - 1).getPrefix());

                ArrayList<Content> newContents = new ArrayList<>(tag.getContent());
                newContents.add(versionTag);

                return tag.withContent(newContents);
            }
        };
    }
}
