import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Screen 7 - Room data (admin).
 *
 * Pick a room type on the left, see its picture and description, and set the
 * rate on the right. Changing a rate changes every room of that type, which is
 * why the description spells the room count out before the admin submits.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class RoomDataScreen extends Screen
{
    private final ButtonGroup group = new ButtonGroup();
    private final JPanel typeList = new JPanel();
    private final JPanel pictureHolder = new JPanel(new BorderLayout());
    private final JTextArea description = new JTextArea();
    private final JTextField priceField = new JTextField();
    private final JLabel status = new JLabel(" ");
    private final JButton submit = new JButton("SUBMIT");

    private String selectedType;

    public RoomDataScreen(MainFrame app)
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

        add(head("ROOM DATA", MainFrame.ADMIN_MENU), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    // ---------- layout ----------

    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildTypes(), BorderLayout.WEST);
        body.add(buildMiddle(), BorderLayout.CENTER);
        body.add(buildDescription(), BorderLayout.EAST);
        return body;
    }

    private JPanel buildTypes()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 8));
        holder.setOpaque(false);
        holder.setPreferredSize(new Dimension(250, 0));
        holder.add(caption("ROOM TYPE"), BorderLayout.NORTH);

        typeList.setOpaque(true);
        typeList.setBackground(PAPER);
        typeList.setLayout(new BoxLayout(typeList, BoxLayout.Y_AXIS));
        typeList.setBorder(new LineBorder(BLOCK, 1));

        holder.add(typeList, BorderLayout.CENTER);
        return holder;
    }

    private JPanel buildMiddle()
    {
        JPanel holder = new JPanel();
        holder.setOpaque(false);
        holder.setLayout(new BoxLayout(holder, BoxLayout.Y_AXIS));

        pictureHolder.setPreferredSize(new Dimension(420, 340));
        pictureHolder.setMaximumSize(new Dimension(WIDE, 340));
        pictureHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        holder.add(pictureHolder);
        holder.add(Box.createVerticalStrut(12));

        priceField.setFont(BODY);

        submit.setFont(BODY);
        submit.setBackground(BLOCK);
        submit.setOpaque(true);
        submit.setFocusPainted(false);
        submit.setPreferredSize(new Dimension(200, 40));
        submit.addActionListener(e -> submitPrice());

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(WIDE, 62));

        JPanel priceBox = field("ROOM PRICE", priceField);
        priceBox.setPreferredSize(new Dimension(300, 58));
        priceBox.setMinimumSize(new Dimension(300, 58));
        priceBox.setMaximumSize(new Dimension(300, 58));
        row.add(priceBox);

        row.add(Box.createHorizontalGlue());

        submit.setAlignmentY(Component.BOTTOM_ALIGNMENT);
        row.add(submit);

        holder.add(row);
        holder.add(Box.createVerticalStrut(6));

        status.setFont(SMALL);
        status.setForeground(INK);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        holder.add(status);

        holder.add(Box.createVerticalGlue());
        return holder;
    }

    private JPanel buildDescription()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 10));
        holder.setOpaque(false);
        holder.setPreferredSize(new Dimension(320, 0));
        holder.add(caption("description"), BorderLayout.NORTH);
        holder.add(new JScrollPane(description), BorderLayout.CENTER);
        return holder;
    }

    // ---------- actions ----------

    private void submitPrice()
    {
        if (selectedType == null) { warn("Please choose a room type first."); return; }

        double price;

        try
        {
            price = Double.parseDouble(priceField.getText().trim());
        }
        catch (NumberFormatException e)
        {
            warn("Room price must be a number, for example 180.00");
            return;
        }

        if (price <= 0) { warn("Room price must be more than zero."); return; }

        double before = hotel().priceOf(selectedType);
        int changed = hotel().updatePrice(selectedType, price);

        app.save();

        // Rebuild the list first (it prints the rate), then report: reloadTypes()
        // ends by clearing the status line, so the message has to come last.
        String report = selectedType + ": " + money(before) + " -> " + money(price)
            + " on " + changed + " room(s).";

        reloadTypes();
        status.setText(report);

        say("Room price updated.\n\n" + selectedType + ": " + money(before)
            + " -> " + money(price) + "\n" + changed + " room(s) affected.");
    }

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        if (!app.isAdminUnlocked())
        {
            app.go(MainFrame.SIGN_IN);
            return;
        }

        reloadTypes();
    }

    /** The radio list is rebuilt each time, so edited prices stay in step. */
    private void reloadTypes()
    {
        typeList.removeAll();
        group.clearSelection();

        String[] types = hotel().getRoomTypes();
        String keep = selectedType;

        for (int i = 0; i < types.length; i++)
        {
            final String type = types[i];

            JRadioButton option = new JRadioButton(type + "   " + money(hotel().priceOf(type)));
            option.setFont(BODY);
            option.setOpaque(false);
            option.setBorder(new EmptyBorder(8, 12, 8, 12));
            option.addActionListener(e -> { display(type); });

            group.add(option);
            typeList.add(option);

            if (keep == null && i == 0)
            {
                option.setSelected(true);
                selectedType = type;
            }
            else if (keep != null && keep.equals(type))
            {
                option.setSelected(true);
            }
        }

        typeList.revalidate();
        typeList.repaint();

        if (selectedType != null) display(selectedType);
    }

    /** Fills the picture, the description and the price box for one type. */
    private void display(String type)
    {
        selectedType = type;

        pictureHolder.removeAll();
        pictureHolder.add(photo(type, 420, 320), BorderLayout.CENTER);
        pictureHolder.revalidate();
        pictureHolder.repaint();

        int free = hotel().countAvailable(type);
        int booked = hotel().countBooked(type);

        description.setText(type + "\n\n"
            + "Rooms     : " + (free + booked) + "\n"
            + "Available : " + free + "\n"
            + "Booked    : " + booked + "\n"
            + "Rate      : " + money(hotel().priceOf(type)) + " per night\n\n"
            + "Changing the price above applies to every room of this type, "
            + "including rooms already booked - their total is recalculated "
            + "when they check out.");

        description.setCaretPosition(0);

        priceField.setText(String.format("%.2f", hotel().priceOf(type)));
        status.setText(" ");
    }
}
