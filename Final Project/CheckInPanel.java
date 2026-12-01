import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Module 2 - Check In / Booking.
 * The GUI version of the old Registration() + room_check() functions (681 lines of
 * console code). The customer fills the form, picks a room type with a radio button,
 * and Hotel.checkIn() does the real work.
 *
 * @author Group CSC435
 * @version 1.0
 */
public class CheckInPanel extends JPanel
{
    private Hotel hotel;
    private MainFrame main;

    private JTextField nameField;
    private JTextField icField;
    private JTextField daysField;
    private JCheckBox availableOnlyBox;
    private JRadioButton memberRadio;
    private JRadioButton nonMemberRadio;
    private JComboBox<String> floorBox;
    private ArrayList<JRadioButton> typeButtons;
    private ArrayList<String> typeNames;
    private DefaultListModel<String> roomModel;
    private JList<String> roomList;
    private JLabel messageLabel;
    private JLabel totalLabel;

    public CheckInPanel(Hotel hotel, MainFrame main)
    {
        this.hotel = hotel;
        this.main = main;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildForm(), BorderLayout.WEST);
        add(buildRoomList(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        refresh();
    }

    // ---------------- building the screen ----------------

    private JPanel buildForm()
    {
        JPanel form = new JPanel(new BorderLayout(8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Check In / Booking"));
        form.setPreferredSize(new Dimension(430, 470));

        // the three text fields, kept at their normal height
        JPanel rows = new JPanel(new GridLayout(0, 2, 8, 6));
        nameField = new JTextField();
        icField = new JTextField();
        daysField = new JTextField("1");

        rows.add(new JLabel("Customer name"));
        rows.add(nameField);
        rows.add(new JLabel("IC number (12 digits)"));
        rows.add(icField);
        rows.add(new JLabel("Number of days"));
        rows.add(daysField);

        // Member or Non-member decides which Customer subclass the hotel creates.
        // Two JRadioButtons, so a guest is always exactly one of them.
        memberRadio = new JRadioButton("Member (10% off)", true);
        nonMemberRadio = new JRadioButton("Non-member", false);
        memberRadio.addActionListener(e -> updateTotal());
        nonMemberRadio.addActionListener(e -> updateTotal());

        ButtonGroup guestGroup = new ButtonGroup();
        guestGroup.add(memberRadio);
        guestGroup.add(nonMemberRadio);

        JPanel guestPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        guestPanel.add(memberRadio);
        guestPanel.add(nonMemberRadio);

        rows.add(new JLabel("Customer type"));
        rows.add(guestPanel);

        // one radio button per room type - this is the JRadioButton requirement
        JPanel typeHolder = new JPanel(new BorderLayout());
        typeHolder.setBorder(BorderFactory.createTitledBorder("Room type"));
        JPanel typePanel = new JPanel(new GridLayout(0, 1, 4, 4));
        typeHolder.add(typePanel, BorderLayout.NORTH);

        ButtonGroup group = new ButtonGroup();
        typeButtons = new ArrayList<JRadioButton>();
        typeNames = new ArrayList<String>();

        String[] types = hotel.getRoomTypes();
        for (int i = 0; i < types.length; i++)
        {
            JRadioButton button = new JRadioButton(types[i]);
            button.addActionListener(e -> { refreshRooms(); updateTotal(); });
            group.add(button);
            typePanel.add(button);
            typeButtons.add(button);
            typeNames.add(types[i]);
        }
        if (typeButtons.size() > 0)
        {
            typeButtons.get(0).setSelected(true);
        }

        daysField.getDocument().addDocumentListener(new DocumentListener()
        {
            public void insertUpdate(DocumentEvent e) { updateTotal(); }
            public void removeUpdate(DocumentEvent e) { updateTotal(); }
            public void changedUpdate(DocumentEvent e) { updateTotal(); }
        });

        form.add(rows, BorderLayout.NORTH);
        form.add(typeHolder, BorderLayout.CENTER);
        return form;
    }

    private JPanel buildRoomList()
    {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Rooms"));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        floorBox = new JComboBox<String>(new String[] { "All floors", "Floor 1", "Floor 2", "Floor 3" });
        floorBox.addActionListener(e -> refreshRooms());

        availableOnlyBox = new JCheckBox("Show available rooms only", true);
        availableOnlyBox.addActionListener(e -> refreshRooms());

        filter.add(new JLabel("Floor"));
        filter.add(floorBox);
        filter.add(availableOnlyBox);

        roomModel = new DefaultListModel<String>();
        roomList = new JList<String>(roomModel);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(filter, BorderLayout.NORTH);
        panel.add(new JScrollPane(roomList), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildButtons()
    {
        JPanel bottom = new JPanel(new BorderLayout(8, 8));

        totalLabel = new JLabel(" ");
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 13f));

        messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(150, 0, 0));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetForm());
        JButton submitButton = new JButton("Submit Booking");
        submitButton.addActionListener(e -> doCheckIn());
        buttons.add(resetButton);
        buttons.add(submitButton);

        bottom.add(totalLabel, BorderLayout.WEST);
        bottom.add(messageLabel, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.EAST);
        return bottom;
    }

    // ---------------- behaviour ----------------

    /** Called by MainFrame whenever the data changes. */
    public void refresh()
    {
        for (int i = 0; i < typeButtons.size(); i++)
        {
            String type = typeNames.get(i);
            int free = hotel.countAvailable(type);
            int booked = hotel.countBooked(type);
            typeButtons.get(i).setText(type
                + " - RM" + String.format("%.2f", hotel.priceOf(type))
                + "  (" + free + "/" + (free + booked) + " free)");
        }
        refreshRooms();
        updateTotal();
    }

    private void refreshRooms()
    {
        if (roomModel == null)
        {
            return;
        }

        roomModel.clear();
        String type = selectedType();
        int floorChoice = floorBox.getSelectedIndex();   // 0 = all floors
        Room[] rooms = hotel.getRooms();

        for (int i = 0; i < rooms.length; i++)
        {
            boolean typeOk = (type == null) || rooms[i].getType().equals(type);
            boolean floorOk = (floorChoice == 0) || (rooms[i].getFloor() == floorChoice - 1);
            boolean freeOk = !availableOnlyBox.isSelected() || rooms[i].isAvailable();

            if (typeOk && floorOk && freeOk)
            {
                roomModel.addElement("Floor " + (rooms[i].getFloor() + 1)
                    + " / Room " + (rooms[i].getRoomNo() + 1)
                    + "    " + rooms[i].getType()
                    + "    RM" + String.format("%.2f", rooms[i].getPrice())
                    + "    " + (rooms[i].isAvailable() ? "AVAILABLE" : "BOOKED"));
            }
        }

        if (roomModel.getSize() == 0)
        {
            roomModel.addElement("(no room matches this filter)");
        }
    }

    private void updateTotal()
    {
        if (totalLabel == null)
        {
            return;
        }

        String type = selectedType();
        if (type == null)
        {
            totalLabel.setText(" ");
            return;
        }

        int days = parseDays();
        double subtotal = hotel.priceOf(type) * days;

        // Hotel builds a real Member or NonMember and calls calcTotal(), so the
        // estimate uses the same method the booking will use.
        double total = hotel.estimateTotal(type, days, memberRadio.isSelected());
        double discount = subtotal - total;

        String text = "Selected: " + type
            + "    Days: " + days
            + "    Subtotal: RM" + String.format("%.2f", subtotal);

        if (discount > 0.001)
        {
            text = text + "    Member discount: -RM" + String.format("%.2f", discount);
        }

        totalLabel.setText(text + "    Payable: RM" + String.format("%.2f", total));
    }

    private int parseDays()
    {
        try
        {
            return Integer.parseInt(daysField.getText().trim());
        }
        catch (NumberFormatException ex)
        {
            return 0;
        }
    }

    private String selectedType()
    {
        for (int i = 0; i < typeButtons.size(); i++)
        {
            if (typeButtons.get(i).isSelected())
            {
                return typeNames.get(i);
            }
        }
        return null;
    }

    private void doCheckIn()
    {
        String name = nameField.getText().trim();
        String noIc = icField.getText().trim();
        String type = selectedType();
        int days = parseDays();

        if (name.length() == 0)
        {
            message("Please enter the customer name.");
            return;
        }
        if (!noIc.matches("[0-9]{12}"))
        {
            message("IC number must be exactly 12 digits.");
            return;
        }
        if (hotel.findCustomer(noIc) != null)
        {
            message("This IC number is already checked in.");
            return;
        }
        if (days < 1 || days > 30)
        {
            message("Number of days must be between 1 and 30.");
            return;
        }
        if (type == null)
        {
            message("Please choose a room type.");
            return;
        }

        boolean success = hotel.checkIn(noIc, name, days, type, memberRadio.isSelected());

        if (!success)
        {
            message("Sorry, no " + type + " room is available.");
            return;
        }

        Customer customer = hotel.findCustomer(noIc);
        message("Checked in: " + customer.getName()
            + " (" + customer.getCustomerType() + ")"
            + " - Room " + (customer.getRoom().getRoomNo() + 1)
            + " - RM" + String.format("%.2f", customer.calcTotal()));

        resetForm();
        main.refreshAll();
        main.saveQuietly();          // a booking on screen but not on disk is not a booking
        main.showReceiptFor(noIc);
    }

    private void resetForm()
    {
        nameField.setText("");
        icField.setText("");
        daysField.setText("1");
        availableOnlyBox.setSelected(true);
        floorBox.setSelectedIndex(0);
        memberRadio.setSelected(true);
        if (typeButtons.size() > 0)
        {
            typeButtons.get(0).setSelected(true);
        }
        refreshRooms();
        updateTotal();
    }

    private void message(String text)
    {
        messageLabel.setForeground(new Color(150, 0, 0));
        messageLabel.setText(text);
    }
}
