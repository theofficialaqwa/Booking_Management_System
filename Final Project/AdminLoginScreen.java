import javax.swing.*;
import java.awt.*;

/**
 * Screen 5 - Admin page.
 *
 * A single password gate in front of the admin side, exactly as drawn. The
 * password is the same one the console version used, so the report and the
 * demo do not disagree with each other.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class AdminLoginScreen extends Screen
{
    /** Same password as the C++ console version. */
    public static final String ADMIN_PASSWORD = "1234";

    private final JPasswordField passField = new JPasswordField();
    private final JLabel status = new JLabel(" ");

    public AdminLoginScreen(MainFrame app)
    {
        super(app);

        add(head("ADMIN PAGE", MainFrame.HOME), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody()
    {
        JPanel centre = new JPanel(new GridBagLayout());
        centre.setOpaque(false);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(420, 170));

        passField.setFont(BODY);
        passField.setMaximumSize(new Dimension(420, 34));

        JButton submit = new JButton("submit");
        submit.setFont(BODY);
        submit.setBackground(BLOCK);
        submit.setOpaque(true);
        submit.setFocusPainted(false);
        submit.setAlignmentX(Component.RIGHT_ALIGNMENT);
        submit.setPreferredSize(new Dimension(150, 38));
        submit.setMaximumSize(new Dimension(150, 38));
        submit.addActionListener(e -> check());

        passField.addActionListener(e -> check());

        form.add(field("PASSWORD", passField));
        form.add(Box.createVerticalStrut(16));

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(submit);
        form.add(buttonRow);
        form.add(Box.createVerticalStrut(10));

        status.setFont(SMALL);
        status.setForeground(FULL);
        form.add(status);

        centre.add(form);
        return centre;
    }

    private void check()
    {
        String typed = new String(passField.getPassword());

        if (!typed.equals(ADMIN_PASSWORD))
        {
            status.setText("Wrong password, please try again.");
            passField.setText("");
            return;
        }

        passField.setText("");
        status.setText(" ");
        app.unlockAdmin(true);
        app.go(MainFrame.ADMIN_MENU);
    }

    @Override
    public void onShow()
    {
        passField.setText("");
        status.setText(" ");
        passField.requestFocusInWindow();
    }
}
