package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class StudentScoreFrame extends JFrame {
    private JButton btnLoadCSV;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblSummary;
    private JProgressBar progressBar;

    public StudentScoreFrame() {
        setTitle("Bài 8 - Thống Kê Điểm Sinh Viên (CSV)");
        setSize(650, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnLoadCSV = new JButton("Nạp File CSV Điểm SV");
        topPanel.add(btnLoadCSV);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Mã SV", "Tên Sinh Viên", "Điểm"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        lblSummary = new JLabel("Trung bình: -- | Cao nhất: -- | Thấp nhất: --", SwingConstants.CENTER);
        bottomPanel.add(progressBar, BorderLayout.NORTH);
        bottomPanel.add(lblSummary, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        btnLoadCSV.addActionListener(e -> loadCSV());
    }

    private void loadCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            tableModel.setRowCount(0);
            btnLoadCSV.setEnabled(false);

            SwingWorker<double[], String[]> worker = new SwingWorker<>() {
                @Override
                protected double[] doInBackground() throws Exception {
                    List<Double> scores = new ArrayList<>();
                    long totalBytes = file.length();
                    long readBytes = 0;

                    try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            readBytes += line.getBytes(StandardCharsets.UTF_8).length + 2;
                            String[] parts = line.split(",");
                            if (parts.length >= 3) {
                                try {
                                    double score = Double.parseDouble(parts[2].trim());
                                    scores.add(score);
                                    publish(new String[]{parts[0].trim(), parts[1].trim(), String.valueOf(score)});
                                } catch (NumberFormatException ignored) {}
                            }

                            if (totalBytes > 0) {
                                int progress = (int) Math.min(100, ((double) readBytes / totalBytes) * 100);
                                setProgress(progress);
                            }
                        }
                    }

                    if (scores.isEmpty()) return new double[]{0, 0, 0};

                    double sum = 0, max = Double.MIN_VALUE, min = Double.MAX_VALUE;
                    for (double s : scores) {
                        sum += s;
                        if (s > max) max = s;
                        if (s < min) min = s;
                    }
                    return new double[]{sum / scores.size(), max, min};
                }

                @Override
                protected void process(List<String[]> chunks) {
                    for (String[] row : chunks) {
                        tableModel.addRow(row);
                    }
                }

                @Override
                protected void done() {
                    try {
                        double[] res = get();
                        lblSummary.setText(String.format("Trung bình: %.2f | Cao nhất: %.2f | Thấp nhất: %.2f", res[0], res[1], res[2]));
                    } catch (Exception ex) {
                        lblSummary.setText("Lỗi đọc dữ liệu CSV!");
                    } finally {
                        btnLoadCSV.setEnabled(true);
                        progressBar.setValue(100);
                    }
                }
            };

            worker.addPropertyChangeListener(evt -> {
                if ("progress".equals(evt.getPropertyName())) {
                    progressBar.setValue((Integer) evt.getNewValue());
                }
            });

            worker.execute();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentScoreFrame().setVisible(true));
    }
}