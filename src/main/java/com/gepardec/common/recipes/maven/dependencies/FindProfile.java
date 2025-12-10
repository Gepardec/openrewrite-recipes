package com.gepardec.common.recipes.maven.dependencies;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.*;
import org.openrewrite.marker.SearchResult;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Xml;

public class FindProfile extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return null;
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return null;
    }

    @Option
    private final String id;

    public FindProfile(String id) {
        this.id = id;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
       return new MavenIsoVisitor<>() {
            @Override
            public @NotNull Xml.Document visitDocument(@NotNull Xml.Document document, @NotNull ExecutionContext ctx) {
                document = super.visitDocument(document, ctx);
                return hasProfile(document) ? SearchResult.found(document) : document;
            }
        };
    }

    private boolean hasProfile(Xml.Document document) {

        Xml.Tag profilesTag = document.getRoot().getChild("profiles").orElse(null);

        if (profilesTag==null) {
            return false;
        }

        java.util.List<Xml.Tag> profiles = profilesTag.getChildren();

        Xml.Tag profile = profiles.stream().filter(p->p.getChild("id").get().getValue().get().equals(id)).findFirst().orElse(null);
        if(profile==null) {
            return false;
        }
        return profile.getChild("id").get().getValue()
                .get()
                .equals(id);

    }
}
