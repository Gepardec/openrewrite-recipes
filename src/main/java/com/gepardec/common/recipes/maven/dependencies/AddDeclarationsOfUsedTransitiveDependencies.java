package com.gepardec.common.recipes.maven.dependencies;

import com.gepardec.common.recipes.maven.dependencies.impl.AddDependenciesByTypesVisitor;
import com.gepardec.common.recipes.maven.dependencies.impl.DependenciesUsedByProject;
import com.gepardec.common.recipes.maven.dependencies.impl.FindUsedDependenciesVisitor;
import org.jetbrains.annotations.NotNull;
import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.ScanningRecipe;
import org.openrewrite.TreeVisitor;

import java.util.LinkedHashSet;
import java.util.Set;

@SuppressWarnings("unused")
public class AddDeclarationsOfUsedTransitiveDependencies extends ScanningRecipe<Set<DependenciesUsedByProject>> {

    @Override
    public @NlsRewrite.DisplayName @NotNull String getDisplayName() {
        return "Füge Deklarationen von benutzten transitiven Dependencies hinzu";
    }

    @Override
    public @NlsRewrite.Description @NotNull String getDescription() {
        return "Transitive Dependencies, die im Code eines Maven-Projekts verwendet werden, werden im POM hinzugefügt. Das behebt " +
                "\"Used undeclared dependency\" Warnings. Derzeit sind Submodule des eigenen Maven-Projekts nicht unterstützt.";
    }

    @Override
    public @NotNull Set<DependenciesUsedByProject> getInitialValue(@NotNull ExecutionContext ctx) {
        return new LinkedHashSet<>();
    }

    @Override
    public @NotNull TreeVisitor<?, ExecutionContext> getScanner(@NotNull Set<DependenciesUsedByProject> acc) {
        return new FindUsedDependenciesVisitor(acc);
    }

    @Override
    public @NotNull TreeVisitor<?, ExecutionContext> getVisitor(@NotNull Set<DependenciesUsedByProject> acc) {
        return new AddDependenciesByTypesVisitor(acc);
    }
}
