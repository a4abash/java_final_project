import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Classic algorithms implementation:
 *  - Merge Sort (stable): O(n log n) time, O(n) extra space.
 *  - Binary Search: O(log n) time on a list sorted by ID ascending.
 */
class Algorithms {

    public static <T> List<T> mergeSort(List<T> input, Comparator<T> cmp) {
        if (input == null || input.size() <= 1) return new ArrayList<>(input);
        return mergeSortRec(new ArrayList<>(input), cmp, 0, input.size());
    }

    private static <T> List<T> mergeSortRec(List<T> arr, Comparator<T> cmp, int l, int r) {
        int n = r - l;
        if (n <= 1) return arr.subList(l, r);

        int mid = l + n / 2;
        List<T> left  = new ArrayList<>(mergeSortRec(arr, cmp, l, mid));
        List<T> right = new ArrayList<>(mergeSortRec(arr, cmp, mid, r));

        ArrayList<T> merged = new ArrayList<>(n);
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (cmp.compare(left.get(i), right.get(j)) <= 0) merged.add(left.get(i++));
            else merged.add(right.get(j++));
        }
        while (i < left.size())  merged.add(left.get(i++));
        while (j < right.size()) merged.add(right.get(j++));
        return merged;
    }

    /** Binary search a member by ID in a list ALREADY SORTED BY ID ASC.
     * @return index in list, or -1 if not found. */
    public static int binarySearchById(List<Member> sortedByIdAsc, int targetId) {
        int lo = 0, hi = sortedByIdAsc.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int midId = sortedByIdAsc.get(mid).getId();
            if (midId == targetId) return mid;
            if (midId < targetId) lo = mid + 1;
            else hi = mid - 1;
        }
        return -1;
    }
}
