import java.util.concurrent.atomic.AtomicBoolean;

public class ShiftManager {
    private final PatientQueue pediatricQueue;
    private final PatientQueue surgeryQueue;
    private final PatientQueue cardiologyQueue;
    private final long shiftDurationMs;

    public ShiftManager(PatientQueue pediatricQueue, PatientQueue surgeryQueue,
            PatientQueue cardiologyQueue, long shiftDurationMs) {
        this.pediatricQueue = pediatricQueue;
        this.surgeryQueue = surgeryQueue;
        this.cardiologyQueue = cardiologyQueue;
        this.shiftDurationMs = shiftDurationMs;
    }

    public void runShifts(int totalShifts) throws InterruptedException {
        for (int i = 1; i <= totalShifts; i++) {
            String shiftType = (i % 2 == 1) ? "Day" : "Night";
            System.out.println("\n[SHIFT] START " + shiftType + " shift #" + i);

            // Shared flag lets all consultants stop cleanly at shift end.
            AtomicBoolean shiftActive = new AtomicBoolean(true);

            // One consultant per speciality; queues persist across shifts.
            Thread pediatrician = new Thread(new Consultant(
                    "Dr.Paed-" + i, "Paediatric", shiftType, pediatricQueue, shiftActive));
            Thread surgeon = new Thread(new Consultant(
                    "Dr.Surg-" + i, "Surgery", shiftType, surgeryQueue, shiftActive));
            Thread cardiologist = new Thread(new Consultant(
                    "Dr.Card-" + i, "Cardiology", shiftType, cardiologyQueue, shiftActive));

            pediatrician.start();
            surgeon.start();
            cardiologist.start();

            Thread.sleep(shiftDurationMs);
            System.out.println("[SHIFT] END " + shiftType + " shift #" + i);
            shiftActive.set(false);

            // Wait for all consultants to finish current work before next shift starts.
            pediatrician.join();
            surgeon.join();
            cardiologist.join();
        }
    }
}
