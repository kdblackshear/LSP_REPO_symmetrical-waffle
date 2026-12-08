package org.howard.edu.lsp.finalexam.question2;

public abstract class DocumentFactory {
    public abstract Document createDocument();

    public final String generateDocument() {
        Document document = createDocument();
        if (document == null) {
            throw new IllegalStateException("Factory created a null document");
        }
        String output = document.generate();
        DocumentRegistry.getInstance().recordDocument();
        return output;
    }

    public int getDocumentCount() {
        return DocumentRegistry.getInstance().getDocumentCount();
    }
}