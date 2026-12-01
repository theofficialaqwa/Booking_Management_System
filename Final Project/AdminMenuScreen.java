import javax.swing.*;
import java.awt.*;

/**
 * Screen 6 - Admin menu.
 *
 * Three big cards, one per admin module, exactly as the wireframe draws them.
 * Reached only through the password screen; if the session is not unlocked the
 * screen bounces straight back to it.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class AdminMenuScreen extends Screen
{
    public AdminMenuScreen(MainFrame app)
    {
        super(app);

        add(head("ADMIN MENU", MainFrame.HOME), BorderLayout.NORTH);
        add(buildCards(), BorderLayout.CENTER);
    }

    private JPanel buildCards()
    {
        JPanel cards = new JPanel(new GridLayout(1, 3, 18, 0));
        cards.setOpaque(false);

        cards.add(card("ROOM DATA", MainFrame.ROOM_DATA));
        cards.add(card("CUSTOMER DATA", MainFrame.CUSTOMER_DATA));
        cards.add(card("REPORT SUMMARY", MainFrame.SUMMARY));
        return cards;
    }

    private JButton card(String text, final String target)
    {
        JButton button = new JButton(text);
        button.setFont(TITLE);
        button.setBackground(BLOCK);
        button.setForeground(INK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        button.addActionListener(e -> app.go(target));
        return button;
    }

    @Override
    public void onShow()
    {
        if (!app.isAdminUnlocked())
        {
            app.go(MainFrame.SIGN_IN);
        }
    }
}
