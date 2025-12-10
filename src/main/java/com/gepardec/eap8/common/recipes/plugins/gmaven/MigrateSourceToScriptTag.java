package com.gepardec.eap8.common.recipes.plugins.gmaven;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

import java.util.List;

public class MigrateSourceToScriptTag extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Migriere Script-Tag zu Source-Tag des gmaven-plugin / gmavenplus-plugin";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Dieses Rezept ändert den Tagnamen/-hierarchie von //configuration/source zu" +
                " //configuration/scripts/script des gmaven-plugin, was für die Migration auf gmavenplus-plugin" +
                " notwendig ist.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);

                if (!tag.getName().equals("source"))
                    return tag;

                if (getCursor().getPathAsStream()
                        .filter(Xml.Tag.class::isInstance)
                        .map(Xml.Tag.class::cast)
                        .filter(parentTag -> parentTag.getName().equals("plugin"))
                        .filter(parentTag -> parentTag.getChildValue("groupId")
                                .map("org.codehaus.gmaven"::equals)
                                .orElse(false))
                        .noneMatch(parentTag -> parentTag.getChildValue("artifactId")
                                .map("gmaven-plugin"::equals)
                                .orElse(false))) {
                    return tag;
                }

                Xml.Tag scriptTag = Xml.Tag.build("<script></script>")
                        .withPrefix(tag.getPrefix() + "\t")
                        .withContent(tag.getContent());

                return tag.withName("scripts")
                        .withContent(List.of(scriptTag));
            }
        };
    }
}
