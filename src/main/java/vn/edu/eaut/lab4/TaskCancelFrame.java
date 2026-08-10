package vn.edu.eaut.lab4;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TaskCancelFrame extends JFrame {
    private JButton btnStart;
    private JButton btnCancel;
    private JProgressBar progressBar;
    private JLabel lblStatus;
    private SwingWorker<Void, Integer> worker;

    public TaskCancelFrame() {
        setTitle("Bài 6 - Hủy Tác Vụ");
        setSize(450, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnStart = new JButton("Bắt đầu");
        btnCancel = new JButton("Hủy tác vụ");
        btnCancel.setEnabled(false);
        buttonPanel.add(btnStart);
        buttonPanel.add(btnCancel);

        gbc.gridx = 0; gbc.gridy = 0;
        add(buttonPanel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        add(progressBar, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        lblStatus = new JLabel("Trạng thái: Tạm dừng", SwingConstants.CENTER);
        add(lblStatus, gbc);

        btnStart.addActionListener(e -> startTask());
        btnCancel.addActionListener(e -> cancelTask());
    }

    private void startTask() {
        btnStart.setEnabled(false);
        btnCancel.setEnabled(true);
        progressBar.setValue(0);
        lblStatus.setText("Trạng thái: Đang xử lý...");

        worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i <= 100; i++) {
                    if (isCancelled()) break;
                    publish(i);
                    Thread.sleep(100);
                }
                return null;
            }

            @Override
            protected void process(List<Integer> chunks) {
                int p = chunks.get(chunks.size() - 1);
                progressBar.setValue(p);
                lblStatus.setText("Trạng thái: Tiến độ " + p + "%");
            }

            @Override
            protected void done() {
                btnStart.setEnabled(true);
                btnCancel.setEnabled(false);
                if (isCancelled()) {
                    lblStatus.setText("Trạng thái: Tác vụ đã bị hủy!");
                } else {
                    lblStatus.setText("Trạng thái: Tác vụ hoàn thành!");
                }
            }
        };

        worker.execute();
    }

    private void cancelTask() {
        if (worker != null && !worker.isDone()) {
            worker.cancel(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaskCancelFrame().setVisible(true));
    }
}