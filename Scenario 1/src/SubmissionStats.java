import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class SubmissionStats {
    private final AtomicInteger successful = new AtomicInteger(); // Thread-safe success counter.
    private final AtomicInteger failed = new AtomicInteger(); // Thread-safe failure counter.
    private final AtomicLong startTimeMs = new AtomicLong(); // Start time in milliseconds.
    private final AtomicLong endTimeMs = new AtomicLong(); // End time in milliseconds.

    public void recordSuccess() {
        // Atomic increment for concurrent updates.
        successful.incrementAndGet();
    }

    public void recordFailure() {
        // Atomic increment for concurrent updates.
        failed.incrementAndGet();
    }

    public void markStart() {
        // Capture start time once at the beginning of processing.
        startTimeMs.set(System.currentTimeMillis());
    }

    public void markEnd() {
        // Capture end time once all submissions complete.
        endTimeMs.set(System.currentTimeMillis());
    }

    public int getTotalStudents() {
        // Total processed = successes + failures.
        return successful.get() + failed.get();
    }

    public double getSuccessRate() {
        int total = getTotalStudents();
        return total == 0 ? 0.0 : (successful.get() * 100.0) / total;
    }

    public long getTotalTimeMs() {
        long end = endTimeMs.get();
        long start = startTimeMs.get();
        // Guard against timing not yet set.
        return Math.max(0L, end - start);
    }

    public double getThroughputPerSecond(long totalTimeMs) {
        double totalSeconds = totalTimeMs / 1000.0;
        // Avoid division by zero when timing is not captured.
        return totalSeconds <= 0.0 ? 0.0 : getTotalStudents() / totalSeconds;
    }

    public void printResults(String method, long totalTimeMs) {
        int total = getTotalStudents();
        double successRate = total == 0 ? 0.0 : (successful.get() * 100.0) / total;
        double totalTimeSeconds = totalTimeMs / 1000.0;
        double throughput = getThroughputPerSecond(totalTimeMs);

        System.out.println("=== " + method + " Results ===");
        System.out.printf("Total time (s): %.2f%n", totalTimeSeconds);
        System.out.println("Total students: " + total);
        System.out.println("Successful submissions: " + successful.get());
        System.out.println("Failed submissions: " + failed.get());
        System.out.printf("Success rate: %.2f%%%n", successRate);
        System.out.printf("Throughput (subs/s): %.2f%n", throughput);
    }
}
