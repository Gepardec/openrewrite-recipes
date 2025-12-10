package com.gepardec.common.recipes.maven.plugins.mavenDependencyPlugin;

import org.openrewrite.*;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Xml;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RemoveUsedDependency extends Recipe {
    @Override
    public String getDisplayName() {
        return "Lösche eine usedDependency";
    }

    @Override
    public String getDescription() {
        return "Löscht eine usedDependency im maven-dependency-plugin, wenn sie auf " +
                "die angegebene Regex zutrifft.";
    }

    @Option(example = "jakarta.inject:.*, jakarta.inject:jakarta.inject-api")
    public String regex;

    public RemoveUsedDependency(String regex) {
        this.regex = regex;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        Pattern pattern = Pattern.compile(regex);
        return Preconditions.check(
                new FindUsedDependencies(),
                new XmlIsoVisitor<>() {
                    @Override
                    public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                        tag = super.visitTag(tag, executionContext);

                        if (tag.getValue().isEmpty()) {
                            return tag;
                        }

                        Matcher matcher = pattern.matcher(tag.getValue().get());
                        if (!matcher.find()) {
                            return tag;
                        }

                        return null;
                    }
                });
    }
}
