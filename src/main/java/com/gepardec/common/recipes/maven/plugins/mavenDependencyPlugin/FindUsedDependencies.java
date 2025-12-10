package com.gepardec.common.recipes.maven.plugins.mavenDependencyPlugin;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.marker.SearchResult;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;


public class FindUsedDependencies extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Findet alle XML-Tags mit dem Namen usedDependency";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Search-Recipe, welches als Precondition verwendet werden kann. " +
                "Findet alle XML-Tags mit dem Namen usedDependency.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);
                return tag.getName().equals("usedDependency") ? SearchResult.found(tag) : tag;
            }

        };
    }
}
