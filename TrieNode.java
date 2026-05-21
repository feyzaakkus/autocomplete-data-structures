import java.util.HashMap;
import java.util.Map;

public class TrieNode {
    // Her düğüm, kendisinden sonra gelebilecek harfleri bir Map'te tutar
    Map<Character, TrieNode> children = new HashMap<>();
    
    // Eğer bu düğüm bir kelimenin son harfiyse true olur
    boolean isEndOfWord;
    
    // Ödevdeki "popülerlik" kriteri için: Kelime kaç kez arandı?
    int frequency; 

    public TrieNode() {
        this.isEndOfWord = false;
        this.frequency = 0;
    }
}