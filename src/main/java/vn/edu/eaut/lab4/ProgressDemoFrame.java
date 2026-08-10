package vn.edu.eaut.lab4;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProgressDemoFrame extends JFrame {
    private JButton btnStart;
    private JProgressBar progressBar;
    private JLabel lblStatus;

    public ProgressDemoFrame() {
        setTitle("Bài 2 - Mô Phỏng Tiến Trình Tải Dữ Liệu");
        setSize(420, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        btnStart = new JButton("Tải dữ liệu");
        add(btnStart, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        add(progressBar, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        lblStatus = new JLabel("Trạng thái: Sẵn sàng", SwingConstants.CENTER);
        add(lblStatus, gbc);

        btnStart.addActionListener(e -> startProgress());
    }

    private void startProgress() {
        btnStart.setEnabled(false);
        progressBar.setValue(0);
        lblStatus.setText("Trạng thái: Đang kết nối...");

        SwingWorker<Void, Integer> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i <= 100; i++) {
                    publish(i);
                    Thread.sleep(100);
                }
                return null;
            }

            @Override
            protected void process(List<Integer> chunks) {
                int progress = chunks.get(chunks.size() - 1);
                progressBar.setValue(progress);
                lblStatus.setText("Trạng thái: Đang tải dữ liệu... (" + progress + "%)");
            }

            @Override
            protected void done() {
                lblStatus.setText("Trạng thái: Tải dữ liệu hoàn tất!");
                btnStart.setEnabled(true);
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProgressDemoFrame().setVisible(true));
    }
}