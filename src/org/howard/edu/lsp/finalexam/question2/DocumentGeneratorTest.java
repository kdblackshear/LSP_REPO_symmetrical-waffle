package org.howard.edu.lsp.finalexam.question2;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DocumentGeneratorTest {

    /** Verifies generating PDF produces the expected message. */
    @Test
    void testPDFGeneration() {
        DocumentFactory pdfFactory = new PdfDocumentFactory();
        String result = pdfFactory.generateDocument();
        assertEquals("Generating PDF document", result);
    }

    /** Verifies generating Word produces the expected message. */
    @Test
    void testWordGeneration() {
        DocumentFactory wordFactory = new WordDocumentFactory();
        String result = wordFactory.generateDocument();
        assertEquals("Generating Word document", result);
    }

    /** Verifies generating Text produces the expected message. */
    @Test
    void testTextGeneration() {
        DocumentFactory textFactory = new TextDocumentFactory();
        String result = textFactory.generateDocument();
        assertEquals("Generating Text document", result);
    }

    /** Verifies repeated requests for the registry return the same object. */
    @Test
    void testSharedRegistryIdentity() {
        DocumentRegistry registry1 = DocumentRegistry.getInstance();
        DocumentRegistry registry2 = DocumentRegistry.getInstance();
        assertNotNull(registry1);
        assertSame(registry1, registry2);
    }

    /**
     * Verifies three documents through different generators increment
     * the shared count by exactly three. Do not assume initial count zero.
     */
    @Test
    void testApplicationWideDocumentCount() {
        DocumentRegistry registry = DocumentRegistry.getInstance();
        int initialCount = registry.getDocumentCount();

        DocumentFactory pdfFactory = new PdfDocumentFactory();
        DocumentFactory wordFactory = new WordDocumentFactory();
        DocumentFactory textFactory = new TextDocumentFactory();

        pdfFactory.generateDocument();
        wordFactory.generateDocument();
        textFactory.generateDocument();

        int finalCount = registry.getDocumentCount();
        assertEquals(3, finalCount - initialCount);
        assertEquals(finalCount, pdfFactory.getDocumentCount());
        assertEquals(finalCount, textFactory.getDocumentCount());
    }
}