package org.howard.edu.lsp.finalexam.question2;

import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

public class DocumentGenerator {
    private static final Map<String, Supplier<DocumentFactory>> FACTORIES = Map.of(
        "PDF", PdfDocumentFactory::new,
        "WORD", WordDocumentFactory::new,
        "TEXT", TextDocumentFactory::new
    );

    private final DocumentFactory configuredFactory;

    public DocumentGenerator() {
        this.configuredFactory = null;
    }

    public DocumentGenerator(DocumentFactory configuredFactory) {
        this.configuredFactory = configuredFactory;
    }

    public String generate() {
        if (configuredFactory == null) {
            throw new IllegalStateException("No DocumentFactory configured");
        }
        return configuredFactory.generateDocument();
    }

    public String generate(String type) {
        if (type == null) {
            throw new IllegalArgumentException("Unsupported document type");
        }
        Supplier<DocumentFactory> supplier = FACTORIES.get(type.toUpperCase(Locale.ROOT));
        if (supplier == null) {
            throw new IllegalArgumentException("Unsupported document type");
        }
        return supplier.get().generateDocument();
    }

    public int getDocumentCount() {
        return DocumentRegistry.getInstance().getDocumentCount();
    }
}