Part C:

For this implementation, two different design patterns were used, the singleton pattern and the factory method pattern. The singleton pattern was used on DocumentRegistry and it creates a new DocumentRegistry() for each generator instance, counting the generators separately instead of having them shared across the application. Using the factory method on DocumentGenerator defines a Document interface with String generate(), implements one of the document types (i.e. PdfDocument, WordDocument, or TextDocument), and returns the required string. Using these methods improves the original code by taking away conditional branching, preventing accidental duplicates, and creating a clearer separation of concerns. 

Part D:

If Howard University were to add HTML and CSV, two new concrete Document classes would need to be added, HtmlDocument and CsvDocument, to return the new strings. We would also have to extend DocumentFactory and add two DocumentFactory subclasses, HtmlDacoumentFactory and CsvDcoumentFactory, and implement createDocument() to return new HtmlDocument() or new CsvDocument(). Also, new test classes would have to be added to DocumentGeneratorTest. 