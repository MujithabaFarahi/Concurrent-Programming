import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class NewSubmissionSystem {
    private final int numberOfStudents;
    private final int poolSize;
    private final SubmissionStats stats;
    private final ExecutorService executor;

    public NewSubmissionSystem(int numberOfStudents, int poolSize) {
        this.numberOfStudents = numberOfStudents;
        this.poolSize = poolSize;
        this.stats = new SubmissionStats();
        // Use the configured pool size so the field is meaningful.
        this.executor = Executors.newFixedThreadPool(this.poolSize);
    }

    public SubmissionStats getStats() {
        // Expose stats to the caller for reporting.
        return stats;
    }

    public void processSubmissions(String assessmentName) {
        // Record overall start time.
        stats.markStart();

        List<Future<?>> futures = new ArrayList<>(numberOfStudents);
        for (int i = 1; i <= numberOfStudents; i++) {
            Student student = new Student(i);
            Future<?> future = executor.submit(() -> {
                try {
                    // Execute the submission and record the outcome.
                    boolean ok = student.submitExam(assessmentName);
                    if (ok) {
                        stats.recordSuccess();
                        System.out.println(student.getName() + " submission success.");
                    } else {
                        stats.recordFailure();
                        System.out.println(student.getName() + " submission failed.");
                    }
                } catch (Exception e) {
                    stats.recordFailure();
                    System.out.println(student.getName() + " submission error: " + e.getMessage());
                }
            });
            // Track the Future so we can wait for completion.
            futures.add(future);
        }

        for (Future<?> future : futures) {
            try {
                // Block until each submission completes.
                future.get();
            } catch (InterruptedException e) {
                // Preserve interrupt status and continue shutting down.
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                stats.recordFailure();
                System.out.println("Submission task error: " + e.getMessage());
            }
        }

        // Stop accepting new tasks and capture end time.
        executor.shutdown();
        stats.markEnd();
    }
}
