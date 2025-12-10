package com.gepardec.common.recipes.javaSE;

import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.Space;
import org.openrewrite.marker.Markers;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class ChangeVisibilityOfField extends Recipe {
    @Option
    String classFqn;

    @Option
    String fieldName;

    @Option
    String modifier;

    public ChangeVisibilityOfField(String classFqn, String fieldName, String modifier) {
        this.classFqn = classFqn;
        this.fieldName = fieldName;
        this.modifier = modifier;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Ändere die Sichtbarkeit eines Feldes";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Ändere die Sichtbarkeit eines Feldes (private, public, protected) - package derweil nicht supported";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.VariableDeclarations visitVariableDeclarations(J.VariableDeclarations multiVariable, ExecutionContext executionContext) {
                multiVariable = super.visitVariableDeclarations(multiVariable, executionContext);

                if (!getCursor().firstEnclosingOrThrow(J.ClassDeclaration.class).getType().toString().equals(classFqn)) {
                    return multiVariable;
                }
                if (getCursor().firstEnclosing(J.MethodDeclaration.class) != null) {
                    return multiVariable;
                }

                if (multiVariable.getVariables().stream()
                        .map(J.VariableDeclarations.NamedVariable::getSimpleName)
                        .filter(fieldName::equals)
                        .findFirst()
                        .isEmpty()) {
                    return multiVariable;
                }

                AtomicBoolean isPackage = new AtomicBoolean(true);
                List<J.Modifier> newModifiers = ListUtils.map(multiVariable.getModifiers(), modifier -> {
                    if (isVisibilityModifier(modifier)) {
                        isPackage.set(false);
                        return createModifier();
                    }
                    return modifier;
                });

                if (isPackage.get()) {
                    return multiVariable.withModifiers(ListUtils.concat(createModifier(), multiVariable.getModifiers()));
                }

                return multiVariable.withModifiers(newModifiers);
            }

            private J.Modifier createModifier() {
                return new J.Modifier(Tree.randomId(), Space.EMPTY, Markers.EMPTY, modifier.toLowerCase(), retrieveModifierType(), List.of());
            }
            private J.Modifier.Type retrieveModifierType() {
                char firstChar = modifier.toLowerCase().charAt(0);
                char upperCaseFirstChar = Character.toUpperCase(firstChar);
                String modifierValue = upperCaseFirstChar + modifier.toLowerCase().substring(1);
                return J.Modifier.Type.valueOf(modifierValue);
            }

            private boolean isVisibilityModifier(J.Modifier modifier) {
                return modifier.getType() == J.Modifier.Type.Private || modifier.getType() == J.Modifier.Type.Protected
                        || modifier.getType() == J.Modifier.Type.Public;
            }
        };
    }
}
