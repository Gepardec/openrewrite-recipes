package com.gepardec.common.recipes.maven.plugins;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.XPathMatcher;
import org.openrewrite.xml.tree.Xml;

public class ChangeManagedPluginGroupIdAndArtifactId extends Recipe {
    private static final XPathMatcher MANAGED_PLUGIN_MATCHER = new XPathMatcher("//pluginManagement//plugin");

    String oldGroupId;
    String oldArtifactId;
    String newGroupId;
    String newArtifactId;
    String newVersion;

    public ChangeManagedPluginGroupIdAndArtifactId(String oldGroupId, String oldArtifactId, String newGroupId, String newArtifactId, String newArtifact, String newVersion) {
        this.oldGroupId = oldGroupId;
        this.oldArtifactId = oldArtifactId;
        this.newGroupId = newGroupId == null ? oldGroupId : newGroupId;
        this.newArtifactId = newArtifactId == null ? oldArtifactId : newArtifactId;
        this.newVersion = newVersion;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Ändere die GAV eines managed Plugins";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Ändert groupId, artifactId und version des angegebenen Plugins im pluginManagement.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new MavenIsoVisitor<ExecutionContext>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);
                if (!isManagedPluginTag(tag)) {
                    return tag;
                }

                if (!(tag.getChildValue("groupId").orElse("").equals(oldGroupId) &&
                        tag.getChildValue("artifactId").orElse("").equals(oldArtifactId))
                ) {
                    return tag;
                }

                String version = newVersion == null ? tag.getChildValue("version").orElse("") : newVersion;

                return tag
                        .withChildValue("groupId", newGroupId)
                        .withChildValue("artifactId", newArtifactId)
                        .withChildValue("version", version);
            }


            public boolean isManagedPluginTag(Xml.Tag tag) {
                return tag.getName().equals("plugin") &&
                        getCursor().getPathAsStream()
                                .filter(Xml.Tag.class::isInstance)
                                .map(Xml.Tag.class::cast)
                                .anyMatch(parent -> parent.getName().equals("pluginManagement"));
            }

        };
    }
}
