package com.gepardec.common.recipes.maven.dependencies;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import java.util.ArrayList;

public class ForcefullyChangePlugin extends Recipe {
    String artifactId;
    String groupId;

    String newArtifactId;
    String newGroupId;

    String newVersion;

    public ForcefullyChangePlugin(String artifactId, String groupId, String newArtifactId, String newGroupId, String newVersion) {
        this.artifactId = artifactId;
        this.groupId = groupId;
        this.newArtifactId = newArtifactId == null ? artifactId : newArtifactId;
        this.newGroupId = newGroupId == null ? groupId : newGroupId;
        this.newVersion = newVersion;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Ändere IMMER ein Maven Plugin";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Passt immer groupId, artifactId und version eines Maven-Plugins an. Das Standard-Rezept von OpenRewrite " +
                "validiert die Parameter und basiert auf einem Maven-Metamodell, was in manchen Fällen eine korrekte Änderung " +
                "verhindert. Dieses Rezept führt diese Änderung primitv auf XML-Ebene durch.";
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
                         .anyMatch("pluginManagement"::equals)) {
                     return tag;
                 }
                 if (!tag.getName().equals("plugin")) {
                     return tag;
                 }
                 if (!tag.getChildValue("artifactId").orElse("").equals(artifactId)) {
                     return tag;
                 }

                 if (!tag.getChildValue("groupId").orElse("").equals(groupId)) {
                     return tag;
                 }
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
