package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

public class FileLineCounterFrame extends JFrame {

    private JTextField txtFilePath;
    private JButton btnBrowse;
    private JButton btnStart;
    private JProgressBar progressBar;
    private JLabel lblResult;
    private File selectedFile;
    private LineCounterWorker worker;

    public FileLineCounterFrame() {
        setTitle("Bài 5: Đếm dòng File");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Khung chính của bài 5
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createTitledBorder(" THỐNG KÊ SỐ DÒNG CỦA FILE TEXT "));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Dòng chọn File
        JLabel lblFile = new JLabel("Chọn File text:");
        lblFile.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        mainPanel.add(lblFile, gbc);

        txtFilePath = new JTextField();
        txtFilePath.setEditable(false);
        txtFilePath.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtFilePath.setPreferredSize(new Dimension(300, 40));
        txtFilePath.setBorder(new CompoundBorder(
            new LineBorder(new Color(180, 180, 180), 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        mainPanel.add(txtFilePath, gbc);

        btnBrowse = new JButton("Chọn File...");
        btnBrowse.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBrowse.setPreferredSize(new Dimension(120, 40));
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        mainPanel.add(btnBrowse, gbc);

        // 2. Nút Bắt đầu đếm (Đã thêm vào mainPanel và chỉnh màu chữ xanh đậm rõ nét)
        btnStart = new JButton("BẮT ĐẦU ĐẾM DÒNG");
        btnStart.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnStart.setPreferredSize(new Dimension(0, 45));
        btnStart.setForeground(new Color(25, 118, 210)); // Chữ xanh đậm nổi bật
        btnStart.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3; gbc.weightx = 1.0;
        mainPanel.add(btnStart, gbc);

        // 3. Thanh Tiến trình Progress Bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(0, 30));
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        mainPanel.add(progressBar, gbc);

        // 4. Nhãn Hiển thị Kết quả
        lblResult = new JLabel("Tổng số dòng: --", SwingConstants.CENTER);
        lblResult.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblResult.setForeground(new Color(40, 40, 40));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        mainPanel.add(lblResult, gbc);

        // Sự kiện Chọn File
        btnBrowse.addActionListener(e -> chooseFile());

        // Sự kiện Bắt đầu đếm
        btnStart.addActionListener(e -> startCounting());

        add(mainPanel, BorderLayout.CENTER);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            txtFilePath.setText(selectedFile.getAbsolutePath());
            lblResult.setText("Tổng số dòng: --");
            progressBar.setValue(0);
        }
    }

    private void startCounting() {
        if (selectedFile == null || !selectedFile.exists()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một file text hợp lệ!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnStart.setEnabled(false);
        btnBrowse.setEnabled(false);
        lblResult.setText("Đang đếm số dòng...");
        progressBar.setIndeterminate(true);

        worker = new LineCounterWorker(selectedFile);
        worker.execute();
    }

    // Class SwingWorker xử lý đọc file chạy ngầm
    private class LineCounterWorker extends SwingWorker<Integer, Integer> {
        private final File file;

        public LineCounterWorker(File file) {
            this.file = file;
        }

        @Override
        protected Integer doInBackground() throws Exception {
            int lineCount = 0;
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                while (reader.readLine() != null) {
                    lineCount++;
                    if (lineCount % 100 == 0) {
                        Thread.sleep(1);
                    }
                }
            }
            return lineCount;
        }

        @Override
        protected void done() {
            progressBar.setIndeterminate(false);
            progressBar.setValue(100);
            btnStart.setEnabled(true);
            btnBrowse.setEnabled(true);

            try {
                int totalLines = get();
                lblResult.setText("Tổng số dòng: " + String.format("%,d", totalLines) + " dòng");
            } catch (Exception e) {
                lblResult.setText("Lỗi: Không thể đọc file!");
                JOptionPane.showMessageDialog(FileLineCounterFrame.this, "Đã xảy ra lỗi khi đọc file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileLineCounterFrame().setVisible(true));
    }
}