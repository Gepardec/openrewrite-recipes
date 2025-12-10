package com.gepardec.common.recipes.jsf;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.marker.SearchResult;

public class FindManagedBeanAnnotated extends Recipe {

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Finde managed Beans";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Finde Beans, die die Annotation @ManagedBean oder @Named haben.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.@NotNull ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext executionContext) {
                classDecl =  super.visitClassDeclaration(classDecl, executionContext);
                if (hasManagedBeanAnnotation(classDecl)) {
                    return SearchResult.found(classDecl);
                }
                return classDecl;
            }

            private boolean hasManagedBeanAnnotation(J.ClassDeclaration classDecl) {
                return classDecl.getLeadingAnnotations().stream()
                        .anyMatch(annotation -> annotation.getSimpleName().equals("ManagedBean") || annotation.getSimpleName().equals("Named"));
            }
        };
    }
}