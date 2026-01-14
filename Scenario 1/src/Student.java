public class Student {
    private final int studentId;
    private final String name;
    private final java.util.Random random; // Per-student RNG for timing and success.

    public Student(int studentId) {
        // Default name format for a student id.
        this(studentId, "Student-" + studentId);
    }

    public Student(int studentId, String name) {
        this.studentId = studentId;
        this.name = name;
        this.random = new java.util.Random();
    }

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public boolean submitExam(String assessmentName) {
        // Simulate starting the submission.
        System.out.println(name + " submitting " + assessmentName + "...");
        try {
            // Simulate variable upload and processing time.
            Thread.sleep(500L + random.nextInt(500));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }

        // Random success/failure (95% success rate).
        int score = random.nextInt(100);
        return score > 4;
    }
}
