import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The main window - a flow of screens instead of a row of tabs.
 *
 * Phase 1: the deck, the navigation and the home screen. Screens 2-9 are
 * placeholders that say what they will become; each later phase replaces one.
 *
 * The model (Hotel, Room, Customer) and DataManager are untouched.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class MainFrame extends JFrame
{
    public static final String HOME = "home";
    public static final String AVAIL = "availability";
    public static final String REGISTER = "register";
    public static final String CHECKOUT = "checkout";
    public static final String SIGN_IN = "signIn";
    public static final String SIGN_UP = "signUp";
    public static final String MY_STAY = "myStay";
    public static final String ADMIN_MENU = "adminMenu";
    public static final String ROOM_DATA = "roomData";
    public static final String CUSTOMER_DATA = "customerData";
    public static final String SUMMARY = "summary";

    private final Hotel hotel;
    private final DataManager data;
    private final CardLayout cards;
    private final JPanel deck;
    private final Map<String, Screen> screens;
    private final RegisterScreen registerScreen;
    private final AccountManager accounts;

    /** Who is signed in, or null. The admin is never an Account. */
    private Account currentAccount;

    /** Set by signing in as staff; every admin screen checks it in onShow(). */
    private boolean adminUnlocked = false;

    public MainFrame()
    {
        super("Transylvania's Hotel - Booking Management System");

        hotel = new Hotel();
        data = new DataManager();
        accounts = new AccountManager();

        // Nothing is printed: a print makes BlueJ open its terminal window on
        // top of the app, and the loaded data is visible on the screens anyway.
        data.load(hotel);
        accounts.load();

        cards = new CardLayout();
        deck = new JPanel(cards);
        screens = new LinkedHashMap<String, Screen>();

        registerScreen = new RegisterScreen(this);

        addScreen(HOME, new HomeScreen(this));
        addScreen(AVAIL, new AvailabilityScreen(this));
        addScreen(REGISTER, registerScreen);
        addScreen(CHECKOUT, new CheckOutScreen(this));
        addScreen(SIGN_IN, new SignInScreen(this));
        addScreen(SIGN_UP, new SignUpScreen(this));
        addScreen(MY_STAY, new MyStayScreen(this));
        addScreen(ADMIN_MENU, new AdminMenuScreen(this));
        addScreen(ROOM_DATA, new RoomDataScreen(this));

        addScreen(CUSTOMER_DATA, new CustomerDataScreen(this));
        addScreen(SUMMARY, new SummaryScreen(this));

        setContentPane(deck);
        setJMenuBar(buildMenu());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                save();
                dispose();
            }
        });

        setSize(1240, 800);
        setMinimumSize(new Dimension(1040, 700));
        setLocationRelativeTo(null);

        go(HOME);
    }

    // ---------- navigation ----------

    private void addScreen(String key, Screen screen)
    {
        screens.put(key, screen);
        deck.add(screen, key);
    }

    /** Shows a screen and lets it refresh itself. */
    public void go(String key)
    {
        Screen screen = screens.get(key);
        if (screen == null) return;

        cards.show(deck, key);
        screen.onShow();
    }

    /** Jump to registration with the room type chosen on the floor plan. */
    public void openRegister(String type)
    {
        registerScreen.prefill(type);
        go(REGISTER);
    }

    /** The screen currently on top. */
    private Screen current()
    {
        for (Screen screen : screens.values())
        {
            if (screen.isVisible()) return screen;
        }
        return null;
    }

    /** Still called by the old tabbed panels; refreshes what is on screen. */
    public void refreshAll()
    {
        Screen screen = current();
        if (screen != null) screen.onShow();
    }

    /** Called by every screen that changes the data - bookings and accounts. */
    public void save()
    {
        data.save(hotel);
        accounts.save();
    }

    /**
     * Save without a dialog, for the old tabbed panels that call it after a
     * booking. Kept while they are still in the tree; they go away in a later
     * phase, and so does this method.
     */
    public void saveQuietly()
    {
        data.save(hotel);
    }

    public Hotel getHotel()
    {
        return hotel;
    }

    public AccountManager accounts()
    {
        return accounts;
    }

    /** The signed-in guest, or null for a visitor or the staff. */
    public Account currentAccount()
    {
        return currentAccount;
    }

    /** A guest signed in: they are a Member while the session lasts. */
    public void signIn(Account account)
    {
        currentAccount = account;
        adminUnlocked = false;
    }

    /** The staff signed in: no guest, only the admin side. */
    public void signInAsAdmin()
    {
        currentAccount = null;
        adminUnlocked = true;
    }

    /** Ends whichever session is open and returns to the front page. */
    public void signOut()
    {
        currentAccount = null;
        adminUnlocked = false;
        go(HOME);
    }

    public boolean isAdminUnlocked()
    {
        return adminUnlocked;
    }

    // ---------- menu ----------

    private JMenuBar buildMenu()
    {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");

        JMenuItem saveNow = new JMenuItem("Save now");
        saveNow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
            Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        saveNow.addActionListener(e -> {
            save();
            JOptionPane.showMessageDialog(this, "Saved to hotel_database.csv.",
                "Hotel booking", JOptionPane.INFORMATION_MESSAGE);
        });

        JMenuItem exit = new JMenuItem("Save and exit");
        exit.addActionListener(e -> { save(); dispose(); });

        file.add(saveNow);
        file.addSeparator();
        file.add(exit);

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Transylvania's Hotel - Booking Management System\n"
            + "CSC435 group project\n\nPhase 1: navigation + home screen.",
            "Hotel booking", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        bar.add(file);
        bar.add(help);
        return bar;
    }

    // ---------- start ----------

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(new Runnable()
        {
            public void run()
            {
                new MainFrame().setVisible(true);
            }
        });
    }
}
