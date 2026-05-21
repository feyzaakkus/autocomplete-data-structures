import java.util.List;

public class Sorter {
    // MergeSort: O(n log n) karmaşıklıkla önerileri sıralar
    public static void sortSuggestions(List<String> suggestions, Trie trie) {
        if (suggestions.size() < 2) return;

        int mid = suggestions.size() / 2;
        List<String> left = new java.util.ArrayList<>(suggestions.subList(0, mid));
        List<String> right = new java.util.ArrayList<>(suggestions.subList(mid, suggestions.size()));

        sortSuggestions(left, trie);
        sortSuggestions(right, trie);
        merge(suggestions, left, right, trie);
    }

    private static void merge(List<String> result, List<String> left, List<String> right, Trie trie) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            // Frekansı yüksek olan (daha popüler) başa gelir
            if (trie.getFrequency(left.get(i)) >= trie.getFrequency(right.get(j))) {
                result.set(k++, left.get(i++));
            } else {
                result.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) result.set(k++, left.get(i++));
        while (j < right.size()) result.set(k++, right.get(j++));
    }
}