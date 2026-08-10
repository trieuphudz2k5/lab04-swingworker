package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class FileSearchFrame extends JFrame {

    private JTextField txtFilePath;
    private JTextField txtKeyword;
    private JButton btnBrowse;
    private JButton btnSearch;
    private JTextArea txtResult;
    private JProgressBar progressBar;
    private JLabel lblStatus;

    private File selectedFile;
    private SearchWorker worker;

    public FileSearchFrame() {
        setTitle("Bài 7: Tìm kiếm từ khóa trong File văn bản");
        setSize(850, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. Khung điều khiển phía trên
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder(" THÔNG TIN TÌM KIẾM "));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Dòng chọn File
        JLabel lblFile = new JLabel("Chọn File:");
        lblFile.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        topPanel.add(lblFile, gbc);

        txtFilePath = new JTextField();
        txtFilePath.setEditable(false);
        txtFilePath.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtFilePath.setPreferredSize(new Dimension(300, 38));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        topPanel.add(txtFilePath, gbc);

        btnBrowse = new JButton("Chọn File...");
        btnBrowse.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBrowse.setPreferredSize(new Dimension(120, 38));
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0;
        topPanel.add(btnBrowse, gbc);

        // Dòng nhập từ khóa & Nút tìm kiếm
        JLabel lblKey = new JLabel("Từ khóa:");
        lblKey.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        topPanel.add(lblKey, gbc);

        txtKeyword = new JTextField();
        txtKeyword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtKeyword.setPreferredSize(new Dimension(300, 38));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        topPanel.add(txtKeyword, gbc);

        btnSearch = new JButton("TÌM KIẾM");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSearch.setPreferredSize(new Dimension(120, 38));
        btnSearch.setForeground(new Color(25, 118, 210)); // Màu chữ nổi bật
        btnSearch.setFocusPainted(false);
        gbc.gridx = 2; gbc.gridy = 1; gbc.weightx = 0;
        topPanel.add(btnSearch, gbc);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 2. Khung hiển thị kết quả (JTextArea)
        txtResult = new JTextArea();
        txtResult.setEditable(false);
        txtResult.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtResult.setLineWrap(true);
        txtResult.setWrapStyleWord(true);
        JScrollPane scrollResult = new JScrollPane(txtResult);
        scrollResult.setBorder(BorderFactory.createTitledBorder(" KẾT QUẢ TÌM KIẾM "));
        mainPanel.add(scrollResult, BorderLayout.CENTER);

        // 3. Thanh trạng thái & Progress Bar phía dưới
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(0, 25));
        progressBar.setStringPainted(true);

        lblStatus = new JLabel("Tìm thấy: 0 dòng", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblStatus.setForeground(new Color(40, 40, 40));

        bottomPanel.add(progressBar, BorderLayout.NORTH);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Gắn sự kiện
        btnBrowse.addActionListener(e -> chooseFile());
        btnSearch.addActionListener(e -> startSearch());

        add(mainPanel);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            txtFilePath.setText(selectedFile.getAbsolutePath());
            txtResult.setText("");
            lblStatus.setText("Tìm thấy: 0 dòng");
            progressBar.setValue(0);
        }
    }

    private void startSearch() {
        if (selectedFile == null || !selectedFile.exists()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một file text hợp lệ!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String keyword = txtKeyword.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập từ khóa cần tìm!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        txtResult.setText("");
        lblStatus.setText("Đang tìm kiếm...");
        btnSearch.setEnabled(false);
        btnBrowse.setEnabled(false);
        progressBar.setIndeterminate(true);

        worker = new SearchWorker(selectedFile, keyword);
        worker.execute();
    }

    // Class SwingWorker thực hiện đọc file và lọc từ khóa chạy ngầm
    private class SearchWorker extends SwingWorker<Integer, String> {
        private final File file;
        private final String keyword;

        public SearchWorker(File file, String keyword) {
            this.file = file;
            this.keyword = keyword.toLowerCase(); // Chuẩn hóa chữ thường (không phân biệt hoa/thường)
        }

        @Override
        protected Integer doInBackground() throws Exception {
            int matchCount = 0;
            int lineNum = 0;

            // Sử dụng InputStreamReader với StandardCharsets.UTF_8 để tránh lỗi đọc ký tự tiếng Việt
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lineNum++;
                    if (line.toLowerCase().contains(keyword)) {
                        matchCount++;
                        // Gửi từng dòng khớp lên UI
                        publish(String.format("Dòng %d: %s\n", lineNum, line));
                    }
                }
            }
            return matchCount;
        }

        @Override
        protected void process(List<String> chunks) {
            // Nhận kết quả từ publish() và hiển thị lên JTextArea theo thời gian thực
            for (String text : chunks) {
                txtResult.append(text);
            }
        }

        @Override
        protected void done() {
            progressBar.setIndeterminate(false);
            progressBar.setValue(100);
            btnSearch.setEnabled(true);
            btnBrowse.setEnabled(true);

            try {
                int matches = get();
                lblStatus.setText("Tìm thấy " + String.format("%,d", matches) + " dòng chứa từ khóa \"" + txtKeyword.getText().trim() + "\"");
            } catch (Exception e) {
                lblStatus.setText("Lỗi đọc file!");
                JOptionPane.showMessageDialog(FileSearchFrame.this, "Đã xảy ra lỗi khi đọc file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileSearchFrame().setVisible(true));
    }
}