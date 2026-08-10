package vn.edu.eaut.lab4;

import javax.swing.*;
import java.awt.*;

public class PrimeSumFrame extends JFrame {
    private JTextField txtN;
    private JButton btnCalculate;
    private JLabel lblResult;
    private JProgressBar progressBar;

    public PrimeSumFrame() {
        setTitle("Bài 3 - Tính Tổng Số Nguyên Tố");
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

        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Nhập N:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        txtN = new JTextField("100000", 12);
        add(txtN, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        btnCalculate = new JButton("Tính tổng SNT");
        add(btnCalculate, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        add(progressBar, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        lblResult = new JLabel("Kết quả: --", SwingConstants.CENTER);
        add(lblResult, gbc);

        btnCalculate.addActionListener(e -> calculate());
    }

    private void calculate() {
        long N;
        try {
            N = Long.parseLong(txtN.getText().trim());
            if (N < 2) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "N phải là số nguyên >= 2!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnCalculate.setEnabled(false);
        lblResult.setText("Đang tính toán...");
        progressBar.setValue(0);

        SwingWorker<Long, Void> worker = new SwingWorker<>() {
            @Override
            protected Long doInBackground() {
                long sum = 0;
                for (long i = 2; i <= N; i++) {
                    if (isPrime(i)) sum += i;
                    int progress = (int) (((double) i / N) * 100);
                    setProgress(progress);
                }
                return sum;
            }

            @Override
            protected void done() {
                try {
                    lblResult.setText("Tổng SNT từ 2 đến " + N + " = " + get());
                } catch (Exception ex) {
                    lblResult.setText("Lỗi tính toán!");
                } finally {
                    btnCalculate.setEnabled(true);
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

    private boolean isPrime(long n) {
        if (n < 2) return false;
        for (long i = 2; i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PrimeSumFrame().setVisible(true));
    }
}