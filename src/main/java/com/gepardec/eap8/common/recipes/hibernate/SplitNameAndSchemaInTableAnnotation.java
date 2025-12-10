package com.gepardec.eap8.common.recipes.hibernate;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.AddOrUpdateAnnotationAttribute;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.search.FindAnnotations;
import org.openrewrite.java.tree.J;

import java.util.Set;

public class SplitNameAndSchemaInTableAnnotation extends Recipe {

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "SplitNameAndSchemaInTableAnnotation";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Splits @Table Annotation when containing SCHEMA.TABLENAME.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.@NotNull ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext executionContext) {
                classDecl =  super.visitClassDeclaration(classDecl, executionContext);

                boolean javax = false;
                Set<J.Annotation> tableAnnotations = FindAnnotations.find(classDecl,"@jakarta.persistence.Table");

                if (tableAnnotations.isEmpty()) {
                    tableAnnotations = FindAnnotations.find(classDecl,"@javax.persistence.Table");
                    javax=true;
                }

                if (tableAnnotations.isEmpty()) {
                    return classDecl;
                }

                J.Annotation annotation = tableAnnotations.iterator().next();

                if (annotation.getArguments()!=null) {
                    String value = annotation.getArguments().stream().map(
                            exp -> {
                                if (exp instanceof J.Assignment) {
                                    J.Assignment as = (J.Assignment) exp;
                                    J.Identifier var = (J.Identifier) as.getVariable();
                                    if ("name".equals(var.getSimpleName())) {
                                        return ((J.Literal) as.getAssignment()).getValue().toString();
                                    }
                                }
                                return "";
                            }
                    ).findFirst().orElse(null);

                    if (value!=null) {
                        String text = value;
                        if (text.contains(".")) {
                            String[] parts = text.split("[.]");
                            String schema = parts[0];
                            String table = parts[1];

                            doAfterVisit(
                                new AddOrUpdateAnnotationAttribute(
                                        javax?"javax.persistence.Table":
                                        "jakarta.persistence.Table", "name", table,null, false,false)
                                    .getVisitor());
                            doAfterVisit(
                                new AddOrUpdateAnnotationAttribute(
                                        javax?"javax.persistence.Table":
                                    "jakarta.persistence.Table", "schema", schema,null, false, false)
                                    .getVisitor());

                        }
                    }
                }

                return classDecl;
            }
        };
    }


}
