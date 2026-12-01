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
    /** The wireframe's two room states: a free room and a taken one. */
    protected static final Color EMPTY = new Color(126, 200, 118);
    protected static final Color FULL = new Color(232, 84, 84);
    protected static final Color INK = new Color(38, 44, 52);
    protected static final Color PAPER = Color.WHITE;

    protected static final Font TITLE = new Font("SansSerif", Font.PLAIN, 20);
    protected static final Font BODY = new Font("SansSerif", Font.PLAIN, 15);
    protected static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    protected static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    /**
     * A "fill the width" cap for BoxLayout. Integer.MAX_VALUE overflows its
     * cross-axis arithmetic: strips render half width and children come out
     * centred instead of stretched.
     */
    protected static final int WIDE = 4096;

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

    /** Label above an input, the way every wireframe form is drawn. */
    protected JPanel field(String label, JComponent input)
    {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);

        // BoxLayout would otherwise stretch a one-line field down the column
        box.setMaximumSize(new Dimension(WIDE, 60));

        JLabel text = new JLabel(label);
        text.setFont(BODY);
        text.setForeground(INK);

        box.add(text, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);
        return box;
    }

    /**
     * A grey picture block. Shows the room type's photograph when the file
     * exists, otherwise the placeholder - and always prints the file it is
     * waiting for, so supplying the picture is obvious.
     */
    protected JPanel photo(String type, int width, int height)
    {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(true);
        holder.setBackground(BLOCK);
        holder.setPreferredSize(new Dimension(width, height));

        Image image = RoomPhotos.load(type);

        if (image != null)
        {
            holder.add(new JLabel(new ImageIcon(
                image.getScaledInstance(width, height, Image.SCALE_SMOOTH))), BorderLayout.CENTER);
        }
        else
        {
            JLabel placeholder = new JLabel("<html><div style='text-align:center'>"
                + "pic 1<br><font size='2'>" + escape(RoomPhotos.path(type))
                + "</font></div></html>", SwingConstants.CENTER);
            placeholder.setForeground(INK);
            placeholder.setFont(BODY);
            holder.add(placeholder, BorderLayout.CENTER);
        }
        return holder;
    }

    /** A grey text block with a caption - the wireframe's description panels. */
    protected JLabel caption(String text)
    {
        JLabel label = bar(text, 44);
        label.setFont(BODY);
        return label;
    }

    /** So a file path or a guest name cannot break an HTML label. */
    protected String escape(String text)
    {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Shorthand for the hotel model - screens never hold their own copy. */
    protected Hotel hotel()
    {
        return app.getHotel();
    }
}
