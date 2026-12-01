import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * A screen that has not been built yet.
 *
 * Phase 1 wires up the navigation before any form exists, so screens 5-9 stand
 * in as a labelled grey block. Each later phase replaces one of these with the
 * real screen; when a placeholder is left, the flow is not finished.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class PlaceholderScreen extends Screen
{
    private final String note;

    public PlaceholderScreen(MainFrame app, String title, String backKey, String note)
    {
        super(app);
        this.note = note;

        add(head(title, backKey), BorderLayout.NORTH);
        add(buildBody(title), BorderLayout.CENTER);
    }

    private JPanel buildBody(String title)
    {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(BLOCK);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel text = new JLabel("<html><div style='text-align:center'>"
            + "<b>" + title + "</b><br><br>"
            + "not built yet<br><br>"
            + "<font size='2'>" + note + "</font></div></html>",
            SwingConstants.CENTER);
        text.setFont(BODY);
        text.setForeground(INK);

        body.add(text, BorderLayout.CENTER);
        return body;
    }
}
