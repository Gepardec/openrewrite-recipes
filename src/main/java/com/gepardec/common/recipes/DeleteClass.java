package com.gepardec.common.recipes;

import org.openrewrite.*;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.TypeMatcher;
import org.openrewrite.java.tree.J;

public class DeleteClass extends Recipe {
    @Override
    public String getDisplayName() {
        return "Delete Class";
    }

    @Override
    public String getDescription() {
        return "Löscht Java-Klassen, die dem typePattern übereinstimmen.";
    }

    @Option(displayName = "Type pattern", example = "java.util..*, java.util.List")
    String typePattern;


    public DeleteClass(String typePattern) {
        this.typePattern = typePattern;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        TypeMatcher typeMatcher = new TypeMatcher(typePattern, false);

        return new JavaIsoVisitor<>() {
            @Override
            public J.CompilationUnit visitCompilationUnit(J.CompilationUnit cu, ExecutionContext executionContext) {
                return isCompilationUnitToBeDeleted(cu) ?
                        null : super.visitCompilationUnit(cu, executionContext);
            }

            private boolean isCompilationUnitToBeDeleted(J.CompilationUnit cu) {
                return cu.getClasses().stream().allMatch(classDecl -> typeMatcher.matches(classDecl.getType()));
            }
        };
    }


}
