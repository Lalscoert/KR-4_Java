import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class BatchProcessor {
    private final int poolSize;
    private final DocumentProcessor processor;

    public BatchProcessor(int poolSize, DocumentProcessor processor) {
        if (poolSize < 1 || poolSize > 8) {
            throw new IllegalArgumentException("Pool size must be 1..8");
        }
        if (processor == null) {
            throw new IllegalArgumentException("Missing processor");
        }
        this.poolSize = poolSize;
        this.processor = processor;
    }

    public BatchResult processAll(List<Document> documents) throws InterruptedException {
        List<Callable<ProcessingResult>> tasks = createTasks(documents);
        BatchResult result = new BatchResult();
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        try {
            List<Future<ProcessingResult>> futures = new ArrayList<>();
            // сначала отправляем все задачи, затем собираем результаты
            for (Callable<ProcessingResult> task : tasks) {
                futures.add(executor.submit(task));
            }
            for (int i = 0; i < futures.size(); i++) {
                try {
                    result.registerSuccess(futures.get(i).get());
                } catch (ExecutionException e) {
                    result.registerError(i + 1, describe(e.getCause()));
                }
            }
            return result;
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            throw e;
        } finally {
            executor.shutdown();
        }
    }

    public BatchResult processSequential(List<Document> documents) throws InterruptedException {
        List<Callable<ProcessingResult>> tasks = createTasks(documents);
        BatchResult result = new BatchResult();
        for (int i = 0; i < tasks.size(); i++) {
            try {
                result.registerSuccess(tasks.get(i).call());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw e;
            } catch (Exception e) {
                result.registerError(i + 1, describe(e));
            }
        }
        return result;
    }

    private List<Callable<ProcessingResult>> createTasks(List<Document> documents) {
        if (documents == null) {
            throw new IllegalArgumentException("Missing document list");
        }
        List<Callable<ProcessingResult>> tasks = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (Document document : documents) {
            // повтор определяется по порядку входного списка, а не потоков
            boolean duplicate = document != null && document.id() != null
                    && !seen.add(document.id());
            tasks.add(() -> {
                if (duplicate) {
                    throw new IllegalArgumentException("Duplicate document ID");
                }
                return processor.process(document);
            });
        }
        return tasks;
    }

    private String describe(Throwable error) {
        return error.getMessage() == null
                ? error.getClass().getSimpleName() : error.getMessage();
    }
}
