package org.howard.edu.lsp.finalexam.question2;

public class DocumentRegistry {
    private static final DocumentRegistry INSTANCE = new DocumentRegistry();
    private int documentCount = 0;

    private DocumentRegistry() {
    }

    public static DocumentRegistry getInstance() {
        return INSTANCE;
    }

    public void recordDocument() {
        documentCount++;
    }

    public int getDocumentCount() {
        return documentCount;
    }
}