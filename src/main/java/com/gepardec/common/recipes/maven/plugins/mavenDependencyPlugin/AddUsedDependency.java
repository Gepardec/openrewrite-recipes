package com.gepardec.common.recipes.maven.plugins.mavenDependencyPlugin;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

import java.util.List;

public class AddUsedDependency extends Recipe {
    @Option(example = "jakarta.inject:jakarta.inject-api")
    private final String usedDependencyGAV;

    public AddUsedDependency(String usedDependencyGAV) {
        this.usedDependencyGAV = usedDependencyGAV;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Füge eine usedDependency JEDEM Maven-Modul hinzu";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Fügt den angegebenen GAV-String im maven-dependency-plugin als usedDependency JEDEM Maven-Modul " +
                "hinzu. Das wird benötigt, um Warnings über \"unused declared dependencies\" auszuschalten.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
                    @Override
                    public Xml.@NotNull Tag visitTag(Xml.@NotNull Tag usedDependenciesTag, @NotNull ExecutionContext executionContext) {
                        usedDependenciesTag = super.visitTag(usedDependenciesTag, executionContext);
                        if (containsUsedDependency(usedDependenciesTag)) {
                            return usedDependenciesTag;
                        }

                        return addUsedDependency(usedDependenciesTag);
                    }
                };
    }

    @NotNull
    private Xml.Tag addUsedDependency(Xml.@NotNull Tag usedDependenciesTag) {
        return usedDependenciesTag.withContent(addUsedDependency(usedDependenciesTag.getChildren()));
    }

    @NotNull
    private List<Xml.Tag> addUsedDependency(List<Xml.Tag> usedDependencies) {
        return ListUtils.concat(createUsedDependency(), usedDependencies);
    }

    @SuppressWarnings("LanguageMismatch")
    @NotNull
    private Xml.Tag createUsedDependency() {
        final String template = "<usedDependency>%s</usedDependency>";
        String tagSource = String.format(template, usedDependencyGAV);
        return Xml.Tag.build(tagSource);
    }

    private boolean containsUsedDependency(Xml.Tag tag) {
        return tag.getChildren().stream().anyMatch(this::isUsedDependency);
    }

    @NotNull
    private Boolean isUsedDependency(Xml.Tag tag) {
        return tag.getValue().map(value -> value.equals(usedDependencyGAV)).orElse(false);
    }
}
