package com.gepardec.common.recipes.files;

import com.gepardec.common.util.LSTUtil;
import org.openrewrite.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class AddFile extends ScanningRecipe<Object> {

    @Option(description = "Pfad der neuen Datei, relativ zum 'rewrite-maven-plugin' deklarierenden POM")
    String path;

    @Option(description = "Inhalt der Datei")
    String content;

    public AddFile(String path, String content) {
        this.path = path;
        this.content = content;
    }

    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Füge eine Datei hinzu";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Fügt eine Datei mit dem Inhalt 'content' unter dem Pfad 'path' hinzu. " +
                "'path' ist dabei relativ zum POM, in welchem das rewrite-maven-plugin " +
                "unter //build/plugins deklariert wird. Achtung: Wenn man das Rezept auf " +
                "ein Modul anwendet, in dem der Pfad nicht enthalten ist, wird die Datei " +
                "dennoch hinzugefügt, insofern das Verzeichnis im Gesamtprojekt enthalten ist.";
    }

    @Override
    public Collection<? extends SourceFile> generate(Object notUsed, ExecutionContext ctx) {
        List<SourceFile> sources = new ArrayList<>(super.generate(notUsed, ctx));
        sources.add(LSTUtil.parsePlainText(ctx, path, content));
        return sources;
    }

    @Override
    public Boolean getInitialValue(ExecutionContext ctx) {
        return null;
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getScanner(Object notUsed) {
        return new TreeVisitor<Tree, ExecutionContext>() {
        };
    }

}
