import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataStreams extends JFrame {
    private JTextArea originalTextArea;
    private JTextArea filteredTextArea;
    private JTextField searchField;
    private JButton loadButton;
    private JButton searchButton;
    private JButton quitButton;
    private Path loadedPath;

    public DataStreams() {
        setTitle("Data Stream Filter");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        createUI();
    }

    private void createUI() {
        JPanel topPanel = new JPanel();
        searchField = new JTextField(20);
        loadButton = new JButton("Load File");
        searchButton = new JButton("Search File");
        searchButton.setEnabled(false);
        quitButton = new JButton("Quit");

        topPanel.add(new JLabel("Search String:"));
        topPanel.add(searchField);
        topPanel.add(loadButton);
        topPanel.add(searchButton);
        topPanel.add(quitButton);
        add(topPanel, BorderLayout.NORTH);

        JPanel displayPanel = new JPanel(new GridLayout(1, 2));
        originalTextArea = new JTextArea();
        filteredTextArea = new JTextArea();
        originalTextArea.setEditable(false);
        filteredTextArea.setEditable(false);

        displayPanel.add(new JScrollPane(originalTextArea));
        displayPanel.add(new JScrollPane(filteredTextArea));
        add(displayPanel, BorderLayout.CENTER);

        loadButton.addActionListener(e -> loadFile());
        searchButton.addActionListener(e -> performSearch());
        quitButton.addActionListener(e -> System.exit(0));
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            loadedPath = chooser.getSelectedFile().toPath();
            try {
                String content = Files.readString(loadedPath);
                originalTextArea.setText(content);
                filteredTextArea.setText("");
                searchButton.setEnabled(true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
            }
        }
    }

    private void performSearch() {
        String filterString = searchField.getText().toLowerCase();
        if (filterString.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search string.");
            return;
        }

        try (Stream<String> lines = Files.lines(loadedPath)) {
            String filteredResults = lines.filter(line -> line.toLowerCase().contains(filterString)).collect(Collectors.joining("\n"));

            filteredTextArea.setText(filteredResults);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error processing stream: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DataStreams().setVisible(true));
    }
}