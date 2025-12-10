package com.gepardec.eap8.common.recipes.cdi;

import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

import java.util.List;
import java.util.UUID;

public class MakeNonSerializableBeanInjectionsTransient extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Setze Bean-Injections, die nicht serialisierbar sind, auf transient";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Beans, die via @Inject in \"passivating\" Scopes (z.B. @SessionScope) injected werden, " +
                "lösen einen Fehler im CDI-Container aus, wenn sie, oder ihre Abhängigkeiten nicht serialisierbar " +
                "sind. Dieses Rezept markiert alle Bean Injections (unabhängig vom Scope), die Serializable nicht " +
                "implementieren, auf transient.\n" +

                "Ggf. sollte das Rezept mit einer Precondition kombiniert werden, wenn diese Änderung nicht auf alle" +
                "Klassen angewandt werden soll.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.VariableDeclarations visitVariableDeclarations(J.VariableDeclarations multiVariable, ExecutionContext executionContext) {
                multiVariable = super.visitVariableDeclarations(multiVariable, executionContext);
                if (getCursor().firstEnclosing(J.MethodDeclaration.class) != null) {
                    return multiVariable;
                }

                if (multiVariable.getLeadingAnnotations().stream()
                        .map(J.Annotation::getSimpleName)
                        .noneMatch("Inject"::equals)) {
                    return multiVariable;
                }

                if (TypeUtils.isAssignableTo("java.io.Serializable", multiVariable.getType())) {
                    return multiVariable;
                }

                if (multiVariable.getModifiers()
                        .stream()
                        .map(J.Modifier::toString)
                        .anyMatch("transient"::equals)) {
                    return multiVariable;
                }

                return multiVariable.withModifiers(
                        ListUtils.concat(
                                multiVariable.getModifiers(),
                                new J.Modifier(
                                        UUID.randomUUID(),
                                        Space.SINGLE_SPACE,
                                        Markers.EMPTY,
                                        "transient",
                                        J.Modifier.Type.Transient,
                                        List.of())
                        )
                );
            }
        };
    }
}
