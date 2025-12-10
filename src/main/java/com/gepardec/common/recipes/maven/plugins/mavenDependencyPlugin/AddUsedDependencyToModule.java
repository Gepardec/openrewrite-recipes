package com.gepardec.common.recipes.maven.plugins.mavenDependencyPlugin;

import com.gepardec.common.recipes.maven.modules.FindModule;
import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

public class AddUsedDependencyToModule extends Recipe {

    @Option
    private final String moduleGroupId;
    @Option
    private final String moduleArtifactId;
    @Option(example = "jakarta.inject:jakarta.inject-api")
    private final String usedDependencyGAV;

    public AddUsedDependencyToModule(String moduleGroupId, String moduleArtifactId, String usedDependencyGAV) {
        this.moduleGroupId = moduleGroupId;
        this.moduleArtifactId = moduleArtifactId;
        this.usedDependencyGAV = usedDependencyGAV;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Füge eine usedDependency zu einem Modul hinzu";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Fügt den angegebenen GAV-String im maven-dependency-plugin als usedDependency im angegebenen Maven-Modul " +
                "hinzu. Das wird benötigt, um Warnings über \"unused declared dependencies\" auszuschalten.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return Preconditions.check(
                new FindModule(moduleGroupId, moduleArtifactId),
                new XmlIsoVisitor<>() {
                    @Override
                    public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                    tag = super.visitTag(tag, executionContext);

                    if (!tag.getName().equals("configuration")) {
                        return tag;
                    }
                    if (!getCursor().getPathAsCursors(this::isDependencyPlugin).hasNext()) {
                        return tag;
                    }
                    Xml.Tag usedDependencies = tag.getChild("usedDependencies").orElseGet(this::createUsedDependencies);
                    usedDependencies = (Xml.Tag) new AddUsedDependency(usedDependencyGAV).getVisitor().visit(usedDependencies, executionContext);
                    return tag.withContent(ListUtils.concat(tag.getChildren(), usedDependencies));
                    }

                    private Xml.Tag createUsedDependencies() {
                        return Xml.Tag.build("<usedDependencies></usedDependencies>");
                    }

                    private boolean isDependencyPlugin(Cursor cursor) {
                        if (!(cursor.getValue() instanceof Xml.Tag)) {
                            return false;
                        }
                        Xml.Tag tag = cursor.getValue();
                        if (tag.getName().equals("plugin")) {
                            return tag.getChildValue("artifactId").map("maven-dependency-plugin"::equals).orElse(false) &&
                                    tag.getChildValue("groupId").map("org.apache.maven.plugins"::equals).orElse(false);
                        }
                        return false;
                    }
                });


    }

}
