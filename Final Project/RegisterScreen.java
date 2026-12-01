import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Screen 3 - Registration (check-in).
 *
 * The guest form: identity card, name, number of days and room type, with the
 * chosen type's picture and description beside it. A member tick box decides
 * which Customer subclass Hotel creates, so the 10% discount stays reachable.
 *
 * The room itself is resolved by Hotel.findAvailableRoom - the floor plan only
 * carries the room *type* across, so the room a guest gets is always the first
 * free one of that type at the moment Register is pressed.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class RegisterScreen extends Screen
{
    private final JTextField icField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField daysField = new JTextField();
    private final JComboBox<String> typeBox = new JComboBox<String>();
    private final JCheckBox memberBox = new JCheckBox("Member (10% discount)");

    private final JPanel pictureHolder = new JPanel(new BorderLayout());
    private final JTextArea description = new JTextArea();
    private final JLabel status = new JLabel(" ");

    private final JButton registerButton = new JButton("Register");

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

    // ---------- layout ----------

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

        memberBox.setOpaque(false);
        memberBox.setFont(BODY);
        memberBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        memberBox.addActionListener(e -> updatePreview());

        form.add(field("Identity Card", icField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Name", nameField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Number of Days", daysField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Room Type", typeBox));
        form.add(Box.createVerticalStrut(14));
        form.add(memberBox);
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

        form.add(buttonRow);
        form.add(Box.createVerticalStrut(10));

        status.setFont(SMALL);
        status.setForeground(INK);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(status);

        // leftover height collects at the bottom instead of splitting the form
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

    // ---------- actions ----------

    /** Called by the floor plan: carries the chosen room type into this form. */
    public void prefill(String type)
    {
        if (type == null) return;

        // onShow() fills the list, but a click on the floor plan can arrive
        // before this screen has ever been shown - selecting in an empty
        // combo silently does nothing, and the form would fall back to the
        // first type in the list.
        if (typeBox.getItemCount() == 0) reloadTypes();

        typeBox.setSelectedItem(type);
        updatePreview();
    }

    private void register()
    {
        String ic = icField.getText().trim();
        String name = nameField.getText().trim();
        Object typeChoice = typeBox.getSelectedItem();

        String icProblem = IdentityCard.problem(ic);
        if (icProblem != null) { warn(icProblem); return; }
        if (name.length() == 0) { warn("Please enter the guest's name."); return; }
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

        // stored without the dashes the guest may have typed
        ic = IdentityCard.clean(ic);

        // Check-out looks a guest up by IC, so two guests cannot share one.
        if (hotel().findCustomer(ic) != null)
        {
            warn("A guest with identity card " + ic + " is already checked in.");
            return;
        }

        String type = typeChoice.toString();
        boolean member = memberBox.isSelected();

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
            + money(guest.calcTotal()) + "</html>");

        icField.setText("");
        nameField.setText("");
        daysField.setText("");
        memberBox.setSelected(false);

        updatePreview();
        showReceipt(name, receipt);
    }

    /** The slip a guest is handed at the desk. */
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

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        reloadTypes();
        updatePreview();
    }

    /** Re-reads the types, so a price edited in Room Data shows up here. */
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
                : "For the days entered this comes to\n" + money(estimate(type))
                  + (memberBox.isSelected() ? " after the 10% member discount." : ".")));

        description.setCaretPosition(0);
    }

    /**
     * Price for the days typed so far. Uses Hotel.estimateTotal so the preview
     * and the real booking run through the same calcTotal().
     */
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
        return hotel().estimateTotal(type, days, memberBox.isSelected());
    }
}
