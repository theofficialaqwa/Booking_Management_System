import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RegisterScreen extends Screen
{
    private final JTextField icField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField daysField = new JTextField();
    private final JComboBox<String> typeBox = new JComboBox<String>();

    private final JPanel pictureHolder = new JPanel(new BorderLayout());
    private final JTextArea description = new JTextArea();
    private final JLabel status = new JLabel(" ");

    private final JButton registerButton = new JButton("Register");
    private final JButton pdfButton = new JButton("Save receipt as PDF");

    private String lastReceipt = "";
    private String lastName = "";

    public RegisterScreen(MainFrame app)
    {
        super(app);

        pictureHolder.setOpaque(true);
        pictureHolder.setBackground(BLOCK);

        description.setEditable(false);
        description.setFont(BODY);
        description.setOpaque(true);
        description.setBackground(BLOCK);
        description.setForeground(INK);
        description.setBorder(new EmptyBorder(14, 14, 14, 14));
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        add(head("REGISTRATION", MainFrame.HOME), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    // Layout
    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildForm(), BorderLayout.WEST);
        body.add(buildPicture(), BorderLayout.CENTER);
        body.add(buildDescription(), BorderLayout.EAST);
        return body;
    }

    private JPanel buildForm()
    {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(400, 0));

        icField.setFont(BODY);
        nameField.setFont(BODY);
        daysField.setFont(BODY);
        typeBox.setFont(BODY);
        typeBox.addActionListener(e -> updatePreview());

        form.add(field("Identity Card", icField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Name", nameField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Number of Days", daysField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Room Type", typeBox));
        form.add(Box.createVerticalStrut(18));

        registerButton.setFont(BODY);
        registerButton.setBackground(BLOCK);
        registerButton.setOpaque(true);
        registerButton.setFocusPainted(false);
        registerButton.setPreferredSize(new Dimension(150, 40));
        registerButton.addActionListener(e -> register());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(WIDE, 42));
        buttonRow.add(registerButton);

        pdfButton.setFont(SMALL);
        pdfButton.setBackground(CARD);
        pdfButton.setOpaque(true);
        pdfButton.setFocusPainted(false);
        pdfButton.setEnabled(false);
        pdfButton.addActionListener(e -> saveReceiptPdf());
        buttonRow.add(pdfButton);

        form.add(buttonRow);
        form.add(Box.createVerticalStrut(10));

        status.setFont(SMALL);
        status.setForeground(INK);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(status);

        form.add(Box.createVerticalGlue());
        return form;
    }

    private JPanel buildPicture()
    {
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        pictureHolder.setPreferredSize(new Dimension(420, 360));
        holder.add(pictureHolder, BorderLayout.CENTER);
        return holder;
    }

    private JPanel buildDescription()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 10));
        holder.setOpaque(false);
        holder.setPreferredSize(new Dimension(300, 0));
        holder.add(caption("description"), BorderLayout.NORTH);
        holder.add(new JScrollPane(description), BorderLayout.CENTER);
        return holder;
    }

    // Actions
    public void prefill(String type)
    {
        if (type == null) return;

        if (typeBox.getItemCount() == 0) reloadTypes();

        typeBox.setSelectedItem(type);
        updatePreview();
    }

    private void register()
    {
        Account account = app.currentAccount();
        boolean member = account != null;

        Object typeChoice = typeBox.getSelectedItem();
        if (typeChoice == null) { warn("There is no room type to book."); return; }

        int days;

        try
        {
            days = Integer.parseInt(daysField.getText().trim());
        }
        catch (NumberFormatException e)
        {
            warn("Number of days must be a whole number.");
            return;
        }

        if (days <= 0) { warn("Number of days must be at least 1."); return; }

        String ic;
        String name;

        if (member)
        {

            ic = account.getIc();
            name = account.getName();
        }
        else
        {
            ic = icField.getText().trim();
            name = nameField.getText().trim();

            String icProblem = IdentityCard.problem(ic);
            if (icProblem != null) { warn(icProblem); return; }
            if (name.length() == 0) { warn("Please enter the guest's name."); return; }

            ic = IdentityCard.clean(ic);
        }

        Customer holding = hotel().findCustomer(ic);

        if (holding != null)
        {
            if (member)
            {
                warn("You already hold room " + (holding.getRoom().getRoomNo() + 1)
                    + " on floor " + (holding.getRoom().getFloor() + 1)
                    + ". Check that stay out before booking another.");
            }
            else
            {
                warn("A guest with identity card " + ic + " is already checked in.");
            }
            return;
        }

        String type = typeChoice.toString();

        if (!hotel().checkIn(ic, name, days, type, member))
        {
            warn("No " + type + " room is free right now.");
            return;
        }

        app.save();

        Customer guest = hotel().findCustomer(ic);
        String receipt = Receipts.build(guest, "not yet paid", "Checked in");

        status.setText("<html>Registered <b>" + escape(name) + "</b><br>"
            + escape(type) + " for " + days + " day(s), total "
            + money(guest.calcTotal()) + (member ? " (member discount)" : "") + "</html>");

        daysField.setText("");

        if (!member)
        {
            icField.setText("");
            nameField.setText("");
        }

        lastReceipt = receipt;
        lastName = name;
        pdfButton.setEnabled(true);

        updatePreview();
        showReceipt(name, receipt);
    }

    // Receipt
    private void saveReceiptPdf()
    {
        if (lastReceipt.length() == 0) return;

        java.io.File target = PdfWriter.askTarget(this, "Save receipt as PDF",
            "receipt_" + PdfWriter.safeFileName(lastName, "guest") + ".pdf");

        if (target == null) return;

        PdfWriter pdf = new PdfWriter("Hotel receipt - " + lastName);
        pdf.addText(lastReceipt);

        if (pdf.save(target.getAbsolutePath()))
        {
            say("Receipt saved to:\n" + target.getAbsolutePath());
        }
        else
        {
            warn("Could not save " + target.getAbsolutePath());
        }
    }

    private void showReceipt(String name, String receipt)
    {
        JTextArea area = new JTextArea(receipt);
        area.setEditable(false);
        area.setFont(MONO);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(460, 420));

        JOptionPane.showMessageDialog(this, scroll, "Hotel receipt - " + name,
            JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    // Refresh
    public void onShow()
    {
        reloadTypes();
        showIdentity();
        updatePreview();
    }

    private void showIdentity()
    {
        Account account = app.currentAccount();

        if (account == null)
        {
            icField.setEditable(true);
            nameField.setEditable(true);
        }
        else
        {
            icField.setText(account.getIc());
            nameField.setText(account.getName());
            icField.setEditable(false);
            nameField.setEditable(false);
        }
    }

    private void reloadTypes()
    {
        String keep = (String) typeBox.getSelectedItem();

        typeBox.removeAllItems();

        String[] types = hotel().getRoomTypes();

        for (int i = 0; i < types.length; i++)
        {
            typeBox.addItem(types[i]);
        }
        if (keep != null)
        {
            typeBox.setSelectedItem(keep);
        }
    }

    private void updatePreview()
    {
        if (typeBox.getItemCount() == 0) return;

        Object chosen = typeBox.getSelectedItem();
        if (chosen == null) return;

        String type = chosen.toString();
        int free = hotel().countAvailable(type);
        int booked = hotel().countBooked(type);
        boolean member = app.currentAccount() != null;

        pictureHolder.removeAll();
        pictureHolder.add(photo(type, 420, 360), BorderLayout.CENTER);
        pictureHolder.revalidate();
        pictureHolder.repaint();

        description.setText(type + "\n\n"
            + "Rate      : " + money(hotel().priceOf(type)) + " per night\n"
            + "Rooms     : " + (free + booked) + "\n"
            + "Available : " + free + "\n"
            + "Booked    : " + booked + "\n\n"
            + (free == 0
                ? "Fully booked - choose another type.\n"
                : "For the days entered this comes to\n" + money(estimate(type)) + "."
                  + (member ? "\n\nMember - 10% off, applied\nwhen this booking is made." : "")));

        description.setCaretPosition(0);
    }

    private double estimate(String type)
    {
        int days;

        try
        {
            days = Integer.parseInt(daysField.getText().trim());
        }
        catch (NumberFormatException e)
        {
            return hotel().priceOf(type);
        }

        if (days <= 0) return hotel().priceOf(type);
        return hotel().estimateTotal(type, days, app.currentAccount() != null);
    }
}
