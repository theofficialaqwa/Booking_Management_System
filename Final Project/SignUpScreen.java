import javax.swing.*;
import java.awt.*;

/**
 * Screen 6 - Sign up.
 *
 * Creates a guest account: identity card, name, password twice. The confirm
 * field is not decoration - there is no password reset in this build, so a
 * typo here would lock that guest out of their own account for good.
 *
 * Signing up also signs the guest in: making them type it all again would
 * only invite a second mistake.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class SignUpScreen extends Screen
{
    /** Shortest password accepted. */
    private static final int MIN_PASSWORD = 8;

    private final JTextField icField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final JLabel status = new JLabel(" ");

    public SignUpScreen(MainFrame app)
    {
        super(app);

        add(head("SIGN UP", MainFrame.HOME), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody()
    {
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(430, 400));

        icField.setFont(BODY);
        nameField.setFont(BODY);
        passField.setFont(BODY);
        confirmField.setFont(BODY);

        form.add(field("Identity Card", icField));
        form.add(Box.createVerticalStrut(10));
        form.add(field("Name", nameField));
        form.add(Box.createVerticalStrut(10));
        form.add(field("Password (at least " + MIN_PASSWORD + " characters)", passField));
        form.add(Box.createVerticalStrut(10));
        form.add(field("Confirm Password", confirmField));
        form.add(Box.createVerticalStrut(16));

        JButton submit = new JButton("create account");
        submit.setFont(BODY);
        submit.setBackground(BLOCK);
        submit.setOpaque(true);
        submit.setFocusPainted(false);
        submit.setPreferredSize(new Dimension(190, 38));
        submit.addActionListener(e -> register());

        JButton back = new JButton("I already have one");
        back.setFont(SMALL);
        back.setBackground(CARD);
        back.setOpaque(true);
        back.setFocusPainted(false);
        back.setPreferredSize(new Dimension(170, 38));
        back.addActionListener(e -> app.go(MainFrame.SIGN_IN));

        JPanel buttonRow = new JPanel(new BorderLayout(10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(WIDE, 42));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(submit);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(back);

        buttonRow.add(left, BorderLayout.WEST);
        buttonRow.add(right, BorderLayout.EAST);

        form.add(buttonRow);
        form.add(Box.createVerticalStrut(12));

        status.setFont(SMALL);
        status.setForeground(FULL);
        status.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(status);

        form.add(Box.createVerticalGlue());

        JLabel hint = new JLabel("<html><div style='text-align:center'>"
            + "<font size='2'>Creating an account makes you a Member:<br>"
            + "10% off every stay you book while signed in.</font></div></html>",
            SwingConstants.CENTER);
        hint.setFont(SMALL);
        hint.setForeground(INK);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(hint);

        centre.add(form);
        return centre;
    }

    // ---------- actions ----------

    private void register()
    {
        String ic = icField.getText().trim();
        String name = nameField.getText().trim();
        String password = new String(passField.getPassword());
        String confirm = new String(confirmField.getPassword());

        String icProblem = IdentityCard.problem(ic);
        if (icProblem != null) { status.setText(icProblem); return; }
        if (name.length() == 0) { status.setText("Please enter your name."); return; }

        ic = IdentityCard.clean(ic);

        if (password.length() < MIN_PASSWORD)
        {
            status.setText("Password must be at least " + MIN_PASSWORD + " characters.");
            return;
        }

        if (!password.equals(confirm))
        {
            status.setText("The two passwords do not match.");
            confirmField.setText("");
            return;
        }

        if (app.accounts().isRegistered(ic))
        {
            status.setText("That identity card already has an account - sign in instead.");
            return;
        }

        if (!app.accounts().register(ic, name, password))
        {
            status.setText("Could not create the account. Try again.");
            return;
        }

        app.save();       // the accounts file is written with the booking file

        Account account = app.accounts().find(ic);

        clear();
        app.signIn(account);
        app.go(MainFrame.MY_STAY);
    }

    private void clear()
    {
        icField.setText("");
        nameField.setText("");
        passField.setText("");
        confirmField.setText("");
        status.setText(" ");
    }

    @Override
    public void onShow()
    {
        clear();
        icField.requestFocusInWindow();
    }
}
