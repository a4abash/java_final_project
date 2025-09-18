// Inhereting parent class from member.java
class RegularMember extends Member {
    public RegularMember(int id, String fn, String ln, int perf, double base, boolean active) {
        super(id, fn, ln, perf, base, active);
    }

    @Override
    public String getType() {
        return "REGULAR";
    }

    @Override
    public double calculateMonthlyFee() {
        // 10% discount if performance >= 80
        return (getPerformance() >= 80) ? getBaseFee() * 0.9 : getBaseFee();
    }
}
