package org.howard.edu.lsp.finalexam.question2;

public class TextDocumentFactory extends DocumentFactory {
    @Override
    public Document createDocument() {
        return new TextDocument();
    }
}