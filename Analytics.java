import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

/** Generates Analytics report */
class Analytics {

    public static String summary(List<Member> list, int topN) {
        if (list == null || list.isEmpty()) return "(No members)";

        long active = list.stream().filter(Member::isActive).count();
        long inactive = list.size() - active;

        double avgPerf = list.stream().mapToInt(Member::getPerformance).average().orElse(0.0);
        double avgFee  = list.stream().mapToDouble(Member::calculateMonthlyFee).average().orElse(0.0);

        List<Member> top = list.stream()
                .sorted(Comparator.comparingInt(Member::getPerformance).reversed())
                .limit(Math.max(1, topN))
                .toList();

        StringBuilder sb = new StringBuilder();
        sb.append("=== Member Analytics Summary ===\n");
        sb.append("Total members: ").append(list.size()).append('\n');
        sb.append("Active: ").append(active).append(" | Inactive: ").append(inactive).append('\n');
        sb.append(String.format("Average Performance: %.2f%n", avgPerf));
        sb.append(String.format("Average Monthly Fee: $%.2f%n", avgFee));
        sb.append("\nTop ").append(Math.max(1, topN)).append(" Performers:\n");
        for (Member m : top) {
            sb.append(String.format(" - #%d %s | Perf %d | Fee $%.2f%n",
                    m.getId(), m.fullName(), m.getPerformance(), m.calculateMonthlyFee()));
        }
        return sb.toString();
    }

    public static void saveSummary(List<Member> list, int topN, String path) throws IOException {
        String s = summary(list, topN);
        File out = new File(path);
        File parent = out.getParentFile();
        if (parent != null) parent.mkdirs();
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(out, false), StandardCharsets.UTF_8))) {
            bw.write(s);
        }
    }
}
