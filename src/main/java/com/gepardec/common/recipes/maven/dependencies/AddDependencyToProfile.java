package com.gepardec.common.recipes.maven.dependencies;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.*;
import org.openrewrite.maven.AddDependencyVisitor;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.maven.MavenTagInsertionComparator;
import org.openrewrite.maven.internal.InsertDependencyComparator;
import org.openrewrite.maven.tree.Scope;
import org.openrewrite.xml.AddToTagVisitor;
import org.openrewrite.xml.tree.Xml;

import jakarta.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class AddDependencyToProfile  extends Recipe {


    @Override
    public @NlsRewrite.DisplayName @NotNull String getDisplayName() {
        return "AddDependencyToProfile";
    }

    @Override
    public @NlsRewrite.Description @NotNull String getDescription() {
        return "Adds an Dependency to given Profile.";
    }

    @Option(displayName = "Id",
            description = "The profile id.",
            example = "default")
    String id;

    @Option(displayName = "Group",
            description = "The first part of a dependency coordinate `com.google.guava:guava:VERSION`.",
            example = "com.google.guava")
    String groupId;

    @Option(displayName = "Artifact",
            description = "The second part of a dependency coordinate `com.google.guava:guava:VERSION`.",
            example = "guava")
    String artifactId;

    @Option(displayName = "Version",
            description = "An exact version number or node-style semver selector used to select the version number.",
            example = "29.X",
            required = false)
    String version;

    @Option(displayName = "Scope",
            description = "A scope to use when it is not what can be inferred from usage. Most of the time this will be left empty, but " +
                    "is used when adding a runtime, provided, or import dependency.",
            example = "runtime",
            valid = {"import", "runtime", "provided"},
            required = false)
    @Nullable
    String scope;

    @Option(displayName = "Type",
            description = "The type of dependency to add. If omitted Maven defaults to assuming the type is \"jar\".",
            valid = {"jar", "pom", "war"},
            example = "jar",
            required = false)
    @Nullable
    String type;

    @Option(displayName = "Classifier",
            description = "A Maven classifier to add. Most commonly used to select shaded or test variants of a library",
            example = "test",
            required = false)
    @Nullable
    String classifier;

    public AddDependencyToProfile(String id, String groupId, String artifactId, String version, @Nullable String scope, @Nullable String type, @Nullable String classifier) {
        this.id = id;
        this.groupId = groupId;
        this.artifactId = artifactId;
        this.version = version;
        this.scope = scope;
        this.type = type;
        this.classifier = classifier;
    }

    @Override
    public @NotNull TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                new FindProfile(id),
                new MavenIsoVisitor<>() {
                    @Override
                    public Xml.Document visitDocument(Xml.Document document, ExecutionContext executionContext) {
                        document = super.visitDocument(document, executionContext);

                        if (dependencyExists(document)) {
                            return document;
                        }

                        List<Xml.Tag> profiles = document.getRoot().getChild("profiles").get().getChildren();

                        Xml.Tag profile = profiles.stream().filter(p->p.getChild("id").get().getValue().get().equals(id)).findFirst().orElse(null);
                        if(profile==null) {
                            return document;
                        }

                        Xml.Tag dependencies = profile.getChild("dependencies").orElse(null);
                        if (dependencies==null) {
                            Xml.Tag dependencyTag = Xml.Tag.build("\n<dependencies>\n<dependency>\n<groupId>" + groupId + "</groupId>\n<artifactId>" + artifactId + "</artifactId>\n" + (version == null ? "" : "<version>" + version + "</version>\n") + (classifier == null ? "" : "<classifier>" + classifier + "</classifier>\n") + (type != null && !"jar".equals(type) ? "<type>" + type + "</type>\n" : "") + (scope != null && !"compile".equals(scope) ? "<scope>" + scope + "</scope>\n" : "")  + "</dependency>\n</dependencies>");
                            this.doAfterVisit(new AddToTagVisitor(profile, dependencyTag, new InsertDependencyComparator(profile.getContent() == null ? Collections.emptyList() : profile.getContent(), dependencyTag)));
                        } else {
                            Xml.Tag dependencyTag = Xml.Tag.build("\n<dependency>\n<groupId>" + groupId + "</groupId>\n<artifactId>" + artifactId + "</artifactId>\n" + (version == null ? "" : "<version>" + version + "</version>\n") + (classifier == null ? "" : "<classifier>" + classifier + "</classifier>\n") + (type != null && !"jar".equals(type) ? "<type>" + type + "</type>\n" : "") + (scope != null && !"compile".equals(scope) ? "<scope>" + scope + "</scope>\n" : "") + "</dependency>");
                            this.doAfterVisit(new AddToTagVisitor(dependencies, dependencyTag, new InsertDependencyComparator(dependencies.getContent() == null ? Collections.emptyList() : dependencies.getContent(), dependencyTag)));
                        }

                        return document;
                    }

                    private boolean dependencyExists(Xml.Document document) {
                        try {
                            List<Xml.Tag> profiles = document.getRoot().getChild("profiles").get().getChildren();

                            Xml.Tag profile = profiles.stream().filter(p->p.getChild("id").get().getValue().get().equals(id)).findFirst().orElse(null);
                            if(profile==null) {
                                return false;
                            }

                            profile
                                    .getChild("dependencies").get()
                                    .getChild("dependency").get()
                                    .getChild("groupId").get().getValue().orElse("none").equals(groupId);
                        } catch (Exception e) {
                            return false;
                        }
                        return true;
                    }
                });
    }

}
