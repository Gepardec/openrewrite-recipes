package com.gepardec.eap8.common.recipes;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.TypeUtils;

public class RenameDoSomethingToDoNothing extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Change method doSomething to doNothing of class OtherType";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Change method doSomething to doNothing of class OtherType. Doesn't change the definition of OtherType.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext executionContext) {
                method = super.visitMethodInvocation(method, executionContext);

                if (!method.getSimpleName().equals("doSomething")) {
                    return method;
                }

                if (!method.getSelect().getType().toString().equals("com.gepardec.OtherType")) {
                    return method;
                }

                return method.withName(method.getName().withSimpleName("doNothing"));
            }

            ;
        };
    }
}
