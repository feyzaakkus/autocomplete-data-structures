import java.util.List;

public class SearchEngine {
    
    // Binary Search: Sıralanmış bir listede kelimeyi O(log n) sürede bulur
    public static int binarySearch(List<String> list, String target) {
        int low = 0;
        int high = list.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int res = target.compareTo(list.get(mid));

            if (res == 0) return mid; // Kelime bulundu
            if (res > 0) low = mid + 1;
            else high = mid - 1;
        }
        return -1; // Kelime bulunamadı
    }
}