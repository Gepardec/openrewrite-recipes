package com.gepardec.eap8.common.recipes.myfaces;

import org.openrewrite.*;
import org.openrewrite.java.JavaTemplate;
import org.openrewrite.marker.SearchResult;
import org.openrewrite.xml.XmlVisitor;
import org.openrewrite.xml.search.FindTags;
import org.openrewrite.xml.tree.Xml;
import org.openrewrite.xml.tree.Xml.Attribute;

import java.util.List;

public class ReplaceMyfacesTomahawkFileUpload extends Recipe {
    @Override
    public @NlsRewrite.DisplayName String getDisplayName() {
        return "Ersetze den Apache MyFaces Tomahawk Fileupload";
    }

    @Override
    public @NlsRewrite.Description String getDescription() {
        return "Die Apache MyFaces Bibliothek ist veraltet und nicht mit Jakarta kompatibel. Diese stellt einen Fileupload " +
                "unter dem Namen Tomahawk zur Verfügung, der benutzt wurde, bevor JSF einen Fileupload out-of-the-box " +
                "unterstützte. Dieses Rezept ändert die Usages dieses Tomahawk fileUploads in XHTML-Files zum JSF-Fileupload. " +
                "Derzeit muss der lokale Name des Tomahawk XMLNS auf \"t\" gesetzt sein.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlVisitor<>() {
                    @Override
                    public Xml visitTag(Xml.Tag tag, ExecutionContext executionContext) {
                        if (!tag.getName().equals("t:inputFileUpload")) {
                            return super.visitTag(tag, executionContext);
                        }
                        var extractedAttributes = extractAttributes(tag);

                        String newTagSource = generateJSFFileUpload(extractedAttributes);
                        Xml.Tag newTag = Xml.Tag.build(newTagSource);

                        return super.visitTag(newTag, executionContext);
                    }

                    private String generateJSFFileUpload(FileUploadAttributes attributes) {
                        final String template =
                                "<h:form id=\"form\" enctype=\"multipart/form-data\" prependId=\"false\">" +
                                "\t<h:inputFile id=\"%s\" value=\"%s\" %s />" +
                                "</h:form>";

                        String accept = attributes.accept != null ?
                                String.format("accept=\"%s\"", attributes.accept) : "";

                        return String.format(
                                template,
                                attributes.id,
                                attributes.value,
                                accept
                        );
                    }

                    private FileUploadAttributes extractAttributes(Xml.Tag tag) {
                        FileUploadAttributes extractedAttributes = new FileUploadAttributes();
                        tag.getAttributes().forEach(attribute -> {
                            switch (attribute.getKeyAsString()) {
                                case "id":
                                    extractedAttributes.id = attribute.getValueAsString();
                                    break;
                                case "value":
                                    extractedAttributes.value = attribute.getValueAsString();
                                    break;
                                case "accept":
                                    extractedAttributes.accept = attribute.getValueAsString();
                                    break;
                            }
                        });
                        return extractedAttributes;
                    }
                };
    }

    private static class FileUploadAttributes {
        String id = "upload";
        String value = "";
        String accept;

    }
}
