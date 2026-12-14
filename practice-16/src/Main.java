import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Pool size (1..8): ");
            int poolSize = Integer.parseInt(scanner.nextLine().trim());
            BatchProcessor processor = new BatchProcessor(poolSize, new DocumentProcessor(150));
            System.out.print("Document count (0 = demo): ");
            int count = Integer.parseInt(scanner.nextLine().trim());
            if (count < 0) {
                throw new IllegalArgumentException("Negative document count");
            }
            List<Document> documents = new ArrayList<>();
            if (count == 0) {
                documents.addAll(List.of(
                        new Document("doc1", "Short text"),
                        new Document("doc2", "This document is long enough"),
                        new Document("doc3", ""),
                        new Document("doc4", "Another valid document"),
                        new Document("doc5", "Text"),
                        new Document("doc6", "12345678901234567890"),
                        new Document("doc7", "Content"),
                        new Document("doc1", "Duplicate")));
            } else {
                for (int i = 0; i < count; i++) {
                    System.out.print("ID #" + (i + 1) + ": ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Content: ");
                    documents.add(new Document(id, scanner.nextLine()));
                }
            }
            long start = System.nanoTime();
            BatchResult sequential = processor.processSequential(documents);
            long sequentialMs = (System.nanoTime() - start) / 1_000_000;
            start = System.nanoTime();
            BatchResult parallel = processor.processAll(documents);
            long parallelMs = (System.nanoTime() - start) / 1_000_000;
            print("Sequential", sequential, sequentialMs);
            print("Parallel", parallel, parallelMs);
            boolean same = sequential.getSuccessCount() == parallel.getSuccessCount()
                    && sequential.getLongDocumentCount() == parallel.getLongDocumentCount()
                    && sequential.getErrors().equals(parallel.getErrors());
            System.out.println("Results match: " + same);
        } catch (IllegalArgumentException | java.util.NoSuchElementException e) {
            System.out.println("Input error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Processing interrupted");
        }
    }

    private static void print(String mode, BatchResult result, long elapsedMs) {
        System.out.println("\n=== " + mode + " ===");
        System.out.println("Success: " + result.getSuccessCount());
        System.out.println("Errors: " + result.getErrorCount());
        System.out.println("Long documents: " + result.getLongDocumentCount());
        result.getErrors().forEach((position, error) ->
                System.out.println("Document #" + position + ": " + error));
        System.out.println("Time: " + elapsedMs + " ms");
    }
}
