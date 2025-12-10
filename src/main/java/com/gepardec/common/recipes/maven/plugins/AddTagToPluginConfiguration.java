package com.gepardec.common.recipes.maven.plugins;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.marker.Markers;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import java.util.List;

public class AddTagToPluginConfiguration extends Recipe {
    @Option(description = "GroupId des Plugins")
    String pluginGroupId;

    @Option(description = "ArtifactId des Plugins")
    String pluginArtifactId;

    @Option(description = "Code des einzufügenden Tags")
    String tagSource;

    @Option(required = false, description = "GroupId eines spezifischen Maven-Moduls")
    String moduleGroupId;

    @Option(required = false, description = "ArtifactId eines spezifischen Maven-Moduls")
    String moduleArtifactId;

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Füge einen Tag in der Configuration eines Maven-Plugins hinzu";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Fügt den Tag mit dem Code 'tagSource' unter //plugin/configuration " +
                "des angegebenen Plugins hinzu. Optional einschränkbar auf ein Maven-Modul. " +
                "Achtung: Bei mehrmaligen Ausführen wird der Tag auch mehrmals hinzugefügt. " +
                "Hinzufügen eines Tags, wenn //plugin/configuration noch nicht existiert, ist " +
                "derzeit noch nicht unterstützt." ;
    }

    public AddTagToPluginConfiguration(String pluginGroupId, String pluginArtifactId, String tagSource, String moduleGroupId, String moduleArtifactId) {
        this.pluginGroupId = pluginGroupId;
        this.pluginArtifactId = pluginArtifactId;
        this.tagSource = tagSource;
        this.moduleGroupId = moduleGroupId;
        this.moduleArtifactId = moduleArtifactId;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new MavenIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);

                if (!isPluginConfiguration(tag)) {
                    return tag;
                }

                if (!isInSearchedModule()) {
                    return tag;
                }

                if (!isInSearchedPlugin()) {
                    return tag;
                }

                return addNewConfiguration(tag);
            }

            @NotNull
            private Xml.Tag addNewConfiguration(Xml.Tag tag) {
                return tag.withContent(insertNewTag(tagSource, (List<Content>) tag.getContent()));
            }

            private boolean isPluginConfiguration(Xml.Tag tag) {
                return tag.getName().equals("configuration");
            }

            private boolean isInSearchedModule() {
                return (moduleArtifactId == null || getResolutionResult().getPom().getArtifactId().equals(moduleArtifactId))
                       && (moduleGroupId == null || getResolutionResult().getPom().getGroupId().equals(moduleGroupId));
            }

            private boolean isInSearchedPlugin() {
                Xml.Tag parentTag = getParentTag();

                if (!parentTag.getName().equals("plugin")) {
                    return false;
                }

                return parentTag.getChildValue("groupId").map(pluginGroupId::equals).orElse(false)
                       && parentTag.getChildValue("artifactId").map(pluginArtifactId::equals).orElse(false);
            }

            @NotNull
            private Xml.Tag getParentTag() {
                return getCursor().getParent().getValue();
            }

            private List<Content> insertNewTag(String tagSource, List<Content> content) {
                Xml.Tag newTag = Xml.Tag.build(tagSource);

                String newTagName = newTag.getName();

                boolean alreadyPresent = content.stream()
                        .filter(c -> c instanceof Xml.Tag)
                        .map(c -> (Xml.Tag) c)
                        .anyMatch(tag -> tag.getName().equals(newTagName));

                if (alreadyPresent) {
                    return content;
                }
                // Zeilenumbruch und vier Leerzeichen als Whitespace
                Xml.CharData whitespace = new Xml.CharData(
                        Tree.randomId(),
                        "\n                    ",
                        Markers.EMPTY,
                        false,
                        "",
                        ""
                );
                return ListUtils.concat(ListUtils.concat(content, whitespace), newTag);
            }

        };
    }
}
