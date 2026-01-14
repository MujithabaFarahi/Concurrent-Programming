public class Main {
    public static void main(String[] args) throws InterruptedException {
        int numberOfShifts = 2;
        // Time scale: 12,000 ms represents a 12-hour shift in the simulation.
        long shiftDurationMs = 12000;

        PatientQueue pediatricQueue = new PatientQueue("Paediatric");
        PatientQueue surgeryQueue = new PatientQueue("Surgery");
        PatientQueue cardiologyQueue = new PatientQueue("Cardiology");

        // Producer thread keeps arrivals flowing while consultants work.
        PatientArrival arrival = new PatientArrival(pediatricQueue, surgeryQueue, cardiologyQueue);
        Thread arrivalThread = new Thread(arrival, "PatientArrival");
        arrivalThread.start();

        ShiftManager shiftManager = new ShiftManager(
                pediatricQueue, surgeryQueue, cardiologyQueue, shiftDurationMs);
        shiftManager.runShifts(numberOfShifts);

        // Stop arrivals after all shifts complete, then wait for clean shutdown.
        arrival.stop();
        arrivalThread.interrupt();
        arrivalThread.join();

        System.out.println("\n[SUMMARY] Remaining in queues:");
        System.out.println("Paediatric: " + pediatricQueue.getSize());
        System.out.println("Surgery: " + surgeryQueue.getSize());
        System.out.println("Cardiology: " + cardiologyQueue.getSize());
    }
}
