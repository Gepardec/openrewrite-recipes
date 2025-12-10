package com.gepardec.eap8.common.recipes.jsf;

import org.openrewrite.*;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.RemoveImport;
import org.openrewrite.java.tree.*;

import java.util.Optional;

public class MigrateManagedBeans extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Migriere JSF ManagedBeans auf CDI";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Mit Jakarta EE 9 ist die @ManagedBeans Annotation von Jakarta Faces deprecated und mit 10 removed, damit " +
                "das Bean-Management innerhalb Jakarta EE einheitlich mittels CDI passiert. Dieses Rezept ändert diese " +
                "Beans zu @Named CDI-Beans und übernimmt ggf. den gesetzen Namen.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.Annotation visitAnnotation(J.Annotation annotation, ExecutionContext executionContext) {
                annotation = super.visitAnnotation(annotation, executionContext);
                if (!annotation.getSimpleName().equals("ManagedBean")) {
                    return annotation;
                }
                doAfterVisit(new RemoveImport<>("jakarta.faces.bean.ManagedBean", true));
                Optional<String> name = annotation.getArguments().stream()
                        .filter(J.Assignment.class::isInstance)
                        .map(J.Assignment.class::cast)
                        .filter(assignment -> ((J.Identifier) assignment.getVariable()).getSimpleName().equals("name"))
                        .map(assignment -> assignment.getAssignment().printTrimmed(getCursor()))
                        .findFirst();
                maybeAddImport("jakarta.inject.Named", false);
                if (name.isEmpty()) {
                    return JavaTemplate.apply(
                            "@Named",
                            getCursor(),
                            annotation.getCoordinates().replace()
                    );
                }
                return JavaTemplate.apply(
                        "@Named(#{})",
                        getCursor(),
                        annotation.getCoordinates().replace(),
                        name.get()
                );
            }

        };
    }
}
