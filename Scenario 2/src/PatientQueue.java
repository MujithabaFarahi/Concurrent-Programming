import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class PatientQueue {
    private final String specialty;
    private final BlockingQueue<Patient> queue;

    public PatientQueue(String specialty) {
        this.specialty = specialty;
        this.queue = new LinkedBlockingQueue<Patient>();
    }

    public void addPatient(Patient patient) throws InterruptedException {
        // Thread-safe handoff between producer and consumers.
        queue.put(patient);
        System.out.println("[QUEUE] " + patient + " added to " + specialty
                + " queue. Size: " + queue.size());
    }

    public Patient pollPatient(long timeoutMs) throws InterruptedException {
        // Blocking poll avoids busy-waiting and allows clean shift shutdown.
        return queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
    }

    public String getSpecialty() {
        return specialty;
    }

    public int getSize() {
        return queue.size();
    }
}
