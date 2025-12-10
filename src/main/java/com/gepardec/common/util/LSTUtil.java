package com.gepardec.common.util;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Parser;
import org.openrewrite.SourceFile;
import org.openrewrite.text.PlainTextParser;
import org.openrewrite.xml.tree.Xml;

import java.nio.file.Path;
import java.util.List;

public class LSTUtil {

    public static boolean hasBeanWithId(Xml.Document document, String id) {
        return document.getRoot().getChildren().stream()
                .anyMatch(tag -> tag.getName().equals("bean") &&
                        tag.getAttributes().stream().anyMatch(attribute -> attribute.getKeyAsString().equals("id") &&
                                attribute.getValueAsString().equals(id)));
    }

    public static SourceFile parsePlainText(ExecutionContext ctx, String path, String content) {
        Parser.Input input = Parser.Input.fromString(Path.of(path), content);
        return PlainTextParser.builder()
                .build()
                .parseInputs(List.of(input), Path.of(""), ctx)
                .findFirst()
                .orElseThrow(
                        () -> new IllegalStateException("Couldn't add the Sourcefile" + path +
                                                        "\n because PlainTextParser ignored the input!"));
    }
}
