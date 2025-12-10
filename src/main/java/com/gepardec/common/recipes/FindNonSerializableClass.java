package com.gepardec.common.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.TypeTree;
import org.openrewrite.marker.SearchResult;

import java.util.Objects;

public class FindNonSerializableClass extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Finde Klassen, die nicht serialisierbar sind";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Search-Recipe, das als Precondition verwendet werden kann, welches Klassen findet, die das Interface " +
                "Serializable nicht implementieren.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext executionContext) {
                classDecl = super.visitClassDeclaration(classDecl, executionContext);
                return implementsSerializable(classDecl) ? classDecl : SearchResult.found(classDecl);
            }

            private boolean implementsSerializable(J.ClassDeclaration classDecl) {
                if (classDecl.getImplements() == null) {
                    return false;
                }
                return classDecl.getImplements()
                        .stream()
                        .map(TypeTree::getType)
                        .filter(Objects::nonNull)
                        .map(JavaType::toString)
                        .anyMatch(type -> type.endsWith("Serializable"));
            }
        };
    }
}
