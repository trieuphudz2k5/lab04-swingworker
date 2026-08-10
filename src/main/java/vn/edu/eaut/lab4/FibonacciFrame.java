package vn.edu.eaut.lab4;

import javax.swing.*;
import java.awt.*;
import java.math.BigInteger;
import java.util.List;

public class FibonacciFrame extends JFrame {
    private JTextField txtN;
    private JButton btnCalculate;
    private JTextArea txtResult;
    private JProgressBar progressBar;

    public FibonacciFrame() {
        setTitle("Bài 4 - Dãy Số Fibonacci");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(new JLabel("Số N:"));
        txtN = new JTextField("30", 10);
        btnCalculate = new JButton("Tạo dãy Fibonacci");
        topPanel.add(txtN);
        topPanel.add(btnCalculate);
        add(topPanel, BorderLayout.NORTH);

        txtResult = new JTextArea();
        txtResult.setEditable(false);
        add(new JScrollPane(txtResult), BorderLayout.CENTER);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        add(progressBar, BorderLayout.SOUTH);

        btnCalculate.addActionListener(e -> generate());
    }

    private void generate() {
        int n;
        try {
            n = Integer.parseInt(txtN.getText().trim());
            if (n <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "N phải là số nguyên dương!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnCalculate.setEnabled(false);
        txtResult.setText("");
        progressBar.setValue(0);

        SwingWorker<Void, String> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                BigInteger a = BigInteger.ZERO;
                BigInteger b = BigInteger.ONE;

                for (int i = 1; i <= n; i++) {
                    publish("F(" + i + ") = " + b + "\n");
                    BigInteger temp = a.add(b);
                    a = b;
                    b = temp;

                    int progress = (int) (((double) i / n) * 100);
                    setProgress(progress);
                    Thread.sleep(15);
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String item : chunks) {
                    txtResult.append(item);
                }
            }

            @Override
            protected void done() {
                btnCalculate.setEnabled(true);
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
        SwingUtilities.invokeLater(() -> new FibonacciFrame().setVisible(true));
    }
}