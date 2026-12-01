import javax.swing.*;
import java.awt.*;

/**
 * The main window of the booking system.
 * Holds the tabbed pane (Home, Check In, Checkout, Admin, Summary) and the menu bar.
 *
 * @author Group CSC435
 * @version 1.0
 */
public class MainFrame extends JFrame
{
    private Hotel hotel;
    private DataManager data;
    private JTabbedPane tabs;
    private HomePanel homePanel;
    private CheckInPanel checkInPanel;
    private CheckOutPanel checkOutPanel;
    private AdminPanel adminPanel;
    private SummaryPanel summaryPanel;

    public MainFrame()
    {
        setTitle("Transylvania's Hotel - Booking Management System");
        hotel = new Hotel();
        data = new DataManager();

        // load before the panels are built, so they open with the saved data
        String loadMessage = data.load(hotel);

        homePanel     = new HomePanel(hotel);
        checkOutPanel = new CheckOutPanel(hotel, this);
        adminPanel    = new AdminPanel(hotel, this);
        summaryPanel  = new SummaryPanel(hotel);
        checkInPanel  = new CheckInPanel(hotel, this);

        tabs = new JTabbedPane();
        tabs.addTab("Home", homePanel);
        tabs.addTab("Check In", checkInPanel);
        tabs.addTab("Checkout", checkOutPanel);
        tabs.addTab("Admin (CRUD)", adminPanel);
        tabs.addTab("Summary", summaryPanel);
        tabs.addChangeListener(e -> refreshAll());

        setJMenuBar(buildMenu());
        add(tabs, BorderLayout.CENTER);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // closing the window must not throw away the day's bookings and sales
        addWindowListener(new java.awt.event.WindowAdapter()
        {
            public void windowClosing(java.awt.event.WindowEvent e)
            {
                saveQuietly();
            }
        });
        setSize(1120, 740);
        setLocationRelativeTo(null);
        refreshAll();
        homePanel.showFileStatus(loadMessage);
    }

    /** Every panel redraws itself from the hotel data. */
    public void refreshAll()
    {
        homePanel.refresh();
        checkInPanel.refresh();
        checkOutPanel.refresh();
        adminPanel.refresh();
        summaryPanel.refresh();
    }

    /** Used by the check-in form: show the new booking's receipt right away. */
    public void showReceiptFor(String noIc)
    {
        checkOutPanel.selectCustomer(noIc);
        tabs.setSelectedComponent(checkOutPanel);
    }

    private JMenuBar buildMenu()
    {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");

        JMenuItem save = new JMenuItem("Save data");
        save.addActionListener(e -> saveData());
        file.add(save);

        JMenuItem load = new JMenuItem("Load data");
        load.addActionListener(e -> loadData());
        file.add(load);

        file.addSeparator();

        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        file.add(exit);
        bar.add(file);

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Transylvania's Hotel - Booking Management System\n"
          + "CSC435 Object-Oriented Programming\n\n"
          + "Java Swing version of our CSC099 console project.",
            "About", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);
        bar.add(help);

        return bar;
    }

    /**
     * Saves without asking, and without a dialog. Called after every change that
     * touches the data (check in, check out, price edit) and when the window
     * closes, so nothing is ever left only in memory.
     */
    public void saveQuietly()
    {
        boolean ok = data.save(hotel);

        homePanel.showFileStatus(ok
            ? "Auto-saved " + hotel.getCustomerCount() + " booking(s) and "
              + hotel.getSalesCount() + " sale(s) to " + DataManager.BOOKING_FILE
              + " / " + DataManager.SALES_FILE
            : "AUTO-SAVE FAILED - the data is only in memory. Check the project folder is writable.");
    }

    /** File -> Save data: writes the three text files. */
    private void saveData()
    {
        boolean ok = data.save(hotel);

        String message;
        if (ok)
        {
            message = "Saved " + hotel.getCustomerCount() + " booking(s), "
                    + hotel.getSalesCount() + " completed sale(s) and "
                    + hotel.getRoomTypes().length + " room rate(s) to "
                    + DataManager.BOOKING_FILE + ", " + DataManager.SALES_FILE
                    + " and " + DataManager.PRICE_FILE + ".";
        }
        else
        {
            message = "Save failed - check that the project folder is writable.";
        }

        homePanel.showFileStatus(message);
        JOptionPane.showMessageDialog(this, message,
            ok ? "Data saved" : "Save failed",
            ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    /** File -> Load data: replaces what is on screen with what is in the files. */
    private void loadData()
    {
        int answer = JOptionPane.showConfirmDialog(this,
            "Load the saved files? Anything not saved will be replaced.",
            "Load data", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) return;

        hotel.reset();                 // start clean, or rows would be duplicated
        String message = data.load(hotel);

        refreshAll();
        homePanel.showFileStatus(message);
        JOptionPane.showMessageDialog(this, message, "Data loaded",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args)
    {
        try
        {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        }
        catch (Exception ex)
        {
            // keep the default look and feel
        }

        SwingUtilities.invokeLater(new Runnable()
        {
            public void run()
            {
                new MainFrame().setVisible(true);
            }
        });
    }
}
