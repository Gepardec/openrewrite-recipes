package com.gepardec.eap8.common.recipes.jsf;

import com.gepardec.common.recipes.FindNonSerializableClass;
import com.gepardec.common.recipes.jsf.FindManagedBeanAnnotated;
import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.TypeTree;

public class MakeManagedBeansSerializable extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Mache @ManagedBeans oder @Named Beans serialisierbar";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Alle Beans, die diese Annotation besitzen, implementieren nach diesem Rezept das Interface Serializable.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                Preconditions.and(
                        new FindManagedBeanAnnotated().getVisitor(),
                        new FindNonSerializableClass().getVisitor()
                ),
                new JavaIsoVisitor<>() {
                    @Override
                    public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext executionContext) {
                        classDecl = classDecl.withImplements(
                                ListUtils.concat(classDecl.getImplements(), (TypeTree) TypeTree.build("Serializable").withPrefix(Space.SINGLE_SPACE)));
                        classDecl = classDecl.getPadding().withImplements(classDecl.getPadding().getImplements().withBefore(Space.SINGLE_SPACE));
                        maybeAddImport("java.io.Serializable", false);
                        return super.visitClassDeclaration(classDecl, executionContext);
                    }
                }
        );
    }
}
