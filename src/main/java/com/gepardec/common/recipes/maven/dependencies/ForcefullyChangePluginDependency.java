package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.*;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import java.util.ArrayList;

public class ForcefullyChangePluginDependency extends Recipe {
    String artifactId;
    String groupId;

    String newArtifactId;
    String newGroupId;

    String newVersion;

    public ForcefullyChangePluginDependency(String artifactId, String groupId, String newArtifactId, String newGroupId, String newVersion) {
        this.artifactId = artifactId;
        this.groupId = groupId;
        this.newArtifactId = newArtifactId == null ? artifactId : newArtifactId;
        this.newGroupId = newGroupId == null ? groupId : newGroupId;
        this.newVersion = newVersion;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Ändere IMMER die Version einer Plugin-Dependency";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Ändert immer die Version einer Dependency innerhalb eine Plugins. Das Standard-Rezept von OpenRewrite " +
                "validiert die Versionen und basiert auf einem Maven-Metamodell, was in manchen Fällen eine korrekte Änderung " +
                "verhindert. Dieses Rezept setzt einfach nur die Version, daher ist auch ein Dependency-Downgrade möglich.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
         return new MavenIsoVisitor<>() {
             @Override
             public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                 tag = super.visitTag(tag, executionContext);
                 if (getCursor().getPathAsStream()
                         .filter(Xml.Tag.class::isInstance)
                         .map(Xml.Tag.class::cast)
                         .map(Xml.Tag::getName)
                         .noneMatch("plugin"::equals)) {
                     return tag;
                 }
                 if (!tag.getName().equals("dependency")) {
                     return tag;
                 }
                 if (!tag.getChildValue("artifactId").orElse("").equals(artifactId)) {
                     return tag;
                 }

                 if (!tag.getChildValue("groupId").orElse("").equals(groupId)) {
                     return tag;
                 }
                 System.out.println(tag.getChildValue("groupId").orElse(""));

                 tag = tag.withChildValue("artifactId", newArtifactId);
                 tag = tag.withChildValue("groupId", newGroupId);

                 if (newVersion == null) {
                     return tag;
                 }

                 if (tag.getChildValue("version").isPresent()) {
                     return tag.withChildValue("version", newVersion);
                 } else {
                     Xml.Tag version = Xml.Tag.build("<version>" + newVersion + "</version>")
                             .withPrefix("\t" + tag.getPrefix());

                     ArrayList<Content> content = new ArrayList<>(tag.getContent());
                     content.add(version);
                     return tag.withContent(content);
                 }
             }
         };
    }
}
