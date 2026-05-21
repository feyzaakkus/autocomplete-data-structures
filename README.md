# 🔍 Akıllı Sözlük ve Otomatik Tamamlama Sistemi

Bu proje, veri yapıları (Trie, Stack, Queue) ve algoritmaların (Merge Sort, Binary Search) gerçek dünya problemlerine nasıl uygulandığını gösteren, Java tabanlı bir masaüstü uygulamasıdır. Kullanıcıların yazdığı kelimeleri anlık olarak tamamlar ve popülerlik puanına göre sıralar.

## 🚀 Öne Çıkan Özellikler

* **Hızlı Otomatik Tamamlama:** Trie (Sözlük Ağacı) veri yapısı sayesinde yüksek performanslı arama.
* **Akıllı Sıralama:** Önerilen kelimeleri Merge Sort algoritması kullanarak popülerlik puanına göre dinamik olarak sıralar.
* **Kalıcı Veri Yönetimi:** `src/kelimeler.txt` dosyası üzerinden veri okuma ve yazma desteği. Program kapatılsa bile verileriniz saklanır.
* **İşlem Analizi:** * **Stack (Yığın):** En son seçilen kelimeye hızlı erişim.
    * **Queue (Kuyruk):** Son 5 arama geçmişinin dinamik takibi.
* **Kullanıcı Dostu GUI:** Java Swing ile geliştirilmiş, modern ve etkileşimli bir arayüz.

## 🛠️ Teknik Mimari ve Veri Yapıları

| Bileşen | Kullanılan Yapı / Algoritma | Görev |
| :--- | :--- | :--- |
| **Hızlı Arama** | Trie (Sözlük Ağacı) | Karakter bazlı hızlı kelime tamamlama |
| **Sıralama** | Merge Sort | Kelimelerin popülerlik puanına göre dizilmesi |
| **Geçmiş Takibi** | Queue (Kuyruk) | Arama geçmişinin (FIFO) yönetilmesi |
| **Son İşlem** | Stack (Yığın) | Son seçilen verinin (LIFO) takibi |
| **Kalıcı Hafıza** | Dosya I/O (UTF-8) | Verilerin `src/kelimeler.txt` dosyasında saklanması |

## 📸 Uygulama Ekran Görüntüsü

![Uygulama Arayüzü](gui.png)

## 📦 Kurulum ve Çalıştırma

1. Projenin kaynak kodlarını GitHub üzerinden indirin.
2. `src` klasörü içerisinde `kelimeler.txt` dosyasının bulunduğundan emin olun.
3. `AutocompleteGUI.java` dosyasını çalıştırın.
4. Arama çubuğuna kelime yazmaya başladığınızda öneriler anlık olarak listelenecektir.

---
*Bu proje, Veri Yapıları algoritmalarının pratik uygulamasını göstermek amacıyla tasarlanmıştır.*