// Inhereting parent class from member
class PTMember extends Member {
    public PTMember(int id, String fn, String ln, int perf, double base, boolean active) {
        super(id, fn, ln, perf, base, active);
    }

    @Override
    public String getType() {
        return "PT";
    }

    @Override
    public double calculateMonthlyFee() {
        // 15% discount if performance >= 75, else +5% premium
        return (getPerformance() >= 75) ? getBaseFee() * 0.85 : getBaseFee() * 1.05;
    }
}
