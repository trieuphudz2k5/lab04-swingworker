package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductLoaderFrame extends JFrame {
    private JButton btnLoad;
    private JTable table;
    private DefaultTableModel tableModel;
    private JProgressBar progressBar;
    private JLabel lblStatus;

    public ProductLoaderFrame() {
        setTitle("Bài 9 - Mô Phỏng Tải Sản Phẩm");
        setSize(600, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnLoad = new JButton("Tải Danh Sách Sản Phẩm");
        topPanel.add(btnLoad);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Mã SP", "Tên Sản Phẩm", "Giá (VNĐ)"}, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        lblStatus = new JLabel("Nhấn nút để bắt đầu tải", SwingConstants.CENTER);
        bottomPanel.add(progressBar, BorderLayout.NORTH);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> loadProducts());
    }

    private void loadProducts() {
        btnLoad.setEnabled(false);
        tableModel.setRowCount(0);
        progressBar.setValue(0);
        lblStatus.setText("Đang kết nối cơ sở dữ liệu...");

        SwingWorker<Void, Object[]> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                int total = 20;
                for (int i = 1; i <= total; i++) {
                    String id = "SP" + String.format("%03d", i);
                    String name = "Sản phẩm mẫu " + i;
                    double price = i * 50000.0;
                    publish(new Object[]{id, name, price});

                    int progress = (int) (((double) i / total) * 100);
                    setProgress(progress);
                    Thread.sleep(150);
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
                lblStatus.setText("Tải thành công toàn bộ sản phẩm!");
                btnLoad.setEnabled(true);
            }
        };

        worker.addPropertyChangeListener(evt -> {
            if ("progress".equals(evt.getPropertyName())) {
                progressBar.setValue((Integer) evt.getNewValue());
            }
        });

        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProductLoaderFrame().setVisible(true));
    }
}