import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame
{
    private static final long serialVersionUID = 1L;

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

    private Account currentAccount;

    private Room pendingRoom;

    private boolean adminUnlocked = false;

    public MainFrame()
    {
        super("Transylvania's Hotel - Booking Management System");

        hotel = new Hotel();
        data = new DataManager();
        accounts = new AccountManager();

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

    // Navigation
    private void addScreen(String key, Screen screen)
    {
        screens.put(key, screen);
        deck.add(screen, key);
    }

    public void go(String key)
    {
        Screen screen = screens.get(key);
        if (screen == null) return;

        cards.show(deck, key);
        screen.onShow();
    }

    public void openRegister(String type)
    {
        openRegister(type, null);
    }

    public void openRegister(String type, Room room)
    {
        pendingRoom = room;
        registerScreen.holdRoom(room);
        registerScreen.prefill(type);
        go(REGISTER);
    }

    public Room takePendingRoom()
    {
        Room room = pendingRoom;
        pendingRoom = null;
        return room;
    }

    // Lets go of a held room without booking it, e.g. when the guest picks
    // another room type, which the held room cannot satisfy
    public void releasePendingRoom()
    {
        pendingRoom = null;
    }

    // Save
    public void save()
    {
        data.save(hotel);
        accounts.save();
    }

    public Hotel getHotel()
    {
        return hotel;
    }

    // Session
    public AccountManager accounts()
    {
        return accounts;
    }

    public Account currentAccount()
    {
        return currentAccount;
    }

    public void signIn(Account account)
    {
        currentAccount = account;
        adminUnlocked = false;
    }

    public void signInAsAdmin()
    {
        currentAccount = null;
        adminUnlocked = true;
    }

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

    // Menu
    private JMenuBar buildMenu()
    {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");

        JMenuItem saveNow = new JMenuItem("Save now");
        saveNow.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
            Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        saveNow.addActionListener(e -> {
            save();
            JOptionPane.showMessageDialog(this, "All hotel data and accounts saved.",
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
            + "CSC435 group project",
            "Hotel booking", JOptionPane.INFORMATION_MESSAGE));
        help.add(about);

        bar.add(file);
        bar.add(help);
        return bar;
    }

    // Start
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
