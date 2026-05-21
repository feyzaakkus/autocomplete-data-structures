import java.util.*;

public class Trie {
    private final TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    // Kelime Ekleme
    public void insert(String word, int weight) {
        TrieNode current = root;
        for (char ch : word.toLowerCase().toCharArray()) {
            current = current.children.computeIfAbsent(ch, c -> new TrieNode());
        }
        current.isEndOfWord = true;
        current.frequency = weight;
    }

    // HATA 1 ÇÖZÜMÜ: suggest metodu
    public List<String> suggest(String prefix) {
        List<String> results = new ArrayList<>();
        TrieNode current = root;

        for (char ch : prefix.toLowerCase().toCharArray()) {
            current = current.children.get(ch);
            if (current == null) return results;
        }

        findAllWords(current, prefix, results);
        return results;
    }

    private void findAllWords(TrieNode node, String currentWord, List<String> results) {
        if (node.isEndOfWord) {
            results.add(currentWord);
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            findAllWords(entry.getValue(), currentWord + entry.getKey(), results);
        }
    }

    // HATA 2 ve 3 ÇÖZÜMÜ: getFrequency metodu
    public int getFrequency(String word) {
        TrieNode current = root;
        for (char ch : word.toLowerCase().toCharArray()) {
            current = current.children.get(ch);
            if (current == null) return 0;
        }
        return current.isEndOfWord ? current.frequency : 0;
    }
}