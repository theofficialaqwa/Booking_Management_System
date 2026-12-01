import javax.swing.*;
import java.awt.*;

/**
 * Screen 1 - Home.
 *
 * The landing page: the hotel banner, a one-line description, and the three
 * ways into the guest side. The room spotlight is drawn as an empty block for
 * now - it needs the room photos, which arrive with the registration screen.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class HomeScreen extends Screen
{
    public HomeScreen(MainFrame app)
    {
        super(app);

        add(buildTop(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    // ---------- layout ----------

    private JPanel buildTop()
    {
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(banner(), BorderLayout.NORTH);

        JLabel about = bar("Jalan Bukit Nusantara, 40450 Shah Alam   -   4 star   -   "
            + "3 floors / 36 rooms   -   Check-in 2:00 p.m.   -   Check-out 12:00 p.m.", 44);
        about.setFont(SMALL);
        top.add(about, BorderLayout.SOUTH);
        return top;
    }

    private JLabel banner()
    {
        java.io.File file = new java.io.File("hotel_banner.png");

        if (file.isFile())
        {
            ImageIcon raw = new ImageIcon(file.getPath());

            if (raw.getIconWidth() > 0)
            {
                int height = 160;
                int width = raw.getIconWidth() * height / raw.getIconHeight();
                Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new JLabel(new ImageIcon(scaled));
            }
        }

        JLabel fallback = new JLabel("TRANSLYVANIA'S HOTEL", SwingConstants.CENTER);
        fallback.setOpaque(true);
        fallback.setBackground(new Color(28, 42, 74));
        fallback.setForeground(Color.WHITE);
        fallback.setFont(new Font("Serif", Font.BOLD, 34));
        fallback.setPreferredSize(new Dimension(900, 150));
        return fallback;
    }

    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);

        JLabel picture = bar("pic 1", 0);
        picture.setPreferredSize(new Dimension(420, 300));
        picture.setMaximumSize(new Dimension(420, 300));

        JLabel description = bar("room description", 0);
        description.setFont(BODY);
        description.setPreferredSize(new Dimension(400, 300));

        JPanel media = new JPanel(new GridLayout(1, 2, 16, 0));
        media.setOpaque(false);
        media.add(picture);
        media.add(description);

        body.add(media, BorderLayout.CENTER);
        body.add(buildMenu(), BorderLayout.EAST);
        return body;
    }

    private JPanel buildMenu()
    {
        JPanel menu = new JPanel(new GridLayout(3, 1, 0, 16));
        menu.setOpaque(false);
        menu.setPreferredSize(new Dimension(280, 300));

        menu.add(bigButton("room availability", MainFrame.AVAIL));
        menu.add(bigButton("register / check-in", MainFrame.REGISTER));
        menu.add(bigButton("check-out", MainFrame.CHECKOUT));
        return menu;
    }

    private JButton bigButton(String text, final String target)
    {
        JButton button = new JButton(text);
        button.setFont(BODY);
        button.setBackground(BLOCK);
        button.setForeground(INK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.addActionListener(e -> app.go(target));
        return button;
    }

    /** Only the way into the admin side; the room counts live on the map screen. */
    private JPanel buildFooter()
    {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);

        JButton admin = new JButton("admin");
        admin.setFont(SMALL);
        admin.setBackground(BLOCK);
        admin.setOpaque(true);
        admin.setFocusPainted(false);
        admin.addActionListener(e -> app.go(MainFrame.ADMIN));

        footer.add(admin);
        return footer;
    }

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        // Nothing to refresh yet: the room spotlight arrives with the photos
        // in phase 3, and the room counts belong on the availability screen.
    }
}
