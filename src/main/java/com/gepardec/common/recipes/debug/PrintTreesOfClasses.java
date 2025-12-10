package com.gepardec.common.recipes.debug;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.TreeVisitingPrinter;
import org.openrewrite.java.tree.J;

public class PrintTreesOfClasses extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "PrintTreesOfClasses";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Prints a Tree of Classes to the console.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext executionContext) {
                System.out.println(TreeVisitingPrinter.printTree(getCursor()));
                return super.visitClassDeclaration(classDecl, executionContext);
            }
        };
    }
}
