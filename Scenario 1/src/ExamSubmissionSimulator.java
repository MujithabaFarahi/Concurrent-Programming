public class ExamSubmissionSimulator {
    public static void main(String[] args) {
        // Scenario parameters for testing.
        int numberOfStudents = 5000;
        // Use CPU count as a sensible default for concurrency.
        int poolSize = Math.max(2, Runtime.getRuntime().availableProcessors());
        String assessmentName = "Exam-1";

        // Run the new submission system and time the run.
        NewSubmissionSystem system = new NewSubmissionSystem(numberOfStudents, poolSize);
        long start = System.currentTimeMillis();
        system.processSubmissions(assessmentName);
        long end = System.currentTimeMillis();
        // Print aggregated statistics.
        system.getStats().printResults("New Submission System", end - start);
    }
}
