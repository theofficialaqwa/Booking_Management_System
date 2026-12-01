import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Screen 7 - My stay.
 *
 * What a signed-in guest gets for creating an account: their own booking, the
 * slip for it, and the ability to settle it without queueing at the desk.
 *
 * The stay is found by identity card, which is how check-out already works, so
 * this screen cannot disagree with the desk about who holds which room.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class MyStayScreen extends Screen
{
    private final JLabel heading = new JLabel(" ");
    private final JTextArea stayArea = new JTextArea();

    private final JRadioButton cashButton = new JRadioButton("Cash", true);
    private final JRadioButton cardButton = new JRadioButton("Card");
    private final ButtonGroup paymentGroup = new ButtonGroup();

    private final JButton bookButton = new JButton("book a room");
    private final JButton checkOutButton = new JButton("check out");
    private final JLabel status = new JLabel(" ");

    public MyStayScreen(MainFrame app)
    {
        super(app);

        stayArea.setEditable(false);
        stayArea.setFont(MONO);
        stayArea.setBackground(PAPER);
        stayArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        add(head("MY STAY", MainFrame.HOME), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    // ---------- layout ----------

    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildSide(), BorderLayout.WEST);
        body.add(buildStay(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildSide()
    {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(280, 0));

        heading.setFont(BODY);
        heading.setForeground(INK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(heading);
        side.add(Box.createVerticalStrut(20));

        style(bookButton);
        bookButton.addActionListener(e -> app.go(MainFrame.REGISTER));
        side.add(bookButton);
        side.add(Box.createVerticalStrut(20));

        side.add(paymentRow());
        side.add(Box.createVerticalStrut(14));

        style(checkOutButton);
        checkOutButton.addActionListener(e -> settle());
        side.add(checkOutButton);
        side.add(Box.createVerticalStrut(16));

        status.setFont(SMALL);
        status.setForeground(INK);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(status);

        side.add(Box.createVerticalGlue());
        return side;
    }

    private void style(JButton button)
    {
        button.setFont(BODY);
        button.setBackground(BLOCK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(240, 44));
        button.setMinimumSize(new Dimension(240, 44));
        button.setMaximumSize(new Dimension(WIDE, 44));
    }

    private JPanel paymentRow()
    {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(WIDE, 30));

        JLabel label = new JLabel("Pay by");
        label.setFont(BODY);
        label.setForeground(INK);

        cashButton.setFont(BODY);
        cashButton.setOpaque(false);
        cashButton.setFocusPainted(false);
        cardButton.setFont(BODY);
        cardButton.setOpaque(false);
        cardButton.setFocusPainted(false);

        paymentGroup.add(cashButton);
        paymentGroup.add(cardButton);

        cashButton.addActionListener(e -> showSlip());
        cardButton.addActionListener(e -> showSlip());

        row.add(label);
        row.add(cashButton);
        row.add(cardButton);
        return row;
    }

    private JPanel buildStay()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 8));
        holder.setOpaque(false);
        holder.add(caption("CURRENT STAY"), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(stayArea);
        scroll.setBorder(new LineBorder(BLOCK, 1));
        holder.add(scroll, BorderLayout.CENTER);
        return holder;
    }

    // ---------- actions ----------

    private String payment()
    {
        return cardButton.isSelected() ? "Card" : "Cash";
    }

    /** The stay the signed-in guest holds, or null. */
    private Customer guest()
    {
        Account account = app.currentAccount();
        return (account == null) ? null : hotel().findCustomer(account.getIc());
    }

    private void showSlip()
    {
        Customer guest = guest();
        if (guest == null) return;

        stayArea.setText(Receipts.build(guest, payment(), "Still checked in"));
        stayArea.setCaretPosition(0);
    }

    private void settle()
    {
        Customer guest = guest();

        if (guest == null)
        {
            warn("You have no stay to check out.");
            return;
        }

        // Read once: the radios are reset by the refresh below.
        String method = payment();
        String slip = Receipts.build(guest, method, "Checked out - settled");

        double total = hotel().checkOut(guest.getNoIc(), method);

        if (total < 0)
        {
            warn("Check-out failed - the booking could not be found.");
            return;
        }

        app.save();

        stayArea.setText(slip);
        stayArea.setCaretPosition(0);

        checkOutButton.setEnabled(false);
        cashButton.setSelected(true);
        cashButton.setEnabled(false);
        cardButton.setEnabled(false);

        status.setText("<html>Checked out. " + money(total)
            + " recorded as " + method + ".</html>");
    }

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        Account account = app.currentAccount();

        if (account == null)
        {
            // this screen belongs to a session; without one it is not a page
            app.go(MainFrame.SIGN_IN);
            return;
        }

        heading.setText("<html>Signed in as <b>" + escape(account.getName())
            + "</b><br><font size='2'>" + account.getIc() + "</font></html>");
        status.setText(" ");
        cashButton.setSelected(true);
        refresh();
    }

    private void refresh()
    {
        Customer guest = guest();

        if (guest == null)
        {
            stayArea.setText("You have no room booked at the moment.\n\n"
                + "Use \"book a room\" to reserve one - as a Member you pay 10% less.");
            stayArea.setCaretPosition(0);

            checkOutButton.setEnabled(false);
            cashButton.setEnabled(false);
            cardButton.setEnabled(false);
            return;
        }

        checkOutButton.setEnabled(true);
        cashButton.setEnabled(true);
        cardButton.setEnabled(true);

        showSlip();
    }
}
