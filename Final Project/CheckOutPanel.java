import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

/**
 * Module 3 - Checkout &amp; Receipt.
 * The cashier types the guest's IC number, the receipt is built from the
 * matching booking, and the payment is taken. Port of the old Checkout().
 *
 * IC number first, on purpose: with 36 rooms a list of guests gets crowded, and
 * a front desk already knows which guest is standing there. Nothing else on this
 * tab can be used until a valid IC number has been entered and found.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class CheckOutPanel extends JPanel
{
    private Hotel hotel;
    private MainFrame main;

    private JTextField icField;
    private JLabel lookupLabel;
    private JTextArea receiptArea;
    private JRadioButton cashRadio;
    private JRadioButton cardRadio;
    private JLabel messageLabel;
    private JButton previewButton;
    private JButton pdfButton;
    private JButton payButton;

    /** The guest whose receipt is on screen, or null when nobody is loaded. */
    private Customer current;

    public CheckOutPanel(Hotel hotel, MainFrame main)
    {
        this.hotel = hotel;
        this.main = main;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildLookup(), BorderLayout.NORTH);
        add(buildReceipt(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        refresh();
    }

    // ---------------- building the screen ----------------

    private JPanel buildLookup()
    {
        JPanel panel = new JPanel(new BorderLayout(8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Find the guest by IC number"));

        JPanel row = new JPanel(new BorderLayout(8, 6));

        icField = new JTextField();
        icField.setToolTipText("The 12-digit IC number of a customer who is checked in");
        icField.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        icField.addActionListener(e -> findCustomer());      // Enter key searches

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> findCustomer());

        row.add(new JLabel("IC number (12 digits)"), BorderLayout.WEST);
        row.add(icField, BorderLayout.CENTER);
        row.add(searchButton, BorderLayout.EAST);

        lookupLabel = new JLabel(" ");
        lookupLabel.setFont(lookupLabel.getFont().deriveFont(Font.PLAIN, 11f));

        panel.add(row, BorderLayout.CENTER);
        panel.add(lookupLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReceipt()
    {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Hotel receipt"));

        receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        panel.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildButtons()
    {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));

        JPanel payment = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        payment.setBorder(BorderFactory.createTitledBorder("Payment method"));
        cashRadio = new JRadioButton("Cash", true);
        cardRadio = new JRadioButton("Card");
        ButtonGroup group = new ButtonGroup();
        group.add(cashRadio);
        group.add(cardRadio);
        cashRadio.addActionListener(e -> showCurrent());
        cardRadio.addActionListener(e -> showCurrent());
        payment.add(cashRadio);
        payment.add(cardRadio);

        messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(150, 0, 0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        previewButton = new JButton("Preview");
        previewButton.addActionListener(e -> printReceipt());
        pdfButton = new JButton("Save receipt as PDF");
        pdfButton.addActionListener(e -> saveReceiptPdf());
        payButton = new JButton("Check Out and Pay");
        payButton.addActionListener(e -> doCheckOut());
        buttons.add(previewButton);
        buttons.add(pdfButton);
        buttons.add(payButton);

        bottom.add(payment, BorderLayout.WEST);
        bottom.add(messageLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);
        return bottom;
    }

    // ---------------- behaviour ----------------

    /**
     * Called by MainFrame whenever the data changes. The guest on screen is
     * looked up again from the IC field, so a price edit or another check-in
     * cannot leave a stale receipt showing.
     */
    public void refresh()
    {
        int count = hotel.getCustomerCount();
        lookupLabel.setText(count == 0
            ? "No customer is checked in yet - use the Check In tab first."
            : count + " customer(s) currently checked in. Type the IC number and press Search.");

        String ic = icField.getText().trim();
        Customer still = (ic.length() == 0) ? null : hotel.findCustomer(ic);

        if (still == null)
        {
            current = null;
            setActionsEnabled(false);

            if (receiptArea.getText().trim().length() == 0)
            {
                receiptArea.setText(emptyHint());
            }
            return;
        }

        current = still;
        setActionsEnabled(true);
        showCurrent();
    }

    /** Used by the Check In tab right after a booking: fill the IC and load it. */
    public void selectCustomer(String noIc)
    {
        icField.setText(noIc);
        findCustomer();
    }

    /** Searches for the IC in the field and loads that guest's receipt. */
    private void findCustomer()
    {
        String ic = icField.getText().trim();

        if (ic.length() == 0)
        {
            current = null;
            setActionsEnabled(false);
            receiptArea.setText(emptyHint());
            message("Please enter the IC number of the guest who is checking out.");
            return;
        }

        if (!ic.matches("[0-9]{12}"))
        {
            current = null;
            setActionsEnabled(false);
            receiptArea.setText("");
            message("IC number must be exactly 12 digits.");
            return;
        }

        Customer found = hotel.findCustomer(ic);

        if (found == null)
        {
            current = null;
            setActionsEnabled(false);
            receiptArea.setText("");
            message("No customer with IC " + ic + " is checked in.");
            return;
        }

        current = found;
        setActionsEnabled(true);
        message(" ");
        info("Found: " + found.getName() + " (" + found.getCustomerType() + ")"
            + " - " + found.getRoom().getType()
            + ", Room " + (found.getRoom().getRoomNo() + 1));
        showCurrent();
    }

    private void showCurrent()
    {
        if (current == null)
        {
            receiptArea.setText(emptyHint());
            return;
        }
        receiptArea.setText(buildReceipt(current, paymentMethod()));
        receiptArea.setCaretPosition(0);
    }

    private Customer selectedCustomer()
    {
        return current;
    }

    private String emptyHint()
    {
        return "\n     Type the guest's IC number above and press Search.\n\n"
             + "     The itemised receipt appears here, then Check Out and Pay\n"
             + "     frees the room and records the sale.";
    }

    private void setActionsEnabled(boolean enabled)
    {
        payButton.setEnabled(enabled);
        previewButton.setEnabled(enabled);
        pdfButton.setEnabled(enabled);
    }

    private String paymentMethod()
    {
        return cashRadio.isSelected() ? "Cash" : "Card";
    }

    private String buildReceipt(Customer customer, String method)
    {
        Room room = customer.getRoom();
        String line = "------------------------------------------------\n";

        String text = "";
        text = text + "                HOTEL RECEIPT\n";
        text = text + line;
        text = text + "Customer name  : " + customer.getName() + "\n";
        text = text + "IC number      : " + customer.getNoIc() + "\n";
        text = text + "Customer type  : " + customer.getCustomerType() + "\n";
        text = text + "Floor / room   : " + (room.getFloor() + 1) + " / " + (room.getRoomNo() + 1) + "\n";
        text = text + "Room type      : " + room.getType() + "\n";
        text = text + "Price / night  : RM" + String.format("%.2f", room.getPrice()) + "\n";
        text = text + "Duration       : " + customer.getDayIn() + " night(s)\n";
        text = text + line;
        text = text + "Subtotal       : RM" + String.format("%.2f", customer.subtotal()) + "\n";

        // a member pays less than the subtotal - show the difference, or the
        // receipt looks like it cannot add up
        if (customer.discount() > 0.001)
        {
            text = text + "Discount " + Math.round(customer.discountRate() * 100) + "%   : -RM"
                 + String.format("%.2f", customer.discount()) + "\n";
        }

        text = text + "TOTAL          : RM" + String.format("%.2f", customer.calcTotal()) + "\n";
        text = text + "Payment method : " + method + "\n";
        text = text + line;
        text = text + "     Thank you for staying with us!\n";
        return text;
    }

    private void doCheckOut()
    {
        Customer customer = selectedCustomer();

        if (customer == null)
        {
            message("Enter the IC number and press Search first.");
            return;
        }

        String receipt = buildReceipt(customer, paymentMethod());
        double total = hotel.checkOut(customer.getNoIc(), paymentMethod());

        if (total < 0)
        {
            message("Checkout failed, please try again.");
            return;
        }

        // the guest has left: clear the search and lock the buttons again,
        // but keep the receipt on screen as the proof of the sale
        current = null;
        icField.setText("");
        refresh();
        receiptArea.setText(receipt);
        receiptArea.setCaretPosition(0);

        info("Paid by " + paymentMethod() + ": RM" + String.format("%.2f", total)
            + " - " + customer.getName() + " has checked out.");

        // the sale is money: it goes to disk now, not when someone remembers
        if (main != null) main.saveQuietly();
    }

    private void printReceipt()
    {
        String text = receiptArea.getText();

        if (current == null || text.trim().length() == 0)
        {
            message("There is no receipt to print. Search the IC number first.");
            return;
        }

        // a preview dialog - the PDF button is the part that saves a real file
        JTextArea preview = new JTextArea(text);
        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(preview),
            "Receipt preview", JOptionPane.PLAIN_MESSAGE);
    }

    /**
     * Saves the receipt on screen as a PDF. No printer and no extra library:
     * PdfWriter writes the file itself.
     */
    private void saveReceiptPdf()
    {
        if (receiptArea.getText().trim().length() == 0)
        {
            message("There is no receipt to save. Search the IC number first.");
            return;
        }

        Customer customer = selectedCustomer();
        String guest = (customer == null) ? "guest" : PdfWriter.safeFileName(customer.getName(), "guest");

        File target = PdfWriter.askTarget(this, "Save receipt as PDF",
            "receipt_" + guest + ".pdf");

        if (target == null) return;

        if (writeReceiptPdf(target))
        {
            info("Receipt saved: " + target.getName());
        }
        else
        {
            message("Could not save " + target.getAbsolutePath());
        }
    }

    /**
     * Writes whatever receipt is in the panel to target.
     * Not private, so the test harness can check the file without a dialog.
     */
    public boolean writeReceiptPdf(File target)
    {
        if (target == null) return false;

        String text = receiptArea.getText();
        if (text.trim().length() == 0) return false;

        Customer customer = selectedCustomer();
        String guest = (customer == null) ? "guest" : PdfWriter.safeFileName(customer.getName(), "guest");

        PdfWriter pdf = new PdfWriter("Hotel receipt - " + guest);
        pdf.addText(text);

        return pdf.save(target.getAbsolutePath());
    }

    private void message(String text)
    {
        messageLabel.setForeground(new Color(150, 0, 0));
        messageLabel.setText(text);
    }

    private void info(String text)
    {
        messageLabel.setForeground(new Color(0, 110, 0));
        messageLabel.setText(text);
    }
}
