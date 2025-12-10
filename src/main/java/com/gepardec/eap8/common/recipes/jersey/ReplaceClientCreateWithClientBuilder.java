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
import org.openrewrite.java.tree.Statement;

public class ReplaceClientCreateWithClientBuilder extends Recipe {

    private static final MethodMatcher CLIENT_CREATE_MATCHER =
            new MethodMatcher("jakarta.ws.rs.client.Client create(..)");

    private static final String CLIENT_BUILDER_FQN = "jakarta.ws.rs.client.ClientBuilder";
    private static final JavaTemplate CLIENT_BUILDER_TEMPLATE = JavaTemplate
            .builder("ClientBuilder.newClient(#{any()})")
            .build();

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Löscht ein Jersey-ClientCreate Aufruf mit dem Jakarta ClientBuilder";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Löscht ein Jersey-ClientCreate Aufruf mit dem Jakarta ClientBuilder";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext executionContext) {
                method = super.visitMethodInvocation(method, executionContext);
                if (!CLIENT_CREATE_MATCHER.matches(method)) {
                    return method;
                }

                Expression argument = method.getArguments().get(0);

                maybeAddImport(CLIENT_BUILDER_FQN, false);
                return CLIENT_BUILDER_TEMPLATE.apply(
                        updateCursor(method),
                        method.getCoordinates().replace(),
                        argument
                );
            }
        };
    }
}
