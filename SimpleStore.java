import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

class SimpleStore {
    // Load members from CSV (type,id,first,last,performance,baseFee,active)
    public static ArrayList<Member> load(String path) throws IOException {
        ArrayList<Member> list = new ArrayList<>();
        File f = new File(path);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                if (header && line.toLowerCase().startsWith("type,")) { header = false; continue; }
                header = false;

                String[] p = line.split(",", -1);
                if (p.length < 7) continue;

                String type = p[0].trim();
                int id = Integer.parseInt(p[1].trim());
                String fn = p[2].trim();
                String ln = p[3].trim();
                int perf = Integer.parseInt(p[4].trim());
                double base = Double.parseDouble(p[5].trim());
                boolean active = Boolean.parseBoolean(p[6].trim());

                Member m = "PT".equals(type)
                        ? new PTMember(id, fn, ln, perf, base, active)
                        : new RegularMember(id, fn, ln, perf, base, active);
                list.add(m);
            }
        }
        return list;
    }

    // Save members to CSV (overwrites)
    public static void save(List<Member> list, String path) throws IOException {
        File out = new File(path);
        File parent = out.getParentFile();
        if (parent != null) parent.mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(out, false), StandardCharsets.UTF_8))) {
            bw.write("type,id,firstName,lastName,performance,baseFee,active");
            bw.newLine();
            for (Member m : list) {
                bw.write(m.toCsv());
                bw.newLine();
            }
        }
    }

    // Save query results
    public static void saveQueryResults(List<Member> list, String path) throws IOException {
        File out = new File(path);
        File parent = out.getParentFile();
        if (parent != null) parent.mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(out, false), StandardCharsets.UTF_8))) {
            for (Member m : list) {
                bw.write(m.toString());
                bw.newLine();
            }
        }
    }
}
