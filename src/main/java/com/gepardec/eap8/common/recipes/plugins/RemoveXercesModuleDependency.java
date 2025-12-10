package com.gepardec.eap8.common.recipes.plugins;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.maven.MavenIsoVisitor;
import org.openrewrite.xml.tree.Xml;

import java.util.Optional;

public class RemoveXercesModuleDependency extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return null;
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return null;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new MavenIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);
                if (!tag.getName().equals("plugin")) {
                    return tag;
                }

                if (!tag.getChildValue("groupId").map("org.apache.maven.plugins"::equals).orElse(false)) {
                    return tag;
                }
                if (!tag.getChildValue("artifactId").map("maven-jar-plugin"::equals).orElse(false)) {
                    return tag;
                }

                if (!tag.getChild("configuration")
                        .map(child -> child.getChild("archive"))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map(child -> child.getChild("manifestEntries"))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map(child -> child.getChild("Dependencies"))
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map(Xml.Tag::getValue)
                        .filter(Optional::isPresent)
                        .map(Optional::get)
                        .map("org.apache.xerces"::equals)
                        .orElse(false)) {
                    return tag;
                }

                return null;
            }
        };
    }
}
