package com.gepardec.eap8.common.recipes.jersey;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeUtils;

public class ReplaceJerseyPostWithFormPost extends Recipe {
    private static final MethodMatcher POST_MATCHER =
            new MethodMatcher("com.sun.jersey.api.client.WebResource.Builder post(..)");

    private static final String ENTITY_FQN = "jakarta.ws.rs.client.Entity";
    private static final JavaTemplate ENTITY_FORM_TEMPLATE = JavaTemplate
            .builder("Entity.form(#{any()})")
            .build();
    public static final String MULTIVALUED_MAP_FQN = "jakarta.ws.rs.core.MultivaluedMap";

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Jersey-Post Aufrufe werden Jakarta Form Posts";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Jersey-Post Aufrufe werden Jakarta Form Posts, wenn eine MultivaluedMap übergeben wird";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext executionContext) {
                method = super.visitMethodInvocation(method, executionContext);
                if (!POST_MATCHER.matches(method)) {
                    return method;
                }

                Expression argument2 = method.getArguments().get(1);
                if (!TypeUtils.isAssignableTo(MULTIVALUED_MAP_FQN, argument2.getType())) {
                    return method;
                }

                maybeAddImport(ENTITY_FQN, false);
                return ENTITY_FORM_TEMPLATE.apply(
                        updateCursor(method),
                        method.getCoordinates().replaceArguments(),
                        argument2
                );
            }
        };
    }
}
