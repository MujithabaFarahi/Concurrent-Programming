public class Patient {
    private final int id;
    private final String specialty;
    private final long arrivalTimeMs;

    public Patient(int id, String specialty) {
        this.id = id;
        this.specialty = specialty;
        this.arrivalTimeMs = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public String getSpecialty() {
        return specialty;
    }

    public long getArrivalTimeMs() {
        return arrivalTimeMs;
    }

    @Override
    public String toString() {
        return "Patient-" + id + " (" + specialty + ")";
    }
}
