package com.gepardec.common.recipes.javaSE;

import org.openrewrite.*;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.java.MethodMatcher;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Statement;
import org.openrewrite.java.tree.TypeUtils;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class WrapInTryWithResources extends Recipe {
    @Option
    String autoClosableClassFqn;

    @Option
    String consumerMethodPattern;

    private JavaType startType;

    private MethodMatcher consumerMethodMatcher;
    private ContainsMethodInvocationVisitor containsMethodInvocationVisitor = new ContainsMethodInvocationVisitor();


    public WrapInTryWithResources(String autoClosableClassFqn, String consumerMethodPattern) {
        this.autoClosableClassFqn = autoClosableClassFqn;
        this.consumerMethodPattern = consumerMethodPattern;

        startType = JavaType.buildType(autoClosableClassFqn);
        consumerMethodMatcher = new MethodMatcher(consumerMethodPattern);
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.Block visitBlock(J.Block block, ExecutionContext executionContext) {
                block =  super.visitBlock(block, executionContext);
                List<Statement> statements = block.getStatements();
                Map<Integer, Integer> boundaries = new HashMap<>();


                for (int i = 0; i < statements.size(); i++) {
                    Statement current = statements.get(i);
                    if (current instanceof J.VariableDeclarations) {
                        J.VariableDeclarations variableDecl = (J.VariableDeclarations) current;
                        if (TypeUtils.isAssignableTo(startType, variableDecl.getType())) {
                            boundaries.put(i, null);
                        }
                    }
                    if (containsMethodInvocationVisitor.reduce(current, new AtomicBoolean(false)).get()) {
                        Optional<Integer> closingBoundary = boundaries.keySet()
                                .stream()
                                .filter(key -> boundaries.get(key) == null)
                                .findFirst();
                        if (closingBoundary.isPresent()) {
                            boundaries.put(closingBoundary.get(), i);
                        }
                    }
                }

                if (boundaries.isEmpty()) {
                    return block;
                }

                Set<Integer> keySet = boundaries.keySet();
                for (int key : keySet) {
                    List<Statement> templateParams = new LinkedList<>();
                    String template = "try(#{any()}) { ";
                    for (int i = key; i <= boundaries.get(key); i++) {
                        templateParams.add(statements.get(i));
                        template += "#{any()};";
                    }
                    block = JavaTemplate.apply(template,
                            updateCursor(block),
                            statements.get(key).getCoordinates().replace(),
                            templateParams.toArray());
                }

                List<Statement> newStatements = new LinkedList<>();
                int boundariesIndex = 0;
                statements = block.getStatements();
                Integer[] boundaryValues = boundaries.values().toArray(new Integer[0]);
                Integer[] boundaryKeys = boundaries.keySet().toArray(new Integer[0]);
                for (int i = 0; i < statements.size(); i++) {
                    int boundaryKey = boundariesIndex < boundaryKeys.length ? boundaryKeys[boundariesIndex] : Integer.MAX_VALUE;
                    if (i <= boundaryKey) {
                        newStatements.add(statements.get(i));
                    }

                    if (boundariesIndex < boundaryValues.length && i == boundaryValues[boundariesIndex]) {
                        boundariesIndex++;
                    }
                }

                return block.withStatements(newStatements);
            }
        };
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Wrappe Code in ein try-with-resources Statement";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Beginnend bei einer Variablendeklaration wird bis zum angegebenen Methodenaufruf der gesamte Code in ein try-with-resources-Statement gepackt.";
    }

    private class ContainsMethodInvocationVisitor extends JavaIsoVisitor<AtomicBoolean> {
        @Override
        public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, AtomicBoolean hasMethod) {
            if (consumerMethodMatcher.matches(method)) {
                hasMethod.set(true);
            }
            return super.visitMethodInvocation(method, hasMethod);
        }


    }
}
