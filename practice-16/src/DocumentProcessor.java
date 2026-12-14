public final class DocumentProcessor {
    private final long delayMillis;

    public DocumentProcessor(long delayMillis) {
        if (delayMillis < 0) {
            throw new IllegalArgumentException("Negative delay");
        }
        this.delayMillis = delayMillis;
    }

    public ProcessingResult process(Document document) throws InterruptedException {
        if (document == null) {
            throw new IllegalArgumentException("Missing document");
        }
        if (document.id() == null || !document.id().matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid document ID");
        }
        if (document.content() == null || document.content().isBlank()) {
            throw new IllegalArgumentException("Empty content");
        }
        // имитация длительной обработки
        Thread.sleep(delayMillis);
        return new ProcessingResult(document.id(), document.content().length());
    }
}
