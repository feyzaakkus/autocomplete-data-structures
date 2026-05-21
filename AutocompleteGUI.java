import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AutocompleteGUI extends JFrame {
    private JTextField searchField;
    private JList<String> suggestionList;
    private DefaultListModel<String> listModel;
    private JTextArea historyArea;
    private JLabel searchLabel;
    private JButton addButton;
    private JComboBox<String> langBox;
    private Trie trie;
    private Stack<String> searchStack = new Stack<>();
    private Queue<String> searchQueue = new LinkedList<>();
    
    private final String FILE_TR = "src/kelimeler_tr.txt";
    private final String FILE_EN = "src/kelimeler_en.txt";

    private Map<String, Map<String, String>> uiTexts = new HashMap<>();
    private String currentLang = "TR";

    public AutocompleteGUI() {
        initLanguages();
        loadData(); 

        setTitle("Multi-Language Smart Dictionary");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JPanel searchBarPanel = new JPanel(new BorderLayout(5, 0));
        searchBarPanel.setOpaque(false);
        
        searchLabel = new JLabel(uiTexts.get(currentLang).get("searchTitle"));
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 16));
        
        searchBarPanel.add(searchLabel, BorderLayout.NORTH);
        searchBarPanel.add(searchField, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);

        addButton = new JButton(uiTexts.get(currentLang).get("addBtn"));
        addButton.setBackground(new Color(40, 167, 69));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> saveNewWordToFile());

        langBox = new JComboBox<>(new String[]{"TR", "EN"});
        langBox.addActionListener(e -> {
            currentLang = (String) langBox.getSelectedItem();
            loadData(); 
            updateUITexts();
            updateSuggestions();
        });

        actionPanel.add(addButton);
        actionPanel.add(new JLabel("🌐"));
        actionPanel.add(langBox);

        topPanel.add(searchBarPanel, BorderLayout.CENTER);
        topPanel.add(actionPanel, BorderLayout.EAST);

        listModel = new DefaultListModel<>();
        suggestionList = new JList<>(listModel);
        suggestionList.setFont(new Font("Arial", Font.PLAIN, 15));
        JScrollPane listScroll = new JScrollPane(suggestionList);
        listScroll.setBorder(BorderFactory.createTitledBorder(uiTexts.get(currentLang).get("suggestionTitle")));

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBorder(BorderFactory.createTitledBorder(uiTexts.get(currentLang).get("historyTitle")));
        historyScroll.setPreferredSize(new Dimension(280, 0));

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(listScroll, BorderLayout.CENTER);
        mainPanel.add(historyScroll, BorderLayout.EAST);
        add(mainPanel);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }
        });

        // LİSTEDEN SEÇİM YAPILDIĞINDA ÇALIŞAN KISIM (GÜNCELLENDİ)
        suggestionList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && suggestionList.getSelectedValue() != null) {
                String selected = suggestionList.getSelectedValue();
                
                // Stack'e at (Mevcut mantık)
                searchStack.push(selected);
                
                // --- ARTIK SEÇİLEN KELİME ÜSTE ÇIKACAK ---
                trie.incrementFrequency(selected); // Puanı artır
                
                updateHistory(selected);
            }
        });
    }

    private void initLanguages() {
        Map<String, String> tr = new HashMap<>();
        tr.put("searchTitle", "🔍 Kelime Ara:");
        tr.put("addBtn", "Yeni Kelime Ekle");
        tr.put("suggestionTitle", "Eşleşen Öneriler");
        tr.put("historyTitle", "İşlem Analizi");
        tr.put("systemInfo", "📊 SİSTEM ANALİZİ");
        tr.put("queueLabel", "--- GEÇMİŞ (Kuyruk) ---");
        tr.put("stackLabel", "--- SON ARAMA (Yığın) ---");
        tr.put("addDialog", "Eklenecek kelimeyi girin:");
        
        Map<String, String> en = new HashMap<>();
        en.put("searchTitle", "🔍 Search Word:");
        en.put("addBtn", "Add New Word");
        en.put("suggestionTitle", "Matched Suggestions");
        en.put("historyTitle", "Process Analysis");
        en.put("systemInfo", "📊 SYSTEM ANALYSIS");
        en.put("queueLabel", "--- HISTORY (Queue) ---");
        en.put("stackLabel", "--- LAST SEARCH (Stack) ---");
        en.put("addDialog", "Enter the word to add:");

        uiTexts.put("TR", tr);
        uiTexts.put("EN", en);
    }

    private void updateUITexts() {
        Map<String, String> current = uiTexts.get(currentLang);
        searchLabel.setText(current.get("searchTitle"));
        addButton.setText(current.get("addBtn"));
        ((javax.swing.border.TitledBorder)((JScrollPane)suggestionList.getParent().getParent()).getBorder()).setTitle(current.get("suggestionTitle"));
        ((javax.swing.border.TitledBorder)((JScrollPane)historyArea.getParent().getParent()).getBorder()).setTitle(current.get("historyTitle"));
        repaint();
    }

    private void loadData() {
        trie = new Trie(); 
        String targetFile = currentLang.equals("TR") ? FILE_TR : FILE_EN;
        File file = new File(targetFile);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    try {
                        trie.insert(parts[0].trim().toLowerCase(), Integer.parseInt(parts[1].trim()));
                    } catch (Exception e) {}
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void saveNewWordToFile() {
        String wordInput = JOptionPane.showInputDialog(this, uiTexts.get(currentLang).get("addDialog"));
        if (wordInput != null && !wordInput.trim().isEmpty()) {
            String word = wordInput.trim().toLowerCase();
            int autoScore = 100;
            String targetFile = currentLang.equals("TR") ? FILE_TR : FILE_EN;

            try (PrintWriter out = new PrintWriter(new BufferedWriter(new OutputStreamWriter(new FileOutputStream(targetFile, true), StandardCharsets.UTF_8)))) {
                out.println(word + "," + autoScore);
                out.flush();
                
                loadData(); 
                updateSuggestions();
                JOptionPane.showMessageDialog(this, currentLang.equals("TR") ? "Kelime başarıyla eklendi!" : "Word added successfully!");
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private void updateSuggestions() {
        String text = searchField.getText().trim().toLowerCase();
        listModel.clear();
        if (text.isEmpty()) return;
        List<String> suggestions = trie.suggest(text);
        if (suggestions != null) {
            Sorter.sortSuggestions(suggestions, trie);
            for (String s : suggestions) listModel.addElement(s);
        }
    }

    private void updateHistory(String word) {
        if (searchQueue.size() >= 5) searchQueue.poll();
        if (!searchQueue.contains(word)) searchQueue.add(word);

        Map<String, String> current = uiTexts.get(currentLang);
        StringBuilder sb = new StringBuilder(current.get("systemInfo") + "\n\n");
        sb.append(current.get("queueLabel") + "\n");
        for (String s : searchQueue) sb.append("• ").append(s).append("\n");
        sb.append("\n" + current.get("stackLabel") + "\n");
        sb.append("➜ ").append(word);
        historyArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AutocompleteGUI().setVisible(true));
    }
}