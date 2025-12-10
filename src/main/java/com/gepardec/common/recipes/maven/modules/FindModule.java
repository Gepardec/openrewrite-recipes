package com.gepardec.common.recipes.maven.modules;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.*;
import org.openrewrite.marker.SearchResult;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Xml;

public class FindModule extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Finde ein Modul";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Search-Recipe, welches als Precondition angewandt werden kann. Findet das POM eines Maven-Moduls mit " +
                "der angegebenen groupId und artifactId.";
    }

    @Option
    private final String groupId;

    @Option
    private final String artifactId;

    public FindModule(String groupId, String artifactId) {
        this.groupId = groupId;
        this.artifactId = artifactId;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
       return new MavenIsoVisitor<>() {
            @Override
            public @NotNull Xml.Document visitDocument(@NotNull Xml.Document document, @NotNull ExecutionContext ctx) {
                document = super.visitDocument(document, ctx);
                return isSearchedPom() ? SearchResult.found(document) : document;
            }
            private boolean isSearchedPom() {
                return getResolutionResult().getPom().getArtifactId().equals(artifactId)
                        && getResolutionResult().getPom().getGroupId().equals(groupId);
            }

       };
    }

}
