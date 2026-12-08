Conversation with Gemini:

ME: Can you help me with this implementation, explaining the process and decision for my understanding?: [Question 2 Background and Given Code]

GEMINI: To solve both parts of the problem cleanly, you can combine two classic object-oriented design patterns in org.howard.edu.lsp.finalexam.question2:

Singleton Pattern on DocumentRegistry — guarantees a single shared registry instance across the application, blocks external instantiation (new DocumentRegistry()), and gives every generator the exact same application-wide count.

Factory Method Pattern (paired with a polymorphic Document abstraction) — decouples which document is created from how a generator produces and records it, eliminates if/else branching on document types, and lets you add new document formats by adding new classes rather than editing existing ones.

Design Decisions & Process
1. Shared Document Registry (Singleton)
Problem in existing code: DocumentGenerator creates new DocumentRegistry() per generator instance, so generator1 and generator2 track separate counts (2 and 1) instead of a shared application-wide total (3).

Design choice: Make DocumentRegistry's constructor private, hold a single private static final DocumentRegistry INSTANCE = new DocumentRegistry(); (eager initialization is thread-safe in Java without synchronization overhead), and expose public static DocumentRegistry getInstance().

Failure-safety rule: Only call recordDocument() after a valid document is created and generated. If an unsupported type or invalid input throws an exception, recordDocument() is never reached, so failed attempts do not increment the count.

2. Document Creation & Elimination of Conditionals (Factory Method)
Problem in existing code: DocumentGenerator.generate(String type) uses if / else if checks on string literals to decide what to produce. Adding a new type (such as "HTML" or "CSV") requires modifying DocumentGenerator.

Design choice:

Define a Document interface with String generate().

Implement PdfDocument, WordDocument, and TextDocument, each returning its exact required string ("Generating PDF document", "Generating Word document", "Generating Text document").

Define an abstract creator DocumentFactory (Factory Method) with public abstract Document createDocument(); and a concrete template method public final String generateDocument() that calls createDocument(), invokes document.generate(), increments DocumentRegistry.getInstance().recordDocument(), and returns the generated string.

Provide PdfDocumentFactory, WordDocumentFactory, and TextDocumentFactory.

Why final on generateDocument()? Making generateDocument() final enforces the invariant that every successful generation through any factory increments the shared DocumentRegistry once, while subclasses only focus on createDocument().

Refactored Implementation
DocumentRegistry.java (Singleton)
Java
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
Document.java and Concrete Document Types
Java
package org.howard.edu.lsp.finalexam.question2;

public interface Document {
    String generate();
}
Java
package org.howard.edu.lsp.finalexam.question2;

public class PdfDocument implements Document {
    @Override
    public String generate() {
        return "Generating PDF document";
    }
}
Java
package org.howard.edu.lsp.finalexam.question2;

public class WordDocument implements Document {
    @Override
    public String generate() {
        return "Generating Word document";
    }
}
Java
package org.howard.edu.lsp.finalexam.question2;

public class TextDocument implements Document {
    @Override
    public String generate() {
        return "Generating Text document";
    }
}
DocumentFactory.java and Concrete Factories (Factory Method)
Java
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
Java
package org.howard.edu.lsp.finalexam.question2;

public class PdfDocumentFactory extends DocumentFactory {
    @Override
    public Document createDocument() {
        return new PdfDocument();
    }
}
Java
package org.howard.edu.lsp.finalexam.question2;

public class WordDocumentFactory extends DocumentFactory {
    @Override
    public Document createDocument() {
        return new WordDocument();
    }
}
Java
package org.howard.edu.lsp.finalexam.question2;

public class TextDocumentFactory extends DocumentFactory {
    @Override
    public Document createDocument() {
        return new TextDocument();
    }
}
Optional Facade / Generator Wrapper (DocumentGenerator.java)
If a grader or test suite still instantiates DocumentGenerator and calls generate(...) or getDocumentCount(), you can keep a lightweight DocumentGenerator that delegates to a DocumentFactory without using if/else chains—for instance, by mapping keys to Supplier<DocumentFactory> or accepting a DocumentFactory in its constructor:

Java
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
Example Client Usage & Output
Java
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
Output:

Plaintext
Generating PDF document
Generating Word document
Generating Text document
Generator 1 count: 3
Generator 2 count: 3
Extending With a New Document Type (e.g., HTML)
To add HTML support without touching existing document or factory classes:

Create HtmlDocument implements Document returning "Generating HTML document".

Create HtmlDocumentFactory extends DocumentFactory returning new HtmlDocument() from createDocument().

Call new HtmlDocumentFactory().generateDocument(), which automatically increments DocumentRegistry.getInstance().

ME: Can you help me with JUnit implementation? Explanations for decision too.: [Part B Context and Given Code]

GEMINI: Here is the completed DocumentGeneratorTest.java using JUnit 5 along with the reasoning behind each test decision.

Java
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
Design Decisions & Explanations
1. Testing Through Concrete Factories (PdfDocumentFactory, WordDocumentFactory, TextDocumentFactory)
Decision: Each format test (testPDFGeneration, testWordGeneration, testTextGeneration) instantiates its corresponding concrete DocumentFactory and calls generateDocument().

Why: This directly exercises the polymorphic Factory Method design without relying on string-based type lookups. Even if JUnit runs tests in arbitrary order, each test produces its exact expected output string independently.

2. Verifying Singleton Identity with assertSame
Decision: testSharedRegistryIdentity calls DocumentRegistry.getInstance() twice and uses assertNotNull plus the supplied assertSame(registry1, registry2).

Why: assertSame checks reference equality (registry1 == registry2), proving both calls point to the exact same object in memory rather than two distinct instances with equal state.

3. Handling Shared Singleton State Safely (initialCount vs. finalCount)
Decision: Because DocumentRegistry is a process-wide Singleton, prior tests (testPDFGeneration, testWordGeneration, testTextGeneration) have already incremented documentCount before testApplicationWideDocumentCount runs. Instead of resetting global state or assuming 0, testApplicationWideDocumentCount captures int initialCount = registry.getDocumentCount(), generates three documents across three distinct factory instances, captures int finalCount = registry.getDocumentCount(), and verifies finalCount - initialCount == 3.

Why: Avoiding assumptions about initial count keeps the test resilient regardless of test execution order or whether other tests ran first. Adding assertions comparing pdfFactory.getDocumentCount() and textFactory.getDocumentCount() against finalCount further confirms that all creators observe the same shared total.

4. Preserving Test Signatures and Supplied Assertions
Decision: All five method names, @Test annotations, and original assertion statements remain intact, with placeholders replaced by real expressions rather than hardcoded values.

ME: What makes the singleton and factory methods an improvement from the original implementation?

GEMINI: Pairing the Singleton pattern and the Factory Method pattern improves on the original code by separating object creation from usage, enforcing a single shared state across the application, and aligning the code with core object-oriented design principles.

1. Eliminates Conditional Branching and Improves Extensibility (Open/Closed Principle)
Original code: DocumentGenerator.generate(String type) relies on if / else if branches checking string literals ("PDF", "WORD", "TEXT"). Adding a new format requires opening DocumentGenerator and adding another branch, which increases the risk of breaking existing behavior and couples generation logic to string names.

With Factory Method: Each document type has its own Document implementation and its own DocumentFactory subclass (createDocument()). Adding a new format means creating new classes rather than modifying existing generation code, while DocumentGenerator (or client code working against DocumentFactory) stays closed to modification for existing types.

2. Enforces a Single Shared Registry and Prevents Accidental Duplicates
Original code: Each DocumentGenerator creates its own new DocumentRegistry(). When two generators run, the application tracks fragmented counts (2 and 1) instead of one true application-wide total (3), and nothing stops callers from instantiating extra DocumentRegistry objects.

With Singleton: DocumentRegistry restricts its constructor to private and exposes getInstance(). Every generator or factory reads and updates the exact same registry instance, guaranteeing consistent application-wide counts regardless of how many generators exist.

3. Centralizes Counting Invariants and Failure Safety
Original code: Counting is embedded directly inside DocumentGenerator.generate(String type) alongside format selection and string construction.

With Factory Method + Singleton: The shared template flow in DocumentFactory.generateDocument() coordinates creating the document, generating its output, and calling DocumentRegistry.getInstance().recordDocument() only after generation succeeds. If an error or exception occurs before completion, the registry count is not incremented.

4. Encourages Polymorphism and Clearer Separation of Concerns
Original code: One class handles format selection, output string creation, and registry tracking all in one method.

With Factory Method + Singleton: Responsibilities are clearly divided:

Concrete Document classes define what output each document format produces.

Concrete DocumentFactory subclasses define which Document object to instantiate.

DocumentFactory.generateDocument() defines how generation and recording are sequenced.

DocumentRegistry manages shared count state in one controlled place.

Practical Trade-Offs to Keep in Mind
While these patterns solve the specific coupling and shared-state issues here, they also introduce trade-offs worth noting:

More classes/files: Replacing a single if/else block with interfaces, concrete documents, and concrete factories adds structural boilerplate for small sets of types.

Global state testing considerations: Because a Singleton holds shared state across the JVM, tests must account for cumulative state (as in testApplicationWideDocumentCount comparing finalCount - initialCount) unless a controlled reset mechanism exists for testing.

ME: If we were to introduce two more document formats, what changes would need to be made to the refactored implementation? What elements would change?

GEMINI: If you introduce two more document formats (for example, HTML and CSV), you make additive changes for the new types rather than rewriting existing document or factory logic—with one caveat depending on whether you also kept the string-based DocumentGenerator.generate(String type) lookup.

1. New Elements You Add (Additive Changes)
For each new format (say Html and Csv), you add two new classes:

Concrete Document classes: HtmlDocument and CsvDocument implementing Document and returning their respective strings (e.g., "Generating HTML document" and "Generating CSV document").

Concrete DocumentFactory subclasses: HtmlDocumentFactory and CsvDocumentFactory extending DocumentFactory and implementing createDocument() to return new HtmlDocument() or new CsvDocument().

New unit tests: Test cases in DocumentGeneratorTest (or a new test class) verifying generation output and shared registry count increments for the new formats.

2. What Does NOT Need to Change
Document interface: Remains unchanged (String generate()).

Existing concrete documents & factories: PdfDocument, WordDocument, TextDocument, PdfDocumentFactory, WordDocumentFactory, and TextDocumentFactory are untouched.

Abstract DocumentFactory: generateDocument() and getDocumentCount() already handle instantiation, registry recording, and count retrieval for any DocumentFactory subclass.

DocumentRegistry: Already a singleton tracking application-wide counts; it automatically records successful generations from HtmlDocumentFactory and CsvDocumentFactory without modification.

3. Conditional / Optional Change: String-Based Lookup in DocumentGenerator
In the earlier refactored design, DocumentFactory subclasses work directly without any lookup table. However, if you also kept the convenience method DocumentGenerator.generate(String type) backed by a FACTORIES map:

You would add "HTML" and "CSV" entries to FACTORIES (or register them if using a registry/map lookup).

If callers instantiate HtmlDocumentFactory and CsvDocumentFactory directly (the pure Factory Method path), even DocumentGenerator does not need changes.