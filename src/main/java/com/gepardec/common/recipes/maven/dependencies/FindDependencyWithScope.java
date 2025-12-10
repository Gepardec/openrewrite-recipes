package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.*;
import org.openrewrite.marker.SearchResult;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

public class FindDependencyWithScope extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Finde Dependencies eines Scopes";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Search-Recipe, welches als Precondition benutzt werden kann. Findet Dependencies mit dem angegebenen " +
                "deklarierten Scope. Derzeit sind scopes, die im dependencyManagement angegeben werden, " +
                "nicht unterstützt.";
    }

    @Option(example = "provided")
    private final String scope;

    public FindDependencyWithScope(String scope) {
        this.scope = scope;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag =  super.visitTag(tag, executionContext);
                if (!tag.getName().equals("dependency")) {
                    return tag;
                }

                return tag.getChildValue("scope").orElse("compile").equals(scope) ?
                        SearchResult.found(tag) : tag;
            }
        };
    }
}
