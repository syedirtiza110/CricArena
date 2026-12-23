
package cricarena.components;

import cricarena.utils.AppColors;
import cricarena.utils.AppFonts;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class HeaderPanel extends JPanel {

    public HeaderPanel(String pageTitle) {

        setLayout(new BorderLayout());
        setBackground(AppColors.WHITE);

        setPreferredSize(new Dimension(1000, 85));

        setBorder(new MatteBorder(
                0, 0, 1, 0, AppColors.BORDER
        ));

        // LEFT SECTION - PAGE TITLE

        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(
                leftPanel, BoxLayout.Y_AXIS
        ));

        leftPanel.setBackground(AppColors.WHITE);
        leftPanel.setBorder(new EmptyBorder(
                15, 25, 15, 10
        ));

        JLabel titleLabel = new JLabel(pageTitle);
        titleLabel.setFont(AppFonts.SUBTITLE);
        titleLabel.setForeground(AppColors.TEXT_DARK);

        JLabel subtitleLabel = new JLabel(
                "Manage your cricket tournament"
        );

        subtitleLabel.setFont(AppFonts.SMALL);
        subtitleLabel.setForeground(AppColors.TEXT_GRAY);

        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(subtitleLabel);

        add(leftPanel, BorderLayout.WEST);


        // RIGHT SECTION

        JPanel rightPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT, 15, 20
                )
        );

        rightPanel.setBackground(AppColors.WHITE);

        // SEARCH FIELD

        JTextField searchField = new JTextField();
        searchField.setPreferredSize(
                new Dimension(210, 38)
        );

        searchField.setFont(AppFonts.REGULAR);
        searchField.setForeground(AppColors.TEXT_DARK);

        searchField.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(AppColors.BORDER, 1, true),
                        new EmptyBorder(5, 10, 5, 10)
                )
        );

        searchField.setToolTipText("Search here...");

        rightPanel.add(searchField);


        // NOTIFICATION BUTTON

        JButton notificationButton = new JButton("♢");

        notificationButton.setFont(
                new Font("Segoe UI Symbol", Font.BOLD, 22)
        );

        notificationButton.setForeground(
                AppColors.DARK_GREEN
        );

        notificationButton.setBackground(
                AppColors.WHITE
        );

        notificationButton.setPreferredSize(
                new Dimension(42, 38)
        );

        notificationButton.setFocusPainted(false);
        notificationButton.setBorderPainted(false);
        notificationButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        rightPanel.add(notificationButton);


        // ADMIN PROFILE

        JPanel profilePanel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER, 8, 0
                )
        );

        profilePanel.setBackground(AppColors.WHITE);

        JLabel profileIcon = new JLabel("A");

        profileIcon.setOpaque(true);
        profileIcon.setBackground(AppColors.DARK_GREEN);
        profileIcon.setForeground(AppColors.GOLD);

        profileIcon.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );

        profileIcon.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        profileIcon.setPreferredSize(
                new Dimension(38, 38)
        );

        JLabel adminName = new JLabel(
                "<html><b>Administrator</b><br>"
                + "<font color='#888888' size='3'>Admin</font></html>"
        );

        adminName.setFont(AppFonts.REGULAR);
        adminName.setForeground(AppColors.TEXT_DARK);

        profilePanel.add(profileIcon);
        profilePanel.add(adminName);

        rightPanel.add(profilePanel);

        add(rightPanel, BorderLayout.EAST);
    }
}
