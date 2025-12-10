package com.gepardec.eap8.common.recipes.plugins;

import org.openrewrite.*;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

import java.util.List;

public class MigrateSwaggerCodegen extends Recipe {

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Migriere swagger-codegen-maven-plugin auf Jakarta";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Migriert das swagger-codegen-maven-plugin auf Jakarta EE 9. Die Plugin-Konfiguration \"java8\" wird entfernt," +
                "das Flag \"jakarta\" wird auf true gesetzt.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);
                if (!tag.getName().equals("configOptions")) {
                    return tag;
                }
                if (!getCursor().getPathAsCursors(this::isSwaggerCodegenPluginDecl).hasNext()) {
                    return tag;
                }
                List<Xml.Tag> children = ListUtils.map(tag.getChildren(), childTag -> childTag.getName().equals("java8") ? null : childTag);
                children = ListUtils.concat(children, Xml.Tag.build("<jakarta>true</jakarta>").withPrefix(children.get(0).getPrefix()));
                tag = tag.withContent(children);
                return tag;
            }

            private boolean isSwaggerCodegenPluginDecl(Cursor cursor) {
                if (cursor.getValue() instanceof Xml.Tag) {
                    return ((Xml.Tag) cursor.getValue())
                            .getChild("artifactId")
                            .map(tag -> tag.getValue()
                                    .map(value -> value.equals("swagger-codegen-maven-plugin"))
                                    .orElse(false))
                            .orElse(false);
                }
                return false;
            }
        };
    }
}
