import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.io.File;

/**
 * Module 3 - Checkout & Receipt.
 * Shows every customer who is still checked in, prints the itemised receipt
 * and takes the payment. Port of the old Checkout() function.
 *
 * @author Group CSC435
 * @version 1.0
 */
public class CheckOutPanel extends JPanel
{
    private Hotel hotel;

    private DefaultListModel<String> listModel;
    private JList<String> customerList;
    private JTextArea receiptArea;
    private JRadioButton cashRadio;
    private JRadioButton cardRadio;
    private JLabel messageLabel;
    private boolean suppressSelection = false;

    public CheckOutPanel(Hotel hotel)
    {
        this.hotel = hotel;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildCustomerList(), BorderLayout.WEST);
        add(buildReceipt(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildCustomerList()
    {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Checked-in customers"));
        panel.setPreferredSize(new Dimension(380, 420));

        listModel = new DefaultListModel<String>();
        customerList = new JList<String>(listModel);
        customerList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerList.addListSelectionListener(e ->
        {
            if (!suppressSelection)
            {
                showSelected();
            }
        });

        panel.add(new JScrollPane(customerList), BorderLayout.CENTER);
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
        cashRadio.addActionListener(e -> showSelected());
        cardRadio.addActionListener(e -> showSelected());
        payment.add(cashRadio);
        payment.add(cardRadio);

        messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(150, 0, 0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton printButton = new JButton("Preview");
        printButton.addActionListener(e -> printReceipt());
        JButton pdfButton = new JButton("Save receipt as PDF");
        pdfButton.addActionListener(e -> saveReceiptPdf());
        JButton payButton = new JButton("Check Out and Pay");
        payButton.addActionListener(e -> doCheckOut());
        buttons.add(printButton);
        buttons.add(pdfButton);
        buttons.add(payButton);

        bottom.add(payment, BorderLayout.WEST);
        bottom.add(messageLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);
        return bottom;
    }

    // ---------------- behaviour ----------------

    /** Reloads the list of customers who are still checked in. */
    public void refresh()
    {
        // remember the current selection so a refresh does not lose it
        String keepIc = null;
        Customer selected = selectedCustomer();
        if (selected != null)
        {
            keepIc = selected.getNoIc();
        }

        // clearing the model fires selection events - ignore them while rebuilding
        suppressSelection = true;
        listModel.clear();

        Customer[] customers = hotel.getCustomers();
        for (int i = 0; i < hotel.getCustomerCount(); i++)
        {
            Room room = customers[i].getRoom();
            listModel.addElement(customers[i].getNoIc()
                + "   " + customers[i].getName()
                + "   (" + room.getType() + ", Room " + (room.getRoomNo() + 1) + ")");
        }
        suppressSelection = false;

        if (listModel.getSize() == 0)
        {
            customerList.clearSelection();
            if (receiptArea.getText().trim().length() == 0)
            {
                receiptArea.setText("\n     No customer has checked in yet.\n\n"
                    + "     Use the Check In tab to make a booking.");
            }
            return;
        }

        if (keepIc != null)
        {
            selectInList(keepIc);
        }
    }

    /** Select one customer by IC (used right after a check-in). */
    public void selectCustomer(String noIc)
    {
        refresh();
        selectInList(noIc);
    }

    private void selectInList(String noIc)
    {
        for (int i = 0; i < listModel.getSize(); i++)
        {
            if (listModel.get(i).startsWith(noIc))
            {
                customerList.setSelectedIndex(i);
                customerList.ensureIndexIsVisible(i);
                return;
            }
        }
    }

    private Customer selectedCustomer()
    {
        int index = customerList.getSelectedIndex();
        if (index < 0 || index >= hotel.getCustomerCount())
        {
            return null;
        }
        return hotel.getCustomers()[index];
    }

    private void showSelected()
    {
        Customer customer = selectedCustomer();

        if (customer == null)
        {
            receiptArea.setText("");
            return;
        }
        receiptArea.setText(buildReceipt(customer, paymentMethod()));
        receiptArea.setCaretPosition(0);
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
            message("Please select a customer first.");
            return;
        }

        String receipt = buildReceipt(customer, paymentMethod());
        double total = hotel.checkOut(customer.getNoIc(), paymentMethod());

        if (total < 0)
        {
            message("Checkout failed, please try again.");
            return;
        }

        refresh();
        receiptArea.setText(receipt);
        message("Paid by " + paymentMethod() + ": RM" + String.format("%.2f", total)
            + " - " + customer.getName() + " has checked out.");
    }

    private void printReceipt()
    {
        String text = receiptArea.getText();

        if (text.trim().length() == 0)
        {
            message("There is no receipt to print.");
            return;
        }

        // a preview dialog - a real print job would need java.awt.print.PrinterJob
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
            message("There is no receipt to save. Select a customer first.");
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
