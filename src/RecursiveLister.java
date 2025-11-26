import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Path;

public class RecursiveLister extends JFrame {

    private JTextArea fileListArea;
    private JButton startButton;
    private JButton quitButton;
    private JScrollPane scrollPane;
    private int fileCount;

    public RecursiveLister() {
        initComponents();
    }

    /**
     * Initialize GUI components
     */
    private void initComponents() {
        setTitle("Recursive File Lister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Recursive Directory File Lister", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        fileListArea = new JTextArea();
        fileListArea.setEditable(false);
        fileListArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        fileListArea.setLineWrap(false);
        scrollPane = new JScrollPane(fileListArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        startButton = new JButton("Start - Select Directory");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setBackground(new Color(46, 204, 113));
        startButton.setForeground(Color.BLACK);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> selectAndListDirectory());

        quitButton = new JButton("Quit");
        quitButton.setFont(new Font("Arial", Font.BOLD, 14));
        quitButton.setBackground(new Color(231, 76, 60));
        quitButton.setForeground(Color.BLACK);
        quitButton.setFocusPainted(false);
        quitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(startButton);
        buttonPanel.add(quitButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        fileListArea.setText("Click 'Start - Select Directory' to choose a directory to scan.\n\n" +
                "Note: Scanning large directories may take some time.");
    }

    /**
     * Open file chooser and list directory contents
     */
    private void selectAndListDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Select Directory to Scan");

        File currentDir = new File(System.getProperty("user.dir"));
        chooser.setCurrentDirectory(currentDir);

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDir = chooser.getSelectedFile();
            fileListArea.setText("");
            fileCount = 0;

            fileListArea.append("Scanning directory: " + selectedDir.getAbsolutePath() + "\n");
            fileListArea.append("=" .repeat(80) + "\n\n");

            try {
                listFilesRecursively(selectedDir.toPath(), 0);
                fileListArea.append("\n" + "=" .repeat(80) + "\n");
                fileListArea.append("Total files found: " + fileCount + "\n");
            } catch (Exception e) {
                fileListArea.append("\nError occurred: " + e.getMessage() + "\n");
                e.printStackTrace();
            }

            fileListArea.setCaretPosition(0);
        } else {
            fileListArea.setText("No directory selected. Please try again.");
        }
    }

    /**
     * Recursively list all files in directory and subdirectories
     * @param directory The directory path to scan
     * @param level The depth level for indentation
     */
    private void listFilesRecursively(Path directory, int level) {
        try {
            File dir = directory.toFile();

            if (!dir.canRead()) {
                String indent = "  ".repeat(level);
                fileListArea.append(indent + "[ACCESS DENIED] " + directory.getFileName() + "\n");
                return;
            }

            File[] files = dir.listFiles();

            if (files == null) {
                return;
            }

            for (File file : files) {
                String indent = "  ".repeat(level);

                if (file.isDirectory()) {
                    fileListArea.append(indent + "[DIR]  " + file.getName() + "\n");

                    listFilesRecursively(file.toPath(), level + 1);
                } else {
                    fileListArea.append(indent + "[FILE] " + file.getName() +
                            " (" + formatFileSize(file.length()) + ")\n");
                    fileCount++;
                }
            }
        } catch (SecurityException e) {
            String indent = "  ".repeat(level);
            fileListArea.append(indent + "[SECURITY ERROR] " + directory.getFileName() + "\n");
        }
    }

    /**
     * Format file size in human-readable format
     * @param size File size in bytes
     * @return Formatted string
     */
    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.2f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }

    /**
     * Main method to launch the application
     */
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            RecursiveLister frame = new RecursiveLister();
            frame.setVisible(true);
        });
    }
}