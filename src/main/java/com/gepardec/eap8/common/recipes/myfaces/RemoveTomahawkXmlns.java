package com.gepardec.eap8.common.recipes.myfaces;

import org.openrewrite.ExecutionContext;
import org.openrewrite.NlsRewrite;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.trait.Namespaced;
import org.openrewrite.xml.tree.Xml;

public class RemoveTomahawkXmlns extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Lösche den XML-NS von Apache MyFaces Tomahawk";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Löscht alle Verwendungen des XML-NS des Fileuploads Tomahawk der Apache MyFaces JSF-Library.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Attribute visitAttribute(Xml.Attribute attribute, ExecutionContext executionContext) {
                return attribute.getValueAsString().equals("http://myfaces.apache.org/tomahawk") ?
                        null : attribute;
            }
        };
    }
}
