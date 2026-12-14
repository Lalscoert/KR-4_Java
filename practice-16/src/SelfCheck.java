import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class SelfCheck {
    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        DocumentProcessor worker = new DocumentProcessor(0);
        BatchProcessor batch = new BatchProcessor(4, worker);
        expectIllegal("pool 0", () -> new BatchProcessor(0, worker));
        expectIllegal("pool 9", () -> new BatchProcessor(9, worker));
        expectIllegal("missing processor", () -> new BatchProcessor(4, null));
        expectIllegal("negative delay", () -> new DocumentProcessor(-1));
        expectIllegal("null list", () -> batch.processAll(null));
        check("pool 1", new BatchProcessor(1, worker).processAll(List.of(new Document("a", "x"))).getSuccessCount() == 1);
        check("pool 8", new BatchProcessor(8, worker).processAll(List.of(new Document("a", "x"))).getSuccessCount() == 1);
        BatchResult empty = batch.processAll(List.of());
        check("empty list", empty.getSuccessCount() == 0 && empty.getErrorCount() == 0);
        check("length 19", batch.processAll(List.of(new Document("a", "x".repeat(19)))).getLongDocumentCount() == 0);
        check("length 20", batch.processAll(List.of(new Document("a", "x".repeat(20)))).getLongDocumentCount() == 1);
        check("length 21", batch.processAll(List.of(new Document("a", "x".repeat(21)))).getLongDocumentCount() == 1);
        check("empty content", batch.processAll(List.of(new Document("a", ""))).getErrorCount() == 1);
        check("blank content", batch.processAll(List.of(new Document("a", "   "))).getErrorCount() == 1);
        check("null content", batch.processAll(List.of(new Document("a", null))).getErrorCount() == 1);
        check("null document", batch.processAll(Arrays.asList((Document) null)).getErrorCount() == 1);
        check("null id", batch.processAll(List.of(new Document(null, "x"))).getErrorCount() == 1);
        check("invalid id", batch.processAll(List.of(new Document("bad id!", "x"))).getErrorCount() == 1);
        check("empty id", batch.processAll(List.of(new Document("", "x"))).getErrorCount() == 1);
        List<Document> mixed = List.of(new Document("a", "x".repeat(20)), new Document("b", ""),
                new Document("a", "duplicate"), new Document("c", "ok"));
        BatchResult r = batch.processAll(mixed);
        check("success after failure", r.getSuccessCount() == 2);
        check("separate errors", r.getErrorCount() == 2 && r.getErrors().containsKey(2) && r.getErrors().containsKey(3));
        check("duplicate rule", "Duplicate document ID".equals(r.getErrors().get(3)));
        check("failed documents excluded from aggregate", r.getLongDocumentCount() == 1);
        BatchResult seq = batch.processSequential(mixed);
        check("sequential equals parallel", seq.getSuccessCount() == r.getSuccessCount()
                && seq.getLongDocumentCount() == r.getLongDocumentCount() && seq.getErrors().equals(r.getErrors()));
        check("repeated batch", batch.processAll(mixed).getErrors().equals(r.getErrors()));
        List<Document> many = new ArrayList<>();
        for (int i = 0; i < 1000; i++) many.add(new Document("doc" + i, "x".repeat(20)));
        BatchResult large = batch.processAll(many);
        check("large batch", large.getSuccessCount() == 1000 && large.getLongDocumentCount() == 1000 && large.getErrorCount() == 0);
        BatchResult shared = new BatchResult();
        var executor = Executors.newFixedThreadPool(8);
        try {
            for (int i = 0; i < 1000; i++) {
                final int position = i + 1;
                executor.submit(() -> {
                    shared.registerSuccess(new ProcessingResult("x", 20));
                    shared.registerError(position, "test");
                });
            }
        } finally {
            executor.shutdown();
        }
        boolean stopped = executor.awaitTermination(10, TimeUnit.SECONDS);
        if (!stopped) executor.shutdownNow();
        check("concurrent counters", stopped && shared.getSuccessCount() == 1000 && shared.getLongDocumentCount() == 1000);
        check("concurrent error map", stopped && shared.getErrorCount() == 1000);
        System.out.println("\n=== RESULTS ===");
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Total: " + (passed + failed));
        if (failed != 0) throw new AssertionError("Checks failed");
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void expectIllegal(String name, CheckedAction action) throws Exception {
        try {
            action.run();
            check(name, false);
        } catch (IllegalArgumentException e) {
            check(name, true);
        }
    }

    @FunctionalInterface
    private interface CheckedAction {
        void run() throws Exception;
    }
}
