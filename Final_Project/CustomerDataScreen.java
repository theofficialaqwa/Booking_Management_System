import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class CustomerDataScreen extends Screen
{
    private static final long serialVersionUID = 1L;

    private final JTextField searchField = new JTextField();
    private final JTextField icField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField daysField = new JTextField();
    private final DatePicker datePicker = new DatePicker();
    private final JComboBox<String> typeBox = new JComboBox<String>();
    private final JCheckBox breakfastBox =
        new JCheckBox("Breakfast - RM" + (int) Customer.BREAKFAST_RATE + " per day");
    private final JTextArea stayArea = new JTextArea();
    private final JLabel status = new JLabel(" ");
    private final JButton submit = new JButton("SUBMIT");
    private final JButton cancel = new JButton("CANCEL BOOKING");

    private String loadedIc;

    public CustomerDataScreen(MainFrame app)
    {
        super(app);

        stayArea.setEditable(false);
        stayArea.setFont(MONO);
        stayArea.setOpaque(true);
        stayArea.setBackground(BLOCK);
        stayArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        add(head("CUSTOMER DATA", MainFrame.ADMIN_MENU), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        setEditable(false);
    }

    // Layout
    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        body.add(buildSearch(), BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(16, 0));
        centre.setOpaque(false);
        centre.add(buildForm(), BorderLayout.WEST);
        centre.add(buildStay(), BorderLayout.CENTER);
        body.add(centre, BorderLayout.CENTER);

        body.add(buildFooter(), BorderLayout.SOUTH);
        return body;
    }

    private JPanel buildSearch()
    {
        JPanel holder = new JPanel(new BorderLayout(10, 0));
        holder.setOpaque(false);

        searchField.setFont(BODY);
        searchField.setPreferredSize(new Dimension(10, 34));
        searchField.addActionListener(e -> search());

        JButton button = new JButton("SEARCH");
        button.setFont(BODY);
        button.setBackground(BLOCK);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(140, 34));
        button.addActionListener(e -> search());

        holder.add(field("Identity Card", searchField), BorderLayout.CENTER);
        holder.add(button, BorderLayout.EAST);
        return holder;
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
        breakfastBox.setFont(BODY);
        breakfastBox.setOpaque(false);
        breakfastBox.setFocusPainted(false);

        form.add(field("Identity Card", icField));
        form.add(Box.createVerticalStrut(10));
        form.add(field("Name", nameField));
        form.add(Box.createVerticalStrut(10));
        form.add(field("Number of Days", daysField));
        form.add(Box.createVerticalStrut(10));
        form.add(field("Check-in Date (dd/mm/yyyy)", datePicker));
        form.add(Box.createVerticalStrut(10));
        form.add(field("Room Type", typeBox));
        form.add(Box.createVerticalStrut(10));
        form.add(breakfastBox);
        return form;
    }

    private JPanel buildStay()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 8));
        holder.setOpaque(false);
        holder.add(caption("CURRENT STAY"), BorderLayout.NORTH);
        holder.add(new JScrollPane(stayArea), BorderLayout.CENTER);
        return holder;
    }

    private JPanel buildFooter()
    {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);

        submit.setFont(BODY);
        submit.setBackground(BLOCK);
        submit.setOpaque(true);
        submit.setFocusPainted(false);
        submit.setPreferredSize(new Dimension(160, 40));
        submit.addActionListener(e -> applyChanges());

        cancel.setFont(BODY);
        cancel.setBackground(BLOCK);
        cancel.setOpaque(true);
        cancel.setFocusPainted(false);
        cancel.setPreferredSize(new Dimension(180, 40));
        cancel.addActionListener(e -> cancelBooking());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(submit);

        status.setFont(SMALL);
        status.setForeground(INK);

        row.add(status, BorderLayout.WEST);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }

    private void setEditable(boolean enabled)
    {
        icField.setEnabled(enabled);
        nameField.setEnabled(enabled);
        daysField.setEnabled(enabled);
        datePicker.setEnabled(enabled);
        typeBox.setEnabled(enabled);
        breakfastBox.setEnabled(enabled);
        submit.setEnabled(enabled);
        cancel.setEnabled(enabled);
    }

    // Actions
    private void search()
    {
        String ic = IdentityCard.clean(searchField.getText());

        if (ic.length() == 0) { warn("Please enter an identity card number."); return; }

        Customer guest = hotel().findCustomer(ic);

        if (guest == null)
        {
            loadedIc = null;
            setEditable(false);
            stayArea.setText("No guest with identity card " + ic + " is checked in.");
            status.setText(" ");
            return;
        }

        load(guest);
    }

    private void load(Customer guest)
    {
        loadedIc = guest.getNoIc();

        icField.setText(guest.getNoIc());
        nameField.setText(guest.getName());
        daysField.setText("" + guest.getDayIn());
        datePicker.setIso(guest.getCheckInDate());
        breakfastBox.setSelected(guest.hasBreakfast());

        reloadTypes();
        typeBox.setSelectedItem(guest.getRoom().getType());

        setEditable(true);
        showStay(guest);
        status.setText("Editing " + guest.getName() + ".");
    }

    private void reloadTypes()
    {
        Object keep = typeBox.getSelectedItem();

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

    private void showStay(Customer guest)
    {
        Room room = guest.getRoom();
        double discount = guest.discount();

        stayArea.setText(
              "Name        : " + guest.getName() + "\n"
            + "Identity    : " + guest.getNoIc() + "\n"
            + "Type        : " + guest.getCustomerType() + "\n"
            + "----------------------------------------------\n"
            + "Floor       : " + (room.getFloor() + 1) + "\n"
            + "Room        : " + (room.getRoomNo() + 1) + "  (" + room.getType() + ")\n"
            + "Rate        : " + money(room.getPrice()) + " per night\n"
            + "Days        : " + guest.getDayIn() + "\n"
            + "Check-in    : " + Customer.displayDate(guest.getCheckInDate()) + "\n"
            + "Check-out   : " + Customer.displayDate(guest.getCheckOutDate()) + "\n"
            + "----------------------------------------------\n"
            + "Subtotal    : " + money(guest.subtotal()) + "\n"
            + (discount > 0
                ? "Discount    : -" + money(discount) + "\n"
                : "")
            + "TOTAL       : " + money(guest.calcTotal()) + "\n");

        stayArea.setCaretPosition(0);
    }

    private void applyChanges()
    {
        if (loadedIc == null) { warn("Search for a guest first."); return; }

        Customer guest = hotel().findCustomer(loadedIc);

        if (guest == null)
        {
            warn("That guest is no longer checked in.");
            setEditable(false);
            return;
        }

        String newIc = icField.getText().trim();
        String newName = nameField.getText().trim();
        Object typeChoice = typeBox.getSelectedItem();

        String icProblem = IdentityCard.problem(newIc);

        if (icProblem != null) { warn(icProblem); return; }
        if (newName.length() == 0) { warn("Name cannot be empty."); return; }

        newIc = IdentityCard.clean(newIc);
        if (typeChoice == null) { warn("Choose a room type."); return; }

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

        String dateText = datePicker.getText();

        if (dateText.length() > 0 && Customer.parseDate(dateText) == null)
        {
            warn("Check-in date must be a real date, for example 11/12/2026, or pick one from the calendar.");
            return;
        }

        if (!newIc.equals(loadedIc))
        {
            Customer other = hotel().findCustomer(newIc);

            if (other != null)
            {
                warn("Another guest already uses identity card " + newIc + ".");
                return;
            }
        }

        String newType = typeChoice.toString();
        String oldType = guest.getRoom().getType();
        int oldRoomNo = guest.getRoom().getRoomNo();
        String moveNote = "";

        if (!newType.equals(oldType))
        {
            Room oldRoom = guest.getRoom();
            oldRoom.free();

            Room target = hotel().findAvailableRoom(newType);

            if (target == null)
            {
                oldRoom.book();
                warn("No " + newType + " room is free, so the room type was not changed.");
                return;
            }

            target.book();
            guest.setRoom(target);

            moveNote = " Moved from room " + (oldRoomNo + 1) + " (" + oldType
                + ") to room " + (target.getRoomNo() + 1) + " (" + newType + ").";
        }

        guest.setNoIc(newIc);
        guest.setName(newName);
        guest.setDayIn(days);

        if (dateText.length() > 0)
        {
            guest.setCheckInDate(datePicker.getIso());
        }

        guest.setBreakfast(breakfastBox.isSelected());

        app.save();

        loadedIc = newIc;
        searchField.setText(newIc);

        showStay(guest);
        status.setText("Saved." + moveNote + " " + guest.getName() + " now owes "
            + money(guest.calcTotal()) + ".");
    }

    // Cancels the loaded booking: frees the room, records no sale and keeps
    // the guest's member account, so they can still sign in afterwards
    private void cancelBooking()
    {
        if (loadedIc == null) { warn("Search for a guest first."); return; }

        Customer guest = hotel().findCustomer(loadedIc);

        if (guest == null)
        {
            warn("That guest is no longer checked in.");
            setEditable(false);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Cancel the booking for " + guest.getName() + " (" + guest.getNoIc() + ")?\n\n"
            + "Room " + (guest.getRoom().getRoomNo() + 1) + " on floor "
            + (guest.getRoom().getFloor() + 1) + " will be freed and no sale\n"
            + "will be recorded. This cannot be undone.",
            "Cancel booking", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) return;

        int roomNo = guest.getRoom().getRoomNo() + 1;
        String name = guest.getName();

        if (!hotel().cancelBooking(loadedIc))
        {
            warn("That guest is no longer checked in.");
            return;
        }

        app.save();

        loadedIc = null;
        setEditable(false);
        stayArea.setText("");
        searchField.setText("");
        status.setText("Booking for " + name + " was cancelled. Room " + roomNo + " is free again.");
    }

    // Refresh
    @Override
    public void onShow()
    {
        if (!app.isAdminUnlocked())
        {
            app.go(MainFrame.SIGN_IN);
            return;
        }

        if (loadedIc != null)
        {
            Customer guest = hotel().findCustomer(loadedIc);

            if (guest == null)
            {
                loadedIc = null;
                setEditable(false);
                stayArea.setText("");
                status.setText("The guest that was loaded has checked out.");
            }
            else
            {
                load(guest);
            }
        }
    }
}
