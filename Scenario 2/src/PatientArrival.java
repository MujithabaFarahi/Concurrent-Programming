import java.util.Random;

public class PatientArrival implements Runnable {
    private final PatientQueue pediatricQueue;
    private final PatientQueue surgeryQueue;
    private final PatientQueue cardiologyQueue;
    private final Random random;
    private volatile boolean running;
    private int nextId;

    private final String[] specialties = { "Paediatric", "Surgery", "Cardiology" };

    public PatientArrival(PatientQueue pediatricQueue, PatientQueue surgeryQueue,
            PatientQueue cardiologyQueue) {
        this.pediatricQueue = pediatricQueue;
        this.surgeryQueue = surgeryQueue;
        this.cardiologyQueue = cardiologyQueue;
        this.random = new Random();
        this.running = true;
        this.nextId = 1;
    }

    @Override
    public void run() {
        System.out.println("[ARRIVAL] Patient arrival started.");
        while (running) {
            try {
                // Producer: generate patients continuously at random intervals.
                String specialty = specialties[random.nextInt(specialties.length)];
                Patient patient = new Patient(nextId++, specialty);

                if ("Paediatric".equals(specialty)) {
                    pediatricQueue.addPatient(patient);
                } else if ("Surgery".equals(specialty)) {
                    surgeryQueue.addPatient(patient);
                } else {
                    cardiologyQueue.addPatient(patient);
                }

                int delay = 500 + random.nextInt(1000);
                Thread.sleep(delay);
            } catch (InterruptedException e) {
                if (!running) {
                    break;
                }
            }
        }
        System.out.println("[ARRIVAL] Patient arrival stopped.");
    }

    public void stop() {
        running = false;
    }
}
