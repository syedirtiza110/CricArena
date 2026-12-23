
package cricarena.components;

import cricarena.utils.AppColors;
import cricarena.utils.AppFonts;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SidebarPanel extends JPanel {

    public SidebarPanel() {

        setLayout(new BorderLayout());
        setBackground(AppColors.DARK_GREEN);

        setPreferredSize(new Dimension(245, 700));

        // Logo Section
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBackground(AppColors.DARK_GREEN);
        logoPanel.setBorder(new EmptyBorder(30, 22, 25, 15));

        JLabel logo = new JLabel("CRICARENA");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 23));
        logo.setForeground(AppColors.GOLD);

        JLabel tagline = new JLabel("CRICKET TOURNAMENT");
        tagline.setFont(AppFonts.SMALL);
        tagline.setForeground(Color.WHITE);

        logoPanel.add(logo);
        logoPanel.add(Box.createVerticalStrut(7));
        logoPanel.add(tagline);

        add(logoPanel, BorderLayout.NORTH);

        // Navigation Section
        JPanel navigationPanel = new JPanel();
        navigationPanel.setLayout(
                new BoxLayout(navigationPanel, BoxLayout.Y_AXIS)
        );
        navigationPanel.setBackground(AppColors.DARK_GREEN);
        navigationPanel.setBorder(
                new EmptyBorder(10, 12, 10, 12)
        );

        addMenuButton(navigationPanel, "Dashboard", "⌂", true);
        addMenuButton(navigationPanel, "Teams", "♟", false);
        addMenuButton(navigationPanel, "Matches", "◷", false);
        addMenuButton(navigationPanel, "Results", "✓", false);
        addMenuButton(navigationPanel, "Points Table", "▤", false);
        addMenuButton(navigationPanel, "Tournament Winner", "★", false);

        add(navigationPanel, BorderLayout.CENTER);

        // Bottom Section
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(
                bottomPanel, BoxLayout.Y_AXIS
        ));
        bottomPanel.setBackground(AppColors.DARK_GREEN);
        bottomPanel.setBorder(
                new EmptyBorder(10, 20, 25, 20)
        );

        JLabel footer = new JLabel("CricArena v1.0");
        footer.setFont(AppFonts.SMALL);
        footer.setForeground(new Color(190, 210, 195));

        bottomPanel.add(footer);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void addMenuButton(
            JPanel panel,
            String text,
            String icon,
            boolean active
    ) {

        JButton button = new JButton(icon + "    " + text);

        button.setFont(AppFonts.NAVIGATION);

        button.setForeground(
                active ? AppColors.DARK_GREEN : Color.WHITE
        );

        button.setBackground(
                active ? AppColors.GOLD : AppColors.DARK_GREEN
        );

        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 48
        ));

        button.setPreferredSize(new Dimension(210, 48));

        button.setFocusPainted(false);
        button.setBorder(
                new EmptyBorder(10, 15, 10, 10)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setOpaque(true);
        button.setBorderPainted(false);

        panel.add(button);
        panel.add(Box.createVerticalStrut(8));
    }
}
