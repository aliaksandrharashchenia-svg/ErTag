package com.ertag.ui;

import com.ertag.db.dao.SquareDao;
import com.ertag.model.Square;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Главное окно Swing для работы с исполнителями (square).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-17
 */
@Component
public class SquareFrame {

    private static final Color BG = new Color(0xF0F0F0);
    private static final Color PANEL = new Color(0xE0E0E0);
    private static final Color BORDER = new Color(0xCCCCCC);
    private static final Color TEXT = new Color(0x222222);
    private static final Color ACCENT = new Color(0xD17D00);
    private static final Color TAB_BG = new Color(0xC8E6C9);
    private static final Color RED = Color.RED;

    private final SquareDao squareDao;

    public SquareFrame(SquareDao squareDao) {
        this.squareDao = squareDao;
    }

    public void show() {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Исполнители");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setMinimumSize(new Dimension(800, 500));
            frame.setLocationRelativeTo(null);
            frame.setIconImage(createIcon());

            frame.getContentPane().setBackground(PANEL);
            frame.setLayout(new BorderLayout());

            JPanel topPanel = new JPanel();
            topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
            topPanel.add(createMenuBar());
            topPanel.add(createToolbar());
            frame.add(topPanel, BorderLayout.NORTH);

            frame.add(createTabs(), BorderLayout.CENTER);
            frame.add(createFooter(), BorderLayout.SOUTH);

            frame.setVisible(true);
        });
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu artistMenu = new JMenu("Исполнитель");
        JMenuItem closeItem = new JMenuItem("Закрыть");
        closeItem.addActionListener(e -> System.exit(0));
        artistMenu.add(closeItem);

        JMenu settingsMenu = new JMenu("Настройки");
        JMenuItem settingsItem = new JMenuItem("Настройки...");
        settingsItem.addActionListener(e -> JOptionPane.showMessageDialog(null, "Настройки — пока не реализовано"));
        settingsMenu.add(settingsItem);

        menuBar.add(artistMenu);
        menuBar.add(settingsMenu);
        menuBar.setBackground(PANEL);
        menuBar.setBorder(BorderFactory.createEmptyBorder());
        return menuBar;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        toolbar.setBackground(PANEL);
        toolbar.setBorder(BorderFactory.createEmptyBorder());

        toolbar.add(createIconButton("Новый исполнитель (Ins)", "/icon/new.png"));
        toolbar.add(createIconButton("Изменить (F2)", "/icon/edit.png"));
        toolbar.add(createIconButton("Подробно (Enter)", "/icon/detail.png"));
        toolbar.add(createIconButton("Удалить (Del)", "/icon/delete.png"));

        JTextField searchField = new JTextField(15);
        searchField.setPreferredSize(new Dimension(150, 28));
        toolbar.add(searchField);

        toolbar.add(createIconButton("Найти (Ctrl+F)", "/icon/find.png"));

        return toolbar;
    }

    private JButton createIconButton(String tooltip, String iconPath) {
        JButton button = new JButton();
        button.setToolTipText(tooltip);
        button.setPreferredSize(new Dimension(28, 28));
        button.setFocusPainted(false);
        button.setBackground(new Color(0xE6E6E6));
        button.setBorder(BorderFactory.createLineBorder(BORDER));
        try {
            java.net.URL url = getClass().getResource(iconPath);
            if (url != null) {
                button.setIcon(new ImageIcon(url));
            } else {
                button.setText(tooltip.substring(0, 1));
            }
        } catch (Exception e) {
            button.setText("?");
        }
        return button;
    }

    private JPanel createTabs() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PANEL);

        JPanel tabBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabBar.setBackground(PANEL);
        tabBar.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        JLabel lblArtist = createTabLabel("Исполнитель", true);
        JLabel lblDetail = createTabLabel("Подробно", false);
        lblDetail.setEnabled(false);

        tabBar.add(lblArtist);
        tabBar.add(lblDetail);
        root.add(tabBar, BorderLayout.NORTH);

        CardLayout cardLayout = new CardLayout();
        JPanel content = new JPanel(cardLayout);
        content.setBackground(PANEL);
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel artistWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        artistWrapper.setBackground(TAB_BG);
        artistWrapper.setBorder(BorderFactory.createLineBorder(RED, 1));
        JPanel artistPanel = createArtistPanel();
        artistPanel.setPreferredSize(new Dimension(600, 400));
        artistWrapper.add(artistPanel);

        content.add(artistWrapper, "artist");
        content.add(new JPanel(), "detail");
        root.add(content, BorderLayout.CENTER);

        lblArtist.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(content, "artist");
            }
        });

        lblDetail.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (lblDetail.isEnabled()) {
                    cardLayout.show(content, "detail");
                }
            }
        });

        return root;
    }

    private JLabel createTabLabel(String text, boolean active) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(90, 28));
        label.setMinimumSize(new Dimension(90, 28));
        label.setMaximumSize(new Dimension(90, 28));
        label.setOpaque(true);
        label.setBackground(active ? BG : TAB_BG);
        label.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return label;
    }

    private JPanel createArtistPanel() {
        JPanel artistPanel = new JPanel(new BorderLayout());
        artistPanel.setBackground(TAB_BG);
        artistPanel.setBorder(BorderFactory.createLineBorder(RED, 1));
        artistPanel.add(createTable(), BorderLayout.CENTER);
        return artistPanel;
    }

    private JScrollPane createTable() {
        String[] columns = {"Имя", "Создано"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setGridColor(TAB_BG);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setBackground(PANEL);
        table.getTableHeader().setForeground(TEXT);

        try {
            List<Square> squares = squareDao.getAll();
            for (Square s : squares) {
                model.addRow(new Object[]{s.getName(), s.getCreatedAt() != null ? s.getCreatedAt().toString() : ""});
            }
        } catch (Exception e) {
            System.err.println("Ошибка загрузки исполнителей: " + e.getMessage());
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        return scrollPane;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        footer.setBackground(PANEL);
        footer.setBorder(BorderFactory.createEmptyBorder());

        JButton closeButton = new JButton("Закрыть");
        closeButton.setBackground(ACCENT);
        closeButton.setForeground(Color.BLACK);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> System.exit(0));
        footer.add(closeButton);

        return footer;
    }

    private BufferedImage createIcon() {
        int size = 32;
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(ACCENT);
        g.fillOval(0, 0, size, size);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g.getFontMetrics();
        String text = "Ёtag";
        int textWidth = fm.stringWidth(text);
        g.drawString(text, (size - textWidth) / 2, size / 2 + fm.getAscent() / 2 - 2);
        g.dispose();
        return image;
    }
}