package org.howard.edu.lsp.finalexam.question2;

public class ClientExample {
    public static void main(String[] args) {
        DocumentFactory pdfFactory = new PdfDocumentFactory();
        DocumentFactory wordFactory = new WordDocumentFactory();
        DocumentFactory textFactory = new TextDocumentFactory();

        System.out.println(pdfFactory.generateDocument());
        System.out.println(wordFactory.generateDocument());
        System.out.println(textFactory.generateDocument());

        System.out.println("Generator 1 count: " + pdfFactory.getDocumentCount());
        System.out.println("Generator 2 count: " + wordFactory.getDocumentCount());
    }
}