// PerfTest.java
import java.util.*;

public class PerfTest {
    public static void main(String[] args) throws Exception {
        List<Member> data = SimpleStore.load("data/member_data.csv");
        if (data.size() < 2) {
            System.out.println("Load more data for a better test.");
            return;
        }
        // Scale to ~10k entries for timing demo (synthetic duplication)
        ArrayList<Member> big = new ArrayList<>();
        for (int i = 0; i < 800; i++) big.addAll(data);

        long t1 = System.nanoTime();
        List<Member> byPerf = Algorithms.mergeSort(big, Comparator.comparingInt(Member::getPerformance));
        long t2 = System.nanoTime();

        List<Member> byId = Algorithms.mergeSort(big, Comparator.comparingInt(Member::getId));
        int target = byId.get(byId.size()/2).getId();
        long t3 = System.nanoTime();
        int idx = Algorithms.binarySearchById(byId, target);
        long t4 = System.nanoTime();

        System.out.printf("MergeSort(perf) on %,d items: %.2f ms%n", big.size(), (t2 - t1) / 1e6);
        System.out.printf("BinarySearch(id) on %,d items: %.4f ms (idx=%d)%n", byId.size(), (t4 - t3) / 1e6, idx);
    }
}
