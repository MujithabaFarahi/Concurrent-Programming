import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

public class Consultant implements Runnable {
    private final String name;
    private final String specialty;
    private final String shiftType;
    private final PatientQueue patientQueue;
    private final AtomicBoolean shiftActive;
    private final Random random;
    private int patientsServed;

    public Consultant(String name, String specialty, String shiftType,
            PatientQueue patientQueue, AtomicBoolean shiftActive) {
        this.name = name;
        this.specialty = specialty;
        this.shiftType = shiftType;
        this.patientQueue = patientQueue;
        this.shiftActive = shiftActive;
        this.random = new Random();
        this.patientsServed = 0;
    }

    @Override
    public void run() {
        System.out.println("[CONSULTANT] " + name + " (" + specialty + ") started " + shiftType + " shift.");
        while (shiftActive.get()) {
            try {
                // Poll with timeout so the consultant can notice shift end without busy-waiting.
                Patient patient = patientQueue.pollPatient(1000);
                if (patient == null) {
                    continue;
                }

                System.out.println("[TREATING] " + name + " treating " + patient);
                int treatmentTime = 1000 + random.nextInt(2000);
                Thread.sleep(treatmentTime);

                patientsServed++;
                System.out.println("[DONE] " + name + " finished " + patient + ". Served: " + patientsServed);
            } catch (InterruptedException e) {
                if (!shiftActive.get()) {
                    break;
                }
            }
        }
        System.out.println("[CONSULTANT] " + name + " ended shift. Served: " + patientsServed);
    }

    public int getPatientsServed() {
        return patientsServed;
    }
}
