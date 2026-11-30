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

        homePanel     = new HomePanel(hotel);
        checkOutPanel = new CheckOutPanel(hotel);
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
        setSize(1120, 740);
        setLocationRelativeTo(null);
        refreshAll();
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
