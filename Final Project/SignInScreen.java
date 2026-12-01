import javax.swing.*;
import java.awt.*;

/**
 * Screen 5 - Sign in.
 *
 * One door for two kinds of user. The identifier decides which: "admin" is the
 * hardcoded staff login, anything else is read as an identity card and looked
 * up in accounts.csv. Guests only ever have twelve digits, so the two can never
 * be mistaken for each other.
 *
 * A wrong password does not say which half was wrong - it would tell anyone
 * that a card is registered.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class SignInScreen extends Screen
{
    private final JTextField idField = new JTextField();
    private final JPasswordField passField = new JPasswordField();
    private final JLabel status = new JLabel(" ");

    public SignInScreen(MainFrame app)
    {
        super(app);

        add(head("SIGN IN", MainFrame.HOME), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody()
    {
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(430, 320));

        idField.setFont(BODY);
        passField.setFont(BODY);
        idField.addActionListener(e -> attempt());
        passField.addActionListener(e -> attempt());

        form.add(field("Identity card or username", idField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Password", passField));
        form.add(Box.createVerticalStrut(18));

        JButton submit = new JButton("submit");
        submit.setFont(BODY);
        submit.setBackground(BLOCK);
        submit.setOpaque(true);
        submit.setFocusPainted(false);
        submit.setPreferredSize(new Dimension(150, 38));
        submit.addActionListener(e -> attempt());

        JButton signUp = new JButton("create an account");
        signUp.setFont(SMALL);
        signUp.setBackground(CARD);
        signUp.setOpaque(true);
        signUp.setFocusPainted(false);
        signUp.setPreferredSize(new Dimension(170, 38));
        signUp.addActionListener(e -> app.go(MainFrame.SIGN_UP));

        JPanel buttonRow = new JPanel(new BorderLayout(10, 0));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonRow.setMaximumSize(new Dimension(WIDE, 42));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(submit);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(signUp);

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
            + "<font size='2'>Guests sign in with the identity card they registered,<br>"
            + "staff with the admin username.</font></div></html>", SwingConstants.CENTER);
        hint.setFont(SMALL);
        hint.setForeground(INK);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(hint);

        centre.add(form);
        return centre;
    }

    // ---------- actions ----------

    private void attempt()
    {
        String identifier = idField.getText().trim();
        String password = new String(passField.getPassword());

        if (identifier.length() == 0)
        {
            status.setText("Enter an identity card number or the staff username.");
            return;
        }

        if (Admin.isAdminName(identifier))
        {
            if (Admin.authenticate(identifier, password))
            {
                clear();
                app.signInAsAdmin();
                app.go(MainFrame.ADMIN_MENU);
            }
            else
            {
                status.setText("Wrong staff password.");
                passField.setText("");
            }
            return;
        }

        String ic = IdentityCard.clean(identifier);

        if (ic.length() == 0)
        {
            status.setText("That is neither a staff username nor an identity card number.");
            return;
        }

        Account account = app.accounts().authenticate(ic, password);

        if (account == null)
        {
            // the same sentence for "no such card" and "wrong password": saying
            // which would tell a stranger that a card is registered
            status.setText("Wrong identity card or password.");
            passField.setText("");
            return;
        }

        clear();
        app.signIn(account);
        app.go(MainFrame.MY_STAY);
    }

    private void clear()
    {
        idField.setText("");
        passField.setText("");
        status.setText(" ");
    }

    @Override
    public void onShow()
    {
        clear();
        idField.requestFocusInWindow();
    }
}
