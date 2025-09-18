import java.io.*;
import java.util.*;

//Main class
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ArrayList<Member> members = new ArrayList<>(); // array list collection
    private static final LinkedList<String> changeLog = new LinkedList<>();   // linked list collection
    private static final ArrayDeque<String> serviceQueue = new ArrayDeque<>(); // queue
    private static String currentFile = "data/member_data.csv";

    public static void main(String[] args) {
        // Mode selector: GUI or Text
        try {
            System.out.print("Choose mode: 1=Text (console), 2=GUI (Swing): ");
            String choice = sc.nextLine().trim();
            if ("2".equals(choice)) {
                try { members.addAll(SimpleStore.load(currentFile)); } catch (Exception ignored) {}
                new GymAppGUI(members).showUI();
                return;
            }
        } catch (Exception ignored) {}

        // Try loading initial file (ok if it fails)
        try {
            members.addAll(SimpleStore.load(currentFile));
            if (!members.isEmpty()) changeLog.add("Default file loaded: " + currentFile);
        } catch (Exception e) {
            System.out.println("File not found or unable to load (" + e.getMessage() + ")");
        }

        boolean running = true;
        while (running) {
            try {
                System.out.println("\n*** Welcome to Gym Member Management System ***");
                System.out.println("1. Copy data from file to memory");
                System.out.println("2. Add new member");
                System.out.println("3. Update existing member");
                System.out.println("4. Remove existing member");
                System.out.println("5. View / Query members");
                System.out.println("6. View change log & service queue");
                System.out.println("7. Sort members (by performance/name)");
                System.out.println("8. Fast search member by ID (binary search)");
                System.out.println("9. Generate analytics summary & save");
                System.out.println("0. Exit");
                System.out.print("Choice: ");
                int c = Integer.parseInt(sc.nextLine().trim());

                switch (c) {
                    case 1 -> copyfiles();
                    case 2 -> addmembers();
                    case 3 -> updatefile();
                    case 4 -> remove();
                    case 5 -> viewMembers();
                    case 6 -> viewLog();
                    case 7 -> sortMenu();
                    case 8 -> binarySearchMenu();
                    case 9 -> analyticsMenu();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid option.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
        System.out.println("Thank You! Goodbye.");
    }

    // --- Menu actions ---

    //copies data from files to memory
    private static void copyfiles() throws IOException {
        System.out.print("Enter path of CSV file: ");
        String path = sc.nextLine().trim();
        ArrayList<Member> loaded = SimpleStore.load(path);
        members.clear();
        members.addAll(loaded);
        currentFile = path;
        changeLog.add("Successfully Copied " + members.size() + " data from " + path);
        System.out.println("Successfully Copied " + members.size() + " data from " + path);
    }

    // add members to memory
    private static void addmembers() throws IOException {
        Member m = promptMember();

        // prevent duplicate IDs
        if (findById(m.getId()) != null) {
            System.out.println("Duplicate ID. Member not added.");
            return;
        }

        members.add(m);
        changeLog.add("Added #" + m.getId());
        serviceQueue.add("Welcome call -> member #" + m.getId());

        String out = askOutFile();
        SimpleStore.save(members, out);
        System.out.println("Added and saved to " + out);
    }

    //updates members from memory
    private static void updatefile() throws IOException {
        int id = readInt("Member ID to update: ");
        Member m = findById(id);
        if (m == null) { System.out.println("Not found."); return; }

        System.out.println("1) Update performance  2) Toggle active  3) Skip");
        int c = readInt("Choose: ");
        if (c == 1) {
            int perf = readPerf();
            m.setPerformance(perf);
            changeLog.add("Updated performance for #" + id + " to " + perf);
        } else if (c == 2) {
            boolean a = readBool("Set active (true/false): ");
            m.setActive(a);
            changeLog.add("Updated active for #" + id + " to " + a);
        } else {
            System.out.println("Skipped.");
        }

        String out = askOutFile();
        SimpleStore.save(members, out);
        System.out.println("Updated and saved to " + out);
    }

    //delete members from memory
    private static void remove() throws IOException {
        int id = readInt("Member ID to delete: ");
        Member m = findById(id);
        if (m == null) { System.out.println("Not found."); return; }

        String confirm = readStr("Confirm delete (yes/no): ");
        if (!confirm.equalsIgnoreCase("yes")) { System.out.println("Cancelled."); return; }

        members.remove(m);
        changeLog.add("Deleted #" + id);

        String out = askOutFile();
        SimpleStore.save(members, out);
        System.out.println("Deleted and saved to " + out);
    }

    //views existing members from memory
    private static void viewMembers() {
        System.out.println("Query: leave blank to skip a filter.");
        String idStr = readStr("ID: ");
        Integer id = idStr.isBlank() ? null : tryParseInt(idStr);

        String name = readStr("Name contains: ");
        String perfStr = readStr("Performance equals: ");
        Integer perf = perfStr.isBlank() ? null : tryParseInt(perfStr);

        List<Member> results = members.stream()
                .filter(m -> id == null || m.getId() == id)
                .filter(m -> name.isBlank() || m.fullName().toLowerCase().contains(name.toLowerCase()))
                .filter(m -> perf == null || m.getPerformance() == perf)
                .toList();

        if (results.isEmpty()) { System.out.println("(No results)"); return; }
        results.forEach(System.out::println);

        String save = readStr("Save results to file? Enter path (e.g., output/query_results.txt) or blank to skip: ");
        if (!save.isBlank()) {
            try {
                SimpleStore.saveQueryResults(results, save);
                System.out.println("Saved query results to " + save);
                changeLog.add("Saved query results (" + results.size() + ")");
            } catch (IOException ex) {
                System.out.println("File error: " + ex.getMessage());
            }
        }
    }

    //views logs and Queues
    private static void viewLog() {
        System.out.println("-- Change Log --");
        if (changeLog.isEmpty()) System.out.println("(empty)");
        else changeLog.forEach(System.out::println);

        System.out.println("-- Service Queue --");
        if (serviceQueue.isEmpty()) System.out.println("(empty)");
        else serviceQueue.forEach(System.out::println);
    }

    // --- A4: Sorting menu using Merge Sort ---
    private static void sortMenu() throws IOException {
        System.out.println("\nSort by: 1) Performance asc  2) Performance desc  3) Last name A->Z  4) First name A->Z");
        int c = readInt("Choose: ");
        List<Member> sorted;

        switch (c) {
            case 1 -> sorted = Algorithms.mergeSort(members, (a,b) -> Integer.compare(a.getPerformance(), b.getPerformance()));
            case 2 -> sorted = Algorithms.mergeSort(members, (a,b) -> Integer.compare(b.getPerformance(), a.getPerformance()));
            case 3 -> sorted = Algorithms.mergeSort(members, (a,b) -> a.getLastName().compareToIgnoreCase(b.getLastName()));
            case 4 -> sorted = Algorithms.mergeSort(members, (a,b) -> a.getFirstName().compareToIgnoreCase(b.getFirstName()));
            default -> { System.out.println("Invalid choice."); return; }
        }

        System.out.println("-- Sorted preview (first 10) --");
        sorted.stream().limit(10).forEach(System.out::println);
        String out = readStr("Save FULL sorted list to CSV? Enter path or blank to cancel: ").trim();
        if (!out.isBlank()) {
            SimpleStore.save(sorted, out);
            System.out.println("Saved sorted list to " + out);
            changeLog.add("Saved sorted list -> " + out);
        }
    }

    // --- A4: Binary search by ID ---
    private static void binarySearchMenu() {
        if (members.isEmpty()) { System.out.println("(No members)"); return; }
        List<Member> byId = Algorithms.mergeSort(members, (a,b) -> Integer.compare(a.getId(), b.getId()));
        int id = readInt("Enter ID to search (binary search): ");
        int idx = Algorithms.binarySearchById(byId, id);
        if (idx >= 0) System.out.println("Found: " + byId.get(idx));
        else System.out.println("Member ID " + id + " not found.");
    }

    // --- A4: Analytics summary ---
    private static void analyticsMenu() throws IOException {
        if (members.isEmpty()) { System.out.println("(No members)"); return; }
        int topN = readInt("Top N performers to include (e.g., 5): ");
        String reportPath = readStr("Save summary to (e.g., output/summary.txt): ").trim();
        if (reportPath.isBlank()) { System.out.println("Cancelled."); return; }

        Analytics.saveSummary(members, Math.max(1, topN), reportPath);
        System.out.println("Summary saved to " + reportPath);
        changeLog.add("Saved analytics summary -> " + reportPath);
    }

    // --- Helpers ---
    private static Member promptMember() {
        String type = readStr("Type (REGULAR/PT): ").trim().toUpperCase();
        int id = readInt("ID: ");
        String fn = readStr("First name: ");
        String ln = readStr("Last name: ");
        int perf = readPerf();
        double base = readDouble("Base fee: ");
        boolean active = readBool("Active (true/false): ");

        return "PT".equals(type)
                ? new PTMember(id, fn, ln, perf, base, active)
                : new RegularMember(id, fn, ln, perf, base, active);
    }

    private static int readPerf() {
        while (true) {
            int p = readInt("Performance (0-100): ");
            if (p >= 0 && p <= 100) return p;
            System.out.println("Performance must be 0..100.");
        }
    }

    private static Member findById(int id) {
        for (Member m : members) if (m.getId() == id) return m;
        return null;
    }

    private static String askOutFile() {
        System.out.print("Output CSV (blank = reuse current: " + currentFile + "): ");
        String s = sc.nextLine().trim();
        if (s.isBlank()) return currentFile;
        currentFile = s;
        return s;
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Enter an integer.");
            }
        }
    }
    private static double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Enter a number.");
            }
        }
    }
    private static boolean readBool(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim().toLowerCase();
            if (s.equals("true") || s.equals("false")) return Boolean.parseBoolean(s);
            System.out.println("Type true or false.");
        }
    }
    private static String readStr(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }
    private static Integer tryParseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return null; }
    }
}
