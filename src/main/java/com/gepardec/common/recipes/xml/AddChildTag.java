package com.gepardec.common.recipes.xml;

import org.openrewrite.*;
import org.openrewrite.xml.XPathMatcher;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

import java.util.ArrayList;

public class AddChildTag extends Recipe {

    @Option
    String xPath;

    @Option
    String tagSource;

    Xml.Tag createdTag;

    public AddChildTag(String xPath, String tagSource) {
        this.xPath = xPath;
        this.tagSource = tagSource;
        createdTag = Xml.Tag.build(tagSource);
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Füge einen Child-Tag hinzu";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Fügt allen Tags, auf die die xPath-Expression zutrifft, den in tagSource definierten Tag als Child hinzu.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                tag = super.visitTag(tag, executionContext);

                if (!new XPathMatcher(xPath).matches(getCursor())) {
                    return tag;
                }
                ArrayList<Content> newContents = new ArrayList<>(tag.getContent());
                newContents.add(createdTag.withPrefix(tag.getPrefix() + "\t"));

                return tag.withContent(newContents);
            }
        };
    }
}
