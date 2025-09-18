// Parent class which is further used by child class
abstract class Member {
    private final int id;           // encapsulation
    private String firstName;
    private String lastName;
    private int performance;       
    private double baseFee;
    private boolean active;

    public Member(int id, String fn, String ln, int performance, double baseFee, boolean active) {
        this.id = id;
        this.firstName = fn;
        this.lastName = ln;
        this.performance = performance;
        this.baseFee = baseFee;
        this.active = active;
    }

    // getters
    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public int getPerformance() { return performance; }
    public double getBaseFee() { return baseFee; }
    public boolean isActive() { return active; }

    // setters
    public void setFirstName(String v) { firstName = v; }
    public void setLastName(String v) { lastName = v; }
    public void setPerformance(int v) { performance = v; }
    public void setBaseFee(double v) { baseFee = v; }
    public void setActive(boolean v) { active = v; }

    public String fullName() { return firstName + " " + lastName; }

    // polymorphism: subclasses calculate fees differently
    public abstract double calculateMonthlyFee();
    public abstract String getType();

    // CSV serialization
    public String toCsv() {
        return String.join(",",
            getType(),
            String.valueOf(id),
            firstName.replace(",", " "),
            lastName.replace(",", " "),
            String.valueOf(performance),
            String.valueOf(baseFee),
            String.valueOf(active)
        );
    }

    @Override
    public String toString() {
        return "[" + getType() + "] #" + id + " " + fullName() +
               " | Perf " + performance +
               " | Base $" + baseFee +
               " | Active " + active +
               " | Fee $" + String.format("%.2f", calculateMonthlyFee());
    }
}
