package vn.edu.eaut.lab4;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

public class App extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JList<String> menuList;

    public App() {
        setTitle("BÁO CÁO LAB 04 - MÔ PHỎNG TÁC VỤ ĐA LUỒNG (SWINGWORKER)");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // =========================================================================
        // 1. CẤU HÌNH GIAO DIỆN TỰ ĐỘNG TO, RÕ NÉT CHO TẤT CẢ COMPONENT (GLOBAL UI)
        // =========================================================================
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Phóng to Font chữ hệ thống lên 15px cho tất cả ô nhập, nút bấm, bảng
        setGlobalFont(new FontUIResource("Segoe UI", Font.PLAIN, 15));

        // Tăng đệm lề cho Nút bấm & Ô nhập liệu tự động cao và rộng hơn
        UIManager.put("Button.margin", new Insets(8, 16, 8, 16));
        UIManager.put("TextField.margin", new Insets(6, 10, 6, 10));
        UIManager.put("Table.rowHeight", 28); // Tăng chiều cao dòng bảng dữ liệu

        JPanel rootPanel = new JPanel(new BorderLayout());

        // =========================================================================
        // 2. THANH HEADER TRÊN CÙNG
        // =========================================================================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 118, 210)); // Màu Xanh Dương đậm hiện đại
        headerPanel.setPreferredSize(new Dimension(getWidth(), 55));
        headerPanel.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel lblTitle = new JLabel("BÁO CÁO THỰC HÀNH LAB 04 - SWINGWORKER", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.CENTER);

        rootPanel.add(headerPanel, BorderLayout.NORTH);

        // =========================================================================
        // 3. THANH DANH SÁCH BÀI TẬP BÊN TRÁI (SIDEBAR)
        // =========================================================================
        String[] menuItems = {
            "  Bài 1: Đếm ngược",
            "  Bài 2: Tải dữ liệu (Demo)",
            "  Bài 3: Tính tổng số nguyên tố",
            "  Bài 4: Tạo dãy Fibonacci",
            "  Bài 5: Đếm dòng File",
            "  Bài 6: Hủy tác vụ",
            "  Bài 7: Tìm từ khóa trong File",
            "  Bài 8: Thống kê điểm SV (CSV)",
            "  Bài 9: Tải danh sách SP",
            "  Bài 10: Quản lý sản phẩm (CSV)"
        };

        menuList = new JList<>(menuItems);
        menuList.setFont(new Font("Segoe UI", Font.BOLD, 14));
        menuList.setFixedCellHeight(48); // Tăng chiều cao mỗi dòng menu
        menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuList.setSelectedIndex(0);
        menuList.setBackground(new Color(245, 247, 250));
        menuList.setSelectionBackground(new Color(25, 118, 210));
        menuList.setSelectionForeground(Color.WHITE);

        JScrollPane scrollMenu = new JScrollPane(menuList);
        scrollMenu.setPreferredSize(new Dimension(260, 0)); // Tăng độ rộng Sidebar
        scrollMenu.setBorder(new MatteBorder(0, 0, 0, 1, new Color(210, 215, 220)));

        rootPanel.add(scrollMenu, BorderLayout.WEST);

        // =========================================================================
        // 4. KHUNG NỘI DUNG CHÍNH BÊN PHẢI (CARDLAYOUT)
        // =========================================================================
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(Color.WHITE);

        // Nhúng 10 bài tập vào và bọc thêm khoảng trống (Padding)
        mainContentPanel.add(wrapInPadding(new CountdownFrame().getContentPane()), "0");
        mainContentPanel.add(wrapInPadding(new ProgressDemoFrame().getContentPane()), "1");
        mainContentPanel.add(wrapInPadding(new PrimeSumFrame().getContentPane()), "2");
        mainContentPanel.add(wrapInPadding(new FibonacciFrame().getContentPane()), "3");
        mainContentPanel.add(wrapInPadding(new FileLineCounterFrame().getContentPane()), "4");
        mainContentPanel.add(wrapInPadding(new TaskCancelFrame().getContentPane()), "5");
        mainContentPanel.add(wrapInPadding(new FileSearchFrame().getContentPane()), "6");
        mainContentPanel.add(wrapInPadding(new StudentScoreFrame().getContentPane()), "7");
        mainContentPanel.add(wrapInPadding(new ProductLoaderFrame().getContentPane()), "8");
        mainContentPanel.add(wrapInPadding(new ProductManagerFrame().getContentPane()), "9");

        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        // Sự kiện chuyển đổi bài
        menuList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int index = menuList.getSelectedIndex();
                if (index >= 0) {
                    cardLayout.show(mainContentPanel, String.valueOf(index));
                }
            }
        });

        add(rootPanel);
    }

    // Hàm hỗ trợ bọc thêm viền trong cho từng giao diện bài tập
    private JPanel wrapInPadding(Container content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(new EmptyBorder(20, 25, 20, 25));
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    // Hàm thiết lập Font chữ toàn cục cho mọi component trong Swing
    private static void setGlobalFont(FontUIResource fontUIResource) {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, fontUIResource);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}