import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Random;

public class HomeScreen extends Screen
{
    private static final long serialVersionUID = 1L;

    private final CardLayout actions = new CardLayout();
    private final JPanel actionCard = new JPanel(actions);
    private final JLabel whoLabel = new JLabel(" ");
    private final JPanel pictureHolder = new JPanel(new BorderLayout());
    private final JLabel description = new JLabel(" ", SwingConstants.CENTER);
    private final Random random = new Random();

    public HomeScreen(MainFrame app)
    {
        super(app);

        actionCard.setOpaque(false);
        actionCard.add(buildGuest(), "signedOut");
        actionCard.add(buildSignedIn(), "signedIn");

        add(buildTop(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    // Layout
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
        File file = new File("hotel_banner.png");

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

        JLabel fallback = new JLabel("TRANSYLVANIA'S HOTEL", SwingConstants.CENTER);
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

        pictureHolder.setOpaque(true);
        pictureHolder.setBackground(BLOCK);
        pictureHolder.setPreferredSize(new Dimension(420, 300));

        description.setOpaque(true);
        description.setBackground(BLOCK);
        description.setForeground(INK);
        description.setFont(BODY);
        description.setPreferredSize(new Dimension(400, 300));

        JPanel media = new JPanel(new GridLayout(1, 2, 16, 0));
        media.setOpaque(false);
        media.add(pictureHolder);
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

    // Buttons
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

    // Refresh
    @Override
    public void onShow()
    {
        spotlight();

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

    // Spotlight
    private void spotlight()
    {
        String[] types = hotel().getRoomTypes();
        if (types.length == 0) return;

        String type = types[random.nextInt(types.length)];

        pictureHolder.removeAll();
        pictureHolder.add(photo(type, 420, 300), BorderLayout.CENTER);
        pictureHolder.revalidate();
        pictureHolder.repaint();

        int free = hotel().countAvailable(type);
        int total = free + hotel().countBooked(type);

        description.setText("<html><div style='text-align:center'>"
            + "<b>" + escape(type) + "</b><br><br>"
            + money(hotel().priceOf(type)) + " per night<br><br>"
            + free + " of " + total + " rooms available<br><br>"
            + "<font size='2'>&larr; room description</font></div></html>");
    }
}
