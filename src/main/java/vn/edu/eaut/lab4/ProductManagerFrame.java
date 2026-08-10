package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class ProductManagerFrame extends JFrame {
    private JTextField txtId, txtName, txtPrice;
    private JButton btnAdd, btnSaveCSV, btnLoadCSV;
    private JTable table;
    private DefaultTableModel tableModel;
    private JProgressBar progressBar;

    public ProductManagerFrame() {
        setTitle("Bài 10 - Quản Lý Sản Phẩm (CSV)");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Thông tin sản phẩm"));
        inputPanel.add(new JLabel("Mã SP:"));
        txtId = new JTextField();
        inputPanel.add(txtId);
        inputPanel.add(new JLabel("Tên SP:"));
        txtName = new JTextField();
        inputPanel.add(txtName);
        inputPanel.add(new JLabel("Giá:"));
        txtPrice = new JTextField();
        inputPanel.add(txtPrice);

        btnAdd = new JButton("Thêm SP");
        inputPanel.add(btnAdd);
        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Mã SP", "Tên Sản Phẩm", "Giá (VNĐ)"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel btnPanel = new JPanel(new FlowLayout());
        btnSaveCSV = new JButton("Lưu CSV");
        btnLoadCSV = new JButton("Nạp CSV");
        btnPanel.add(btnSaveCSV);
        btnPanel.add(btnLoadCSV);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);

        bottomPanel.add(btnPanel, BorderLayout.NORTH);
        bottomPanel.add(progressBar, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addProduct());
        btnSaveCSV.addActionListener(e -> saveCSV());
        btnLoadCSV.addActionListener(e -> loadCSV());
    }

    private void addProduct() {
        String id = txtId.getText().trim();
        String name = txtName.getText().trim();
        String priceStr = txtPrice.getText().trim();

        if (id.isEmpty() || name.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            tableModel.addRow(new Object[]{id, name, price});
            txtId.setText("");
            txtName.setText("");
            txtPrice.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            int rowCount = tableModel.getRowCount();

            SwingWorker<Void, Integer> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
                        for (int i = 0; i < rowCount; i++) {
                            String line = tableModel.getValueAt(i, 0) + "," +
                                          tableModel.getValueAt(i, 1) + "," +
                                          tableModel.getValueAt(i, 2) + "\n";
                            writer.write(line);
                            setProgress((int) (((double) (i + 1) / rowCount) * 100));
                            Thread.sleep(50);
                        }
                    }
                    return null;
                }

                @Override
                protected void done() {
                    JOptionPane.showMessageDialog(ProductManagerFrame.this, "Đã lưu CSV thành công!");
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

    private void loadCSV() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            tableModel.setRowCount(0);

            SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    long totalBytes = file.length();
                    long readBytes = 0;

                    try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            readBytes += line.getBytes(StandardCharsets.UTF_8).length + 2;
                            String[] parts = line.split(",");
                            if (parts.length >= 3) {
                                publish(new Object[]{parts[0].trim(), parts[1].trim(), parts[2].trim()});
                            }
                            if (totalBytes > 0) {
                                setProgress((int) Math.min(100, ((double) readBytes / totalBytes) * 100));
                            }
                        }
                    }
                    return null;
                }

                @Override
                protected void process(List<Object[]> chunks) {
                    for (Object[] row : chunks) {
                        tableModel.addRow(row);
                    }
                }

                @Override
                protected void done() {
                    progressBar.setValue(100);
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
        SwingUtilities.invokeLater(() -> new ProductManagerFrame().setVisible(true));
    }
}