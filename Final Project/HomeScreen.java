import javax.swing.*;
import java.awt.*;

/**
 * Screen 1 - Home.
 *
 * The landing page: the hotel banner, a one-line description, and the ways into
 * the rest of the app. Those change with who is signed in - a visitor gets sign
 * in / sign up, a guest gets their name and a way out.
 *
 * The room spotlight waits for the photos (images/README.md says how to name
 * them); the room counts live on the availability screen, not here.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class HomeScreen extends Screen
{
    private final CardLayout actions = new CardLayout();
    private final JPanel actionCard = new JPanel(actions);
    private final JLabel whoLabel = new JLabel(" ");

    public HomeScreen(MainFrame app)
    {
        super(app);

        actionCard.setOpaque(false);
        actionCard.add(buildGuest(), "signedOut");
        actionCard.add(buildSignedIn(), "signedIn");

        add(buildTop(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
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

        JLabel description = bar("room description", 0);
        description.setFont(BODY);
        description.setPreferredSize(new Dimension(400, 300));

        JPanel media = new JPanel(new GridLayout(1, 2, 16, 0));
        media.setOpaque(false);
        media.add(picture);
        media.add(description);

        JPanel column = new JPanel(new BorderLayout(0, 12));
        column.setOpaque(false);
        column.setPreferredSize(new Dimension(280, 300));
        column.add(whoLabel, BorderLayout.NORTH);
        column.add(actionCard, BorderLayout.CENTER);

        body.add(media, BorderLayout.CENTER);
        body.add(column, BorderLayout.EAST);
        return body;
    }

    /** What a visitor sees: get in, or look around. */
    private JPanel buildGuest()
    {
        JPanel panel = buttons();
        panel.add(Box.createVerticalGlue());
        addButton(panel, "room availability", MainFrame.AVAIL);
        addButton(panel, "register / check-in", MainFrame.REGISTER);
        addButton(panel, "check-out", MainFrame.CHECKOUT);
        addButton(panel, "sign in", MainFrame.SIGN_IN);
        addButton(panel, "sign up", MainFrame.SIGN_UP);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    /** What a signed-in guest sees: the same desk, plus a way out. */
    private JPanel buildSignedIn()
    {
        JPanel panel = buttons();
        panel.add(Box.createVerticalGlue());
        addButton(panel, "my stay", MainFrame.MY_STAY);
        addButton(panel, "room availability", MainFrame.AVAIL);
        addButton(panel, "register / check-in", MainFrame.REGISTER);
        addButton(panel, "check-out", MainFrame.CHECKOUT);
        addButton(panel, "sign out", null);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel buttons()
    {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    /** One grey button, "sign out" being the only one with no destination. */
    private void addButton(JPanel panel, String text, final String target)
    {
        JButton button = new JButton(text);
        button.setFont(BODY);
        button.setBackground(BLOCK);
        button.setForeground(INK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(260, 56));
        button.setMinimumSize(new Dimension(260, 56));
        button.setMaximumSize(new Dimension(WIDE, 56));

        if (target == null)
        {
            button.addActionListener(e -> app.signOut());
        }
        else
        {
            button.addActionListener(e -> app.go(target));
        }

        panel.add(button);
        panel.add(Box.createVerticalStrut(10));
    }

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        Account account = app.currentAccount();

        if (account == null)
        {
            whoLabel.setText(" ");
            actions.show(actionCard, "signedOut");
        }
        else
        {
            whoLabel.setText("<html>Signed in as <b>" + escape(account.getName()) + "</b></html>");
            actions.show(actionCard, "signedIn");
        }
    }
}
