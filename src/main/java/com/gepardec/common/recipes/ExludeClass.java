package com.gepardec.common.recipes;

import org.openrewrite.*;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.marker.SearchResult;

public class ExludeClass extends Recipe {
    @Option
    String className;

    public ExludeClass(String className) {
        this.className = className;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Exkludiere eine Klasse";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Search-Recipe, welches alle Klassen ausser jene mit dem angegebenen Namen" +
                " als \"found\" zurückgibt";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext executionContext) {
                classDecl = super.visitClassDeclaration(classDecl, executionContext);
                return classDecl.getSimpleName().equals(className) ? classDecl : SearchResult.found(classDecl);
            }
        };
    }
}
