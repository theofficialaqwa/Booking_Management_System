import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * One screen of the booking system.
 *
 * Phase 1: the skeleton only - a title bar, a back button that knows its real
 * parent, and an onShow() hook the frame calls when the screen becomes
 * visible. Screens 2-9 fill in later phases.
 *
 * @author Group CSC435
 * @version 2.0
 */
public abstract class Screen extends JPanel
{
    /** The grey-blue the wireframe uses for every block. */
    protected static final Color BLOCK = new Color(197, 208, 218);
    /** A slightly lighter grey, for a block that sits on top of another. */
    protected static final Color CARD = new Color(212, 220, 228);
    protected static final Color INK = new Color(38, 44, 52);
    protected static final Color PAPER = Color.WHITE;

    protected static final Font TITLE = new Font("SansSerif", Font.PLAIN, 20);
    protected static final Font BODY = new Font("SansSerif", Font.PLAIN, 15);
    protected static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);

    /** The window this screen belongs to: navigation and the model. */
    protected final MainFrame app;

    protected Screen(MainFrame app)
    {
        this.app = app;
        setLayout(new BorderLayout(10, 10));
        setBackground(PAPER);
        setBorder(new EmptyBorder(14, 18, 14, 18));
    }

    /** Called by the frame every time this screen is shown. */
    public void onShow() { }

    /** A full-width grey bar with centred text - the wireframe's title block. */
    protected JLabel bar(String text, int height)
    {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(BLOCK);
        label.setForeground(INK);
        label.setFont(TITLE);
        label.setBorder(new EmptyBorder(6, 12, 6, 12));
        label.setPreferredSize(new Dimension(10, height));
        return label;
    }

    /** The "back" button. It knows its real parent instead of a history stack. */
    protected JButton backButton(final String backKey)
    {
        JButton back = new JButton("back");
        back.setFont(SMALL);
        back.setFocusPainted(false);
        back.setOpaque(true);
        back.setBackground(BLOCK);
        back.setPreferredSize(new Dimension(86, 34));

        if (backKey != null)
        {
            back.addActionListener(e -> app.go(backKey));
        }
        return back;
    }

    /** Title bar with the back button underneath it. */
    protected JPanel head(String title, final String backKey)
    {
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(bar(title, 62), BorderLayout.NORTH);

        if (backKey != null)
        {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            row.setOpaque(false);
            row.add(backButton(backKey));
            top.add(row, BorderLayout.SOUTH);
        }
        return top;
    }

    /** Two-decimal ringgit amount. */
    protected String money(double amount)
    {
        return "RM" + String.format("%.2f", amount);
    }

    protected void warn(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Cannot continue",
            JOptionPane.WARNING_MESSAGE);
    }

    protected void say(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Hotel booking",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /** Shorthand for the hotel model - screens never hold their own copy. */
    protected Hotel hotel()
    {
        return app.getHotel();
    }
}
