import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

public abstract class Screen extends JPanel
{
    private static final long serialVersionUID = 1L;

    protected static final Color BLOCK = new Color(197, 208, 218);
    protected static final Color CARD = new Color(212, 220, 228);
    protected static final Color EMPTY = new Color(126, 200, 118);
    protected static final Color FULL = new Color(232, 84, 84);
    protected static final Color INK = new Color(38, 44, 52);
    protected static final Color PAPER = Color.WHITE;

    protected static final Font TITLE = new Font("SansSerif", Font.PLAIN, 20);
    protected static final Font BODY = new Font("SansSerif", Font.PLAIN, 15);
    protected static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    protected static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    // not Integer.MAX_VALUE: that overflows BoxLayout's cross-axis maths
    protected static final int WIDE = 4096;

    protected final MainFrame app;

    protected Screen(MainFrame app)
    {
        this.app = app;
        setLayout(new BorderLayout(10, 10));
        setBackground(PAPER);
        setBorder(new EmptyBorder(14, 18, 14, 18));
    }

    public void onShow() { }

    // Blocks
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

    protected String money(double amount)
    {
        return "RM" + String.format("%.2f", amount);
    }

    // Messages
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

    protected void saveReceiptPdf(String receipt, String guestName)
    {
        if (receipt == null || receipt.length() == 0) return;

        File target = PdfWriter.askTarget(this, "Save receipt as PDF",
            "receipt_" + PdfWriter.safeFileName(guestName, "guest") + ".pdf");

        if (target == null) return;

        PdfWriter pdf = new PdfWriter("Hotel receipt - " + guestName);
        pdf.addText(receipt);

        if (pdf.save(target.getAbsolutePath()))
        {
            say("Receipt saved to:\n" + target.getAbsolutePath());
        }
        else
        {
            warn("Could not save " + target.getAbsolutePath());
        }
    }

    // Form
    protected JPanel field(String label, JComponent input)
    {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setOpaque(false);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);

        // without this BoxLayout stretches a one-line field down the column
        box.setMaximumSize(new Dimension(WIDE, 60));

        JLabel text = new JLabel(label);
        text.setFont(BODY);
        text.setForeground(INK);

        box.add(text, BorderLayout.NORTH);
        box.add(input, BorderLayout.CENTER);
        return box;
    }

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

    protected JLabel caption(String text)
    {
        JLabel label = bar(text, 44);
        label.setFont(BODY);
        return label;
    }

    protected String escape(String text)
    {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    protected Hotel hotel()
    {
        return app.getHotel();
    }
}
