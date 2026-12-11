import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class RegisterScreen extends Screen
{
    private static final long serialVersionUID = 1L;

    private final JTextField icField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField daysField = new JTextField();
    private final DatePicker datePicker = new DatePicker();
    private final JComboBox<String> typeBox = new JComboBox<String>();
    private final JCheckBox breakfastBox =
        new JCheckBox("Breakfast included - RM" + (int) Customer.BREAKFAST_RATE + " per day");

    private final JLabel heldLabel = new JLabel(" ");

    private Room heldRoom;
    private boolean rebuilding;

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
        body.add(buildRight(), BorderLayout.EAST);
        return body;
    }

    private JPanel buildRight()
    {
        JPanel column = new JPanel(new BorderLayout(0, 10));
        column.setOpaque(false);
        column.setPreferredSize(new Dimension(300, 0));

        // Everything below lives inside the grey description box, so the
        // held-room line and the breakfast option read as part of the details
        JPanel details = new JPanel(new BorderLayout(0, 0));
        details.setOpaque(true);
        details.setBackground(BLOCK);
        details.setBorder(new EmptyBorder(0, 0, 10, 0));

        description.setBorder(new EmptyBorder(14, 14, 6, 14));

        // Held room notice sits directly under the description text, so the
        // guest sees which room they are booking next to its details
        heldLabel.setFont(BODY);
        heldLabel.setForeground(new Color(15, 110, 45));
        heldLabel.setBorder(new EmptyBorder(0, 14, 0, 14));

        // Breakfast checkbox sits under the held-room line, no caption bar
        breakfastBox.setFont(BODY);
        breakfastBox.setOpaque(false);
        breakfastBox.setForeground(INK);
        breakfastBox.setFocusPainted(false);
        breakfastBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        breakfastBox.setBorder(new EmptyBorder(6, 10, 10, 10));
        breakfastBox.addActionListener(e -> updatePreview());

        JPanel text = new JPanel(new GridLayout(1, 1));
        text.setOpaque(false);
        text.add(description);

        JPanel belowText = new JPanel();
        belowText.setOpaque(false);
        belowText.setLayout(new BoxLayout(belowText, BoxLayout.Y_AXIS));
        belowText.add(heldLabel);
        belowText.add(breakfastBox);

        details.add(text, BorderLayout.CENTER);
        details.add(belowText, BorderLayout.SOUTH);

        column.add(buildDescription(), BorderLayout.NORTH);
        column.add(details, BorderLayout.CENTER);
        return column;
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
        datePicker.getField().setFont(BODY);
        typeBox.setFont(BODY);
        typeBox.addActionListener(e -> updatePreview());

        form.add(field("Identity Card", icField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Name", nameField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Number of Days", daysField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Check-in Date (dd/mm/yyyy)", datePicker));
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
        pdfButton.addActionListener(e -> saveReceiptPdf(lastReceipt, lastName));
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
        JPanel holder = new JPanel(new BorderLayout(0, 4));
        holder.setOpaque(false);
        holder.add(caption("description"), BorderLayout.NORTH);
        return holder;
    }

    // Actions
    public void holdRoom(Room room)
    {
        heldRoom = room;
        showHeldRoom();
    }

    private void showHeldRoom()
    {
        if (heldRoom == null)
        {
            heldLabel.setText(" ");
            return;
        }

        heldLabel.setText("<html><b>Holding room " + (heldRoom.getRoomNo() + 1)
            + ", floor " + (heldRoom.getFloor() + 1) + "</b></html>");
    }

    // The held room belongs to one type only. When the guest picks another
    // type the hold no longer applies, so drop it instead of booking a
    // different room than the one shown.
    private void syncHeldRoom()
    {
        // While the combo is being rebuilt its selection is briefly empty;
        // that is not the guest choosing a different type
        if (heldRoom == null || rebuilding) return;

        Object chosen = typeBox.getSelectedItem();

        if (chosen == null || !chosen.toString().equals(heldRoom.getType()))
        {
            heldRoom = null;
            app.releasePendingRoom();
            showHeldRoom();
        }
    }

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

        // A blank date means today; anything else must be a real calendar date
        String dateText = datePicker.getText();

        if (dateText.length() > 0 && Customer.parseDate(dateText) == null)
        {
            warn("Check-in date must be a real date, for example 11/12/2026, or pick one from the calendar.");
            return;
        }

        Room wanted = app.takePendingRoom();
        boolean breakfast = breakfastBox.isSelected();

        if (wanted != null && !wanted.isAvailable())
        {
            heldRoom = null;
            showHeldRoom();
            warn("Room " + (wanted.getRoomNo() + 1) + " on floor " + (wanted.getFloor() + 1)
                + " was taken while you were filling in this form.\n\n"
                + "Please pick another room from the availability screen.");
            return;
        }

        if (!hotel().checkIn(ic, name, days, type, member, wanted, breakfast, datePicker.getIso()))
        {
            warn("No " + type + " room is free right now.");
            return;
        }

        heldRoom = null;
        showHeldRoom();
        app.save();

        Customer guest = hotel().findCustomer(ic);
        String receipt = Receipts.build(guest, "not yet paid", "Checked in");

        status.setText("<html>Registered <b>" + escape(name) + "</b><br>"
            + escape(type) + " for " + days + " day(s), total "
            + money(guest.calcTotal()) + (member ? " (member discount)" : "")
            + (breakfast ? " (breakfast added)" : "") + "</html>");

        daysField.setText("");
        datePicker.clear();
        breakfastBox.setSelected(false);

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

    // Refresh
    @Override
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

        rebuilding = true;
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
        rebuilding = false;
    }

    private void updatePreview()
    {
        if (typeBox.getItemCount() == 0) return;

        Object chosen = typeBox.getSelectedItem();
        if (chosen == null) return;

        // Drop the hold if the guest has switched to a different room type
        syncHeldRoom();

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
            return 0.0;
        }

        if (days <= 0) return 0.0;

        return hotel().estimateTotal(type, days, app.currentAccount() != null,
            breakfastBox.isSelected());
    }
}
