import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Screen 4 - Check-out.
 *
 * The guest gives an identity card number, the screen finds the booking and
 * shows the slip, and a second click settles it. Cash or card is recorded on
 * the Sale, so the payment method survives into the sales history.
 *
 * The slip is rebuilt (not the guest object) before the booking is removed:
 * checkOut() drops the Customer, and the receipt still needs its name, room
 * and total.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class CheckOutScreen extends Screen
{
    private final JTextField icField = new JTextField();
    private final JRadioButton cashButton = new JRadioButton("Cash", true);
    private final JRadioButton cardButton = new JRadioButton("Card");
    private final ButtonGroup paymentGroup = new ButtonGroup();

    private final JTextArea receiptArea = new JTextArea();
    private final JLabel status = new JLabel(" ");

    private final JButton confirmButton = new JButton("Confirm check-out");

    /** The guest whose slip is on screen, or null when nothing is loaded. */
    private String pendingIc;

    public CheckOutScreen(MainFrame app)
    {
        super(app);

        receiptArea.setEditable(false);
        receiptArea.setFont(MONO);
        receiptArea.setBackground(PAPER);
        receiptArea.setBorder(new EmptyBorder(10, 12, 10, 12));

        add(head("CHECK-OUT", MainFrame.HOME), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    // ---------- layout ----------

    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        body.add(buildTop(), BorderLayout.NORTH);
        body.add(buildReceipt(), BorderLayout.CENTER);
        body.add(buildFooter(), BorderLayout.SOUTH);
        return body;
    }

    private JPanel buildTop()
    {
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(buildSearch(), BorderLayout.NORTH);
        top.add(buildPayment(), BorderLayout.CENTER);
        return top;
    }

    private JPanel buildSearch()
    {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);

        icField.setFont(BODY);
        icField.addActionListener(e -> search());

        JButton search = new JButton("submit");
        search.setFont(BODY);
        search.setBackground(BLOCK);
        search.setOpaque(true);
        search.setFocusPainted(false);
        search.setPreferredSize(new Dimension(130, 34));
        search.addActionListener(e -> search());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 22));
        buttonRow.setOpaque(false);
        buttonRow.add(search);

        row.add(field("Identity Card", icField), BorderLayout.CENTER);
        row.add(buttonRow, BorderLayout.EAST);
        return row;
    }

    private JPanel buildPayment()
    {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        row.setOpaque(false);

        JLabel label = new JLabel("Payment method");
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

        cashButton.addActionListener(e -> refreshPreview());
        cardButton.addActionListener(e -> refreshPreview());

        row.add(label);
        row.add(cashButton);
        row.add(cardButton);
        return row;
    }

    private JPanel buildReceipt()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 8));
        holder.setOpaque(false);
        holder.add(caption("Hotel Receipt"), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(receiptArea);
        scroll.setBorder(new LineBorder(BLOCK, 1));
        holder.add(scroll, BorderLayout.CENTER);
        return holder;
    }

    private JPanel buildFooter()
    {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);

        confirmButton.setFont(BODY);
        confirmButton.setBackground(BLOCK);
        confirmButton.setOpaque(true);
        confirmButton.setFocusPainted(false);
        confirmButton.setPreferredSize(new Dimension(190, 38));
        confirmButton.setEnabled(false);
        confirmButton.addActionListener(e -> confirm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(confirmButton);

        status.setFont(SMALL);
        status.setForeground(INK);

        row.add(status, BorderLayout.WEST);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }

    // ---------- actions ----------

    private String payment()
    {
        return cardButton.isSelected() ? "Card" : "Cash";
    }

    private void search()
    {
        String ic = IdentityCard.clean(icField.getText());

        if (ic.length() == 0) { warn("Please enter the guest's identity card number."); return; }

        Customer guest = hotel().findCustomer(ic);

        if (guest == null)
        {
            pendingIc = null;
            confirmButton.setEnabled(false);
            receiptArea.setText("");
            status.setText("No guest with identity card " + ic + " is checked in.");
            return;
        }

        pendingIc = ic;
        refreshPreview();

        confirmButton.setEnabled(true);
        status.setText("Booking found - " + guest.getName() + ", room "
            + (guest.getRoom().getRoomNo() + 1) + ". Confirm to settle.");
    }

    /** Re-renders the slip; also used when the payment method changes. */
    private void refreshPreview()
    {
        if (pendingIc == null) return;

        Customer guest = hotel().findCustomer(pendingIc);
        if (guest == null) return;

        receiptArea.setText(Receipts.build(guest, payment(), "Still checked in"));
        receiptArea.setCaretPosition(0);
    }

    private void confirm()
    {
        if (pendingIc == null) { warn("Search for the guest first."); return; }

        Customer guest = hotel().findCustomer(pendingIc);

        if (guest == null)
        {
            warn("That guest is no longer checked in.");
            return;
        }

        // Read once: the radios are reset below, so payment() afterwards would
        // always report Cash.
        String method = payment();

        // Built before the booking is removed: the slip needs the guest.
        String slip = Receipts.build(guest, method, "Checked out - settled");

        double total = hotel().checkOut(pendingIc, method);

        if (total < 0)
        {
            warn("Check-out failed - the booking could not be found.");
            return;
        }

        app.save();

        receiptArea.setText(slip);
        receiptArea.setCaretPosition(0);

        pendingIc = null;
        icField.setText("");
        confirmButton.setEnabled(false);
        cashButton.setSelected(true);

        status.setText("Checked out. Total " + money(total)
            + " recorded as " + method + ".");
    }

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        pendingIc = null;
        icField.setText("");
        cashButton.setSelected(true);
        confirmButton.setEnabled(false);
        receiptArea.setText("Enter the guest's identity card number and press submit.");
        status.setText(" ");
    }
}
