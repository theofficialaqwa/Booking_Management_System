import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.Calendar;

// A date entry box: type dd/mm/yyyy, or click the button and pick the day
// from a month calendar. The date is stored as yyyy-MM-dd (see getIso), the
// same format the CSV files and the reports use.
public class DatePicker extends JPanel
{
    private static final String[] WEEK = { "Mo", "Tu", "We", "Th", "Fr", "Sa", "Su" };

    private static final String[] MONTHS =
    {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    };

    private final JTextField field = new JTextField();
    private final JButton button = new JButton("Cal");

    // Month the calendar is showing
    private final Calendar shown = Calendar.getInstance();

    private JPopupMenu popup;
    private JLabel monthLabel;
    private JPanel grid;

    public DatePicker()
    {
        super(new BorderLayout(4, 0));
        setOpaque(false);

        field.setToolTipText("dd/mm/yyyy - or pick the day from the calendar");
        button.setToolTipText("Pick a date from the calendar");
        button.setMargin(new Insets(0, 6, 0, 6));
        button.setFocusPainted(false);
        button.addActionListener(e -> openCalendar());

        add(field, BorderLayout.CENTER);
        add(button, BorderLayout.EAST);
    }

    public JTextField getField()
    {
        return field;
    }

    public String getText()
    {
        return field.getText().trim();
    }

    // The date as yyyy-MM-dd, or "" when the box is empty or not a real date
    public String getIso()
    {
        String text = getText();
        if (text.length() == 0) return "";

        String iso = Customer.parseDate(text);
        return (iso == null) ? "" : iso;
    }

    public void setIso(String iso)
    {
        field.setText((iso == null || iso.trim().length() == 0) ? "" : Customer.displayDate(iso));
    }

    public void clear()
    {
        field.setText("");
    }

    // Enables or disables the box and its calendar button together
    @Override
    public void setEnabled(boolean enabled)
    {
        super.setEnabled(enabled);
        field.setEnabled(enabled);
        button.setEnabled(enabled);
    }

    // Calendar
    private void openCalendar()
    {
        String iso = getIso();

        if (iso.length() == 10)
        {
            shown.set(Integer.parseInt(iso.substring(0, 4)),
                      Integer.parseInt(iso.substring(5, 7)) - 1,
                      Integer.parseInt(iso.substring(8, 10)));
        }

        if (popup == null) popup = buildPopup();

        render();
        popup.show(field, 0, field.getHeight());
    }

    private JPopupMenu buildPopup()
    {
        JPopupMenu menu = new JPopupMenu();

        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JButton prev = arrow("<");
        JButton next = arrow(">");

        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(monthLabel.getFont().deriveFont(Font.BOLD));

        prev.addActionListener(e ->
        {
            shown.add(Calendar.MONTH, -1);
            render();
        });

        next.addActionListener(e ->
        {
            shown.add(Calendar.MONTH, 1);
            render();
        });

        JPanel head = new JPanel(new BorderLayout(6, 0));
        head.add(prev, BorderLayout.WEST);
        head.add(monthLabel, BorderLayout.CENTER);
        head.add(next, BorderLayout.EAST);

        grid = new JPanel(new GridLayout(0, 7, 2, 2));

        panel.add(head, BorderLayout.NORTH);
        panel.add(grid, BorderLayout.CENTER);
        menu.add(panel);
        return menu;
    }

    private JButton arrow(String text)
    {
        JButton button = new JButton(text);
        button.setMargin(new Insets(0, 6, 0, 6));
        button.setFocusPainted(false);
        return button;
    }

    private void render()
    {
        monthLabel.setText(MONTHS[shown.get(Calendar.MONTH)] + " " + shown.get(Calendar.YEAR));

        grid.removeAll();

        for (int i = 0; i < WEEK.length; i++)
        {
            JLabel day = new JLabel(WEEK[i], SwingConstants.CENTER);
            day.setFont(day.getFont().deriveFont(Font.BOLD));
            grid.add(day);
        }

        Calendar first = (Calendar) shown.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);

        // Monday first: Calendar counts Sunday as 1
        int lead = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7;

        for (int i = 0; i < lead; i++)
        {
            grid.add(new JLabel(""));
        }

        int days = first.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int d = 1; d <= days; d++)
        {
            JButton day = new JButton("" + d);
            day.setMargin(new Insets(2, 4, 2, 4));
            day.setFocusPainted(false);

            int chosen = d;
            day.addActionListener(e -> pick(chosen));
            grid.add(day);
        }

        grid.revalidate();
        grid.repaint();
    }

    private void pick(int day)
    {
        shown.set(Calendar.DAY_OF_MONTH, day);

        String iso = String.format("%04d-%02d-%02d",
            shown.get(Calendar.YEAR), shown.get(Calendar.MONTH) + 1, day);

        field.setText(Customer.displayDate(iso));
        popup.setVisible(false);
    }
}
