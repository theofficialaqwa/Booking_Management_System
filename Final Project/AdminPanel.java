import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Module 4 - Admin (CRUD).
 * The customer table and the room price editor live here, behind the same
 * password the console version used. Port of the old AdminMenu().
 *
 * @author Group CSC435
 * @version 1.0
 */
public class AdminPanel extends JPanel
{
    private static final String ADMIN_PASSWORD = "1234";   // same password as the C++ version

    private Hotel hotel;
    private MainFrame main;

    private JPasswordField passField;
    private JPanel body;
    private JPanel content;
    private JTextArea tableArea;
    private JComboBox<String> typeBox;
    private JTextField priceField;
    private JLabel messageLabel;
    private boolean loggedIn = false;

    public AdminPanel(Hotel hotel, MainFrame main)
    {
        this.hotel = hotel;
        this.main = main;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        messageLabel = new JLabel(" ");
        messageLabel.setForeground(new Color(150, 0, 0));

        add(buildLogin(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);
    }

    // Two cards: a "locked" message and the real admin content.
    private JPanel buildBody()
    {
        body = new JPanel(new CardLayout());

        JLabel locked = new JLabel("<html><div style='text-align:center;'>"
            + "Admin data is locked.<br><br>"
            + "Enter the admin password above to view the customer records<br>"
            + "and to edit the room prices.");
        locked.setHorizontalAlignment(SwingConstants.CENTER);
        locked.setFont(locked.getFont().deriveFont(14f));

        body.add(locked, "locked");
        body.add(buildContent(), "content");
        return body;
    }

    private JPanel buildLogin()
    {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Admin login"));

        passField = new JPasswordField(10);
        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> doLogin());

        panel.add(new JLabel("Password"));
        panel.add(passField);
        panel.add(loginButton);
        return panel;
    }

    private JPanel buildContent()
    {
        content = new JPanel(new BorderLayout(8, 8));

        tableArea = new JTextArea();
        tableArea.setEditable(false);
        tableArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel ratePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ratePanel.setBorder(BorderFactory.createTitledBorder("Edit room price"));

        typeBox = new JComboBox<String>(hotel.getRoomTypes());
        typeBox.addActionListener(e -> showCurrentPrice());
        priceField = new JTextField("0.00", 8);
        JButton applyButton = new JButton("Apply price");
        applyButton.addActionListener(e -> applyPrice());

        ratePanel.add(new JLabel("Room type"));
        ratePanel.add(typeBox);
        ratePanel.add(new JLabel("New price (RM)"));
        ratePanel.add(priceField);
        ratePanel.add(applyButton);

        content.add(new JScrollPane(tableArea), BorderLayout.CENTER);
        content.add(ratePanel, BorderLayout.SOUTH);
        return content;
    }

    // ---------------- behaviour ----------------

    private void doLogin()
    {
        String typed = new String(passField.getPassword());

        if (typed.equals(ADMIN_PASSWORD))
        {
            loggedIn = true;
            showCard("content");
            message("Welcome admin. You can now review the customer data.");
            refresh();
        }
        else
        {
            loggedIn = false;
            showCard("locked");
            message("Wrong password, please try again.");
        }
        passField.setText("");
    }

    private void showCard(String name)
    {
        CardLayout layout = (CardLayout) body.getLayout();
        layout.show(body, name);
    }

    public void refresh()
    {
        if (!loggedIn)
        {
            return;
        }

        Customer[] customers = hotel.getCustomers();
        int count = hotel.getCustomerCount();

        String header = String.format("%-14s %-18s %-12s %-16s %5s %-12s %10s\n",
            "IC NUMBER", "NAME", "FLOOR/ROOM", "ROOM TYPE", "DAYS", "TYPE", "TOTAL");
        String text = header;
        text = text + "------------------------------------------------------------------------------\n";

        for (int i = 0; i < count; i++)
        {
            Room room = customers[i].getRoom();
            text = text + String.format("%-14s %-18s %-12s %-16s %5s %-12s %10s\n",
                customers[i].getNoIc(),
                customers[i].getName(),
                (room.getFloor() + 1) + " / " + (room.getRoomNo() + 1),
                room.getType(),
                "" + customers[i].getDayIn(),
                customers[i].getCustomerType(),
                "RM" + String.format("%.2f", customers[i].calcTotal()));
        }

        if (count == 0)
        {
            text = text + "(no customer has checked in yet)\n";
        }

        text = text + "\nTotal customers checked in: " + count + "\n";
        text = text + "Total revenue: RM" + String.format("%.2f", hotel.totalRevenue()) + "\n";

        tableArea.setText(text);
        showCurrentPrice();
    }

    private void showCurrentPrice()
    {
        String type = (String) typeBox.getSelectedItem();
        if (type != null)
        {
            priceField.setText(String.format("%.2f", hotel.priceOf(type)));
        }
    }

    private void applyPrice()
    {
        String type = (String) typeBox.getSelectedItem();
        double newPrice;

        try
        {
            newPrice = Double.parseDouble(priceField.getText().trim());
        }
        catch (NumberFormatException ex)
        {
            message("Price must be a number.");
            return;
        }

        if (newPrice <= 0)
        {
            message("Price must be more than zero.");
            return;
        }

        int changed = hotel.updatePrice(type, newPrice);
        message("Updated " + changed + " room(s) of type " + type
            + " to RM" + String.format("%.2f", newPrice));
        main.refreshAll();
        main.saveQuietly();
    }

    private void message(String text)
    {
        messageLabel.setForeground(new Color(0, 110, 0));
        messageLabel.setText(text);
    }
}
