import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.util.*;

public class KursJezykowy extends JFrame {

    // Mapa przechowująca informacje o kursach (nazwa kursu -> szczegółowy opis)
    private final Map<String, String> informacjeOKursach = new LinkedHashMap<>();
    // Rozwijana lista (JComboBox) służąca do wyboru jednego z dostępnych kursów
    private final JComboBox<String> listaKursow = new JComboBox<>();
    // Obszar tekstowy do prezentowania szczegółowych parametrów wybranego kursu
    private final JTextArea obszarInformacji = new JTextArea(6, 35);
    // Pole tekstowe do wprowadzenia danych personalnych studenta
    private final JTextField poleStudenta = new JTextField(20);
    // Przycisk potwierdzający zapisanie się na kurs i generujący plik
    private final JButton przyciskZapisz = new JButton("Zapisz na kurs");
    // Przycisk wczytujący poprzednie zgłoszenie z pliku
    private final JButton przyciskWczytaj = new JButton("Wczytaj zapis");
    // Nazwa pliku, w którym składowane są dane o rejestracji na kursy
    private static final String NAZWA_PLIKU = "zapisnakurs.txt";

    public KursJezykowy() {
        setTitle("Zapisy na kursy językowe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 380);
        setLocationRelativeTo(null);

        inicjalizujDaneKursow();

        obszarInformacji.setEditable(false);
        obszarInformacji.setLineWrap(true);
        obszarInformacji.setWrapStyleWord(true);

        JPanel panelGorny = new JPanel(new GridLayout(3, 2, 5, 5));
        panelGorny.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        panelGorny.add(new JLabel("Imię i nazwisko:"));
        panelGorny.add(poleStudenta);
        panelGorny.add(new JLabel("Wybierz kurs:"));
        panelGorny.add(listaKursow);
        panelGorny.add(przyciskZapisz);
        panelGorny.add(przyciskWczytaj);

        JPanel panelSrodkowy = new JPanel(new BorderLayout());
        panelSrodkowy.setBorder(BorderFactory.createTitledBorder("Informacje o kursie"));
        panelSrodkowy.add(new JScrollPane(obszarInformacji), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(panelGorny, BorderLayout.NORTH);
        add(panelSrodkowy, BorderLayout.CENTER);

        // Obsługa wyboru elementu z listy rozwijanej poprzez zdarzenie ActionListener
        listaKursow.addActionListener(e -> pokazInformacjeOKursie());
        przyciskZapisz.addActionListener(e -> zapiszZapisNaKurs());
        przyciskWczytaj.addActionListener(e -> wczytajZapisNaKurs());
    }

    // Uzupełnia bazę kursów danymi początkowymi i dodaje nazwy kursów do JComboBox
    private void inicjalizujDaneKursow() {
        informacjeOKursach.put("Angielski A1", "Kurs dla początkujących.\nCzas trwania: 3 miesiące.\nCena: 400 zł");
        informacjeOKursach.put("Angielski B2", "Kurs średniozaawansowany.\nCzas trwania: 6 miesięcy.\nCena: 700 zł");
        informacjeOKursach.put("Niemiecki A1", "Kurs podstawowy.\nCzas trwania: 4 miesiące.\nCena: 450 zł");
        informacjeOKursach.put("Francuski B1", "Kurs średniozaawansowany.\nCzas trwania: 5 miesięcy.\nCena: 600 zł");
        informacjeOKursach.put("Hiszpański A2", "Kurs elementarny.\nCzas trwania: 3 miesiące.\nCena: 380 zł");

        for (String nazwaKursu : informacjeOKursach.keySet()) {
            listaKursow.addItem(nazwaKursu);
        }
    }

    // Wyświetla szczegółowy opis kursu po zaznaczeniu danej pozycji w JComboBox
    private void pokazInformacjeOKursie() {
        String wybranyKurs = (String) listaKursow.getSelectedItem();
        if (wybranyKurs != null) {
            obszarInformacji.setText(informacjeOKursach.get(wybranyKurs));
        }
    }

    // Zapisuje dane o rekrutacji (imię studenta i wybrany kurs) do pliku
    private void zapiszZapisNaKurs() {
        String student = poleStudenta.getText().trim();
        if (student.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Podaj imię i nazwisko!",
                    "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String kurs = (String) listaKursow.getSelectedItem();
        if (kurs == null) {
            JOptionPane.showMessageDialog(this, "Wybierz kurs!",
                    "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try (BufferedWriter zapisywacz = new BufferedWriter(new FileWriter(NAZWA_PLIKU))) {
            zapisywacz.write(student + ";" + kurs);
            JOptionPane.showMessageDialog(this,
                    "Zapisano: " + student + " → " + kurs);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Wczytuje dane rejestracyjne studenta z pliku i aktualizuje formularz
    private void wczytajZapisNaKurs() {
        try (BufferedReader czytnik = new BufferedReader(new FileReader(NAZWA_PLIKU))) {
            String linia = czytnik.readLine();
            if (linia != null) {
                String[] czesci = linia.split(";");
                if (czesci.length == 2) {
                    poleStudenta.setText(czesci[0]);
                    listaKursow.setSelectedItem(czesci[1]);
                    JOptionPane.showMessageDialog(this,
                            "Wczytano: " + czesci[0] + " → " + czesci[1]);
                }
            }
        } catch (FileNotFoundException wyjatek) {
            JOptionPane.showMessageDialog(this, "Brak zapisanego zapisu.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Standardowe utworzenie i prezentacja okna wyboru kursów językowych
        KursJezykowy przyklad = new KursJezykowy();
        przyklad.setVisible(true);
    }
}