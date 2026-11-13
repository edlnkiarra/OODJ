package gui;

import model.User;

import javax.swing.*;
import java.awt.*;

/**
 * One dashboard window for ANY role. The sidebar menu is built automatically
 * from user.getMenuOptions(), so we only need ONE DashboardFrame class
 * instead of 6 separate dashboard classes (Polymorphism).
 */
public class DashboardFrame extends JFrame {
    private final User user;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);

    public DashboardFrame(User user) {
        super("SDAMS - " + user.getRole() + " : " + user.getName());
        this.user = user;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        add(buildSidebar(), BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);
    }

    /** Sidebar with the user's name/role on top, one button per menu item, then Logout. */
    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(33, 47, 61));
        side.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        side.setPreferredSize(new Dimension(220, 0));

        JLabel header = new JLabel("<html><b>" + user.getName() + "</b><br><small>"
                + user.getRole() + "</small></html>");
        header.setForeground(Color.WHITE);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(header);
        side.add(Box.createVerticalStrut(20));

        // One menu button per item in getMenuOptions(). Each button shows a
        // placeholder panel in the content area for now; a teammate will
        // replace placeholder(...) with their real feature panel later.
        for (String menuItem : user.getMenuOptions()) {
            contentArea.add(placeholder(menuItem), menuItem);

            JButton button = menuButton(menuItem);
            button.addActionListener(e -> cardLayout.show(contentArea, menuItem));
            side.add(button);
            side.add(Box.createVerticalStrut(6));
        }

        side.add(Box.createVerticalGlue());

        JButton logoutButton = menuButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        side.add(logoutButton);

        return side;
    }

    private JButton menuButton(String text) {
        JButton b = new JButton(text);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(220, 36));
        return b;
    }

    /** Temporary content until the real feature panel is built. */
    private JPanel placeholder(String menuItem) {
        JPanel p = new JPanel(new BorderLayout());
        JLabel label = new JLabel(menuItem + " - panel not built yet", SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(18f));
        p.add(label, BorderLayout.CENTER);
        return p;
    }
}