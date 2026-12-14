import java.util.Map;
import java.util.TreeMap;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class BatchResult {
    private static final int LONG_DOCUMENT_LENGTH = 20;
    private final AtomicInteger successCount = new AtomicInteger();
    private final AtomicInteger longDocumentCount = new AtomicInteger();
    private final ConcurrentMap<Integer, String> errors = new ConcurrentHashMap<>();

    public void registerSuccess(ProcessingResult result) {
        successCount.incrementAndGet();
        if (result.length() >= LONG_DOCUMENT_LENGTH) {
            longDocumentCount.incrementAndGet();
        }
    }

    public void registerError(int position, String error) {
        errors.put(position, error);
    }

    public int getSuccessCount() {
        return successCount.get();
    }

    public int getLongDocumentCount() {
        return longDocumentCount.get();
    }

    public int getErrorCount() {
        return errors.size();
    }

    public Map<Integer, String> getErrors() {
        return Collections.unmodifiableMap(new TreeMap<>(errors));
    }
}
