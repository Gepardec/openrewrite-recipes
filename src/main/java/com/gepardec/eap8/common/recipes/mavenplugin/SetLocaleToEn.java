package com.gepardec.eap8.common.recipes.mavenplugin;

import org.jetbrains.annotations.NotNull;
import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SetLocaleToEn extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Setze die Locale vom org.codehaus.mojo:jaxb2-maven-plugin auf \"en\"";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Eventuell tritt bei diesem Maven-Plugin aufgrund eines Bugs eine NumberFormatException auf. Dieses " +
                "Rezept behebt diese mysteriösen NumberFormatExceptions, indem es als Workaround die Lokale des Plugins" +
                "auf \"en\" setzt.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);

                if (!tag.getName().equals("configuration")) {
                    return tag;
                }

                Optional<Xml.Tag> plugin = findEnclosingPlugin();

                if (plugin.isEmpty()) {
                    return tag;
                }

                if (!isJaxb2MavenPlugin(plugin.get())) {
                    return tag;
                }

                if (tag.getChildValue("locale").isPresent()) {
                    return tag;
                }

                List<Content> content = addEnLocale(tag);

                return tag.withContent(content);

            }

            @NotNull
            private List<Content> addEnLocale(Xml.Tag tag) {
                Xml.Tag locale = generateEnLocale(tag);
                List<Content> content = new ArrayList<>(tag.getContent());
                content.add(locale);
                return content;
            }

            @NotNull
            private Xml.Tag generateEnLocale(Xml.Tag tag) {
                return Xml.Tag.build("<locale>en</locale>")
                        .withPrefix(tag.getPrefix() + "\t");
            }

            @NotNull
            private Optional<Xml.Tag> findEnclosingPlugin() {
                Optional<Xml.Tag> plugin = getCursor().getPathAsStream()
                        .filter(Xml.Tag.class::isInstance)
                        .map(Xml.Tag.class::cast)
                        .filter(parent -> parent.getName().equals("plugin"))
                        .findFirst();
                return plugin;
            }

            private boolean isJaxb2MavenPlugin(Xml.Tag plugin) {
                return plugin.getChildValue("groupId").orElse("").equals("org.codehaus.mojo") &&
                        plugin.getChildValue("artifactId").orElse("").equals("jaxb2-maven-plugin");
            }
        };
    }
}
