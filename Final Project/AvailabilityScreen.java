import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Screen 2 - Room availability.
 *
 * A floor plan instead of a grid: rooms 1-6 along the top corridor, the lift in
 * the middle, rooms 7-12 along the bottom, stairs opposite the lift. Green is
 * an empty room, red is a booked one, and the counts for the floor are under
 * the plan - the numbers live here, not on the home page.
 *
 * Clicking a room reports what it is. Booking starts in phase 3.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class AvailabilityScreen extends Screen
{
    /**
     * A "fill the width" cap for BoxLayout. Integer.MAX_VALUE overflows its
     * cross-axis arithmetic: the strip renders half-width and the floor
     * buttons come out centred.
     */
    private static final int WIDE = 4096;

    private static final Color EMPTY = new Color(126, 200, 118);
    private static final Color FULL = new Color(232, 84, 84);

    private static final int LIFT_COLUMN = 3;

    private final JButton[][] cells = new JButton[2][7];
    private final JToggleButton[] floorButtons = new JToggleButton[3];
    private final JLabel status = new JLabel(" ");
    private int floor = 0;

    public AvailabilityScreen(MainFrame app)
    {
        super(app);

        add(buildTop(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        add(buildLegend(), BorderLayout.SOUTH);
    }

    // ---------- layout ----------

    private JPanel buildTop()
    {
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(backButton(MainFrame.HOME), BorderLayout.WEST);

        JLabel instruction = bar("Please click the floor and room that you prefer to register", 42);
        instruction.setFont(BODY);
        instruction.setHorizontalAlignment(SwingConstants.LEFT);
        top.add(instruction, BorderLayout.CENTER);

        return top;
    }

    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.add(buildFloors(), BorderLayout.WEST);
        body.add(buildPlan(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildFloors()
    {
        JPanel box = new JPanel(new BorderLayout(0, 10));
        box.setBackground(PAPER);
        box.setBorder(new LineBorder(INK, 1));
        box.setPreferredSize(new Dimension(120, 0));

        JLabel title = bar("FLOOR", 48);
        title.setFont(BODY);
        box.add(title, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(new EmptyBorder(18, 18, 18, 18));

        ButtonGroup group = new ButtonGroup();

        for (int i = 0; i < 3; i++)
        {
            final int chosen = i;

            JToggleButton button = new JToggleButton("" + (i + 1));
            button.setFont(BODY);
            button.setFocusPainted(false);
            button.setBackground(BLOCK);
            button.setOpaque(true);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setPreferredSize(new Dimension(84, 74));
            button.setMaximumSize(new Dimension(WIDE, 74));
            button.addActionListener(e -> { floor = chosen; refresh(); });

            group.add(button);
            list.add(button);
            list.add(Box.createVerticalStrut(12));
            floorButtons[i] = button;
        }
        list.add(Box.createVerticalGlue());
        floorButtons[0].setSelected(true);

        box.add(list, BorderLayout.CENTER);
        return box;
    }

    private JPanel buildPlan()
    {
        JPanel plan = new JPanel();
        plan.setLayout(new BoxLayout(plan, BoxLayout.Y_AXIS));
        plan.setBackground(PAPER);
        plan.setBorder(new LineBorder(INK, 2));

        JPanel top = new JPanel(new GridLayout(1, 7, 8, 8));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(14, 14, 6, 14));
        top.setPreferredSize(new Dimension(10, 130));
        top.setMaximumSize(new Dimension(WIDE, 130));

        JPanel bottom = new JPanel(new GridLayout(1, 7, 8, 8));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(6, 14, 14, 14));
        bottom.setPreferredSize(new Dimension(10, 130));
        bottom.setMaximumSize(new Dimension(WIDE, 130));

        for (int col = 0; col < 7; col++)
        {
            top.add(cell(0, col));
            bottom.add(cell(1, col));
        }

        // the corridor the two rows of doors open onto
        JPanel corridor = new JPanel();
        corridor.setOpaque(true);
        corridor.setBackground(BLOCK);
        corridor.setPreferredSize(new Dimension(10, 40));
        corridor.setMaximumSize(new Dimension(WIDE, 40));

        plan.add(top);
        plan.add(corridor);
        plan.add(bottom);
        plan.add(Box.createVerticalGlue());

        // the plan keeps its own height instead of stretching down the screen
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(plan, BorderLayout.NORTH);
        return wrapper;
    }

    /**
     * One slot of the plan. Column 3 is the lift on the top row and the stairs
     * on the bottom row; everything else is a room.
     */
    private JComponent cell(int row, int col)
    {
        if (col == LIFT_COLUMN)
        {
            JLabel label = new JLabel(row == 0 ? "LIFT" : "STAIRS", SwingConstants.CENTER);
            label.setOpaque(true);
            label.setBackground(BLOCK);
            label.setForeground(INK);
            label.setFont(BODY);
            return label;
        }

        final int roomNo = roomNoAt(row, col);

        JButton button = new JButton();
        button.setFont(SMALL);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBackground(BLOCK);
        button.setForeground(INK);
        button.setMargin(new Insets(4, 2, 4, 2));
        button.addActionListener(e -> pick(roomNo));

        cells[row][col] = button;
        return button;
    }

    /** Wireframe numbering: 1-6 left to right on top, 12-7 on the bottom. */
    private int roomNoAt(int row, int col)
    {
        int index = (col < LIFT_COLUMN) ? col : col - 1;

        if (row == 0) return index;          // 0..5  -> rooms 1..6
        return 11 - index;                   // 11..6 -> rooms 12..7
    }

    private JPanel buildLegend()
    {
        JPanel legend = new JPanel(new BorderLayout(10, 0));
        legend.setOpaque(false);
        legend.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel keys = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        keys.setOpaque(false);
        keys.add(swatch("empty", EMPTY));
        keys.add(swatch("full", FULL));

        status.setFont(SMALL);
        status.setForeground(INK);

        legend.add(keys, BorderLayout.WEST);
        legend.add(status, BorderLayout.EAST);
        return legend;
    }

    private JPanel swatch(String text, Color color)
    {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        item.setOpaque(false);

        JLabel box = new JLabel("     ");
        box.setOpaque(true);
        box.setBackground(color);
        box.setBorder(new LineBorder(Color.GRAY));

        JLabel label = new JLabel(text);
        label.setFont(BODY);
        label.setForeground(INK);

        item.add(box);
        item.add(label);
        return item;
    }

    // ---------- actions ----------

    private void pick(int roomNo)
    {
        Room room = hotel().findRoom(floor, roomNo);

        if (room == null) return;

        if (!room.isAvailable())
        {
            warn("Room " + (roomNo + 1) + " on floor " + (floor + 1)
                + " is already occupied.");
            return;
        }

        // Booking arrives with the registration screen; until then, confirm
        // that the right room was picked.
        say("Floor " + (floor + 1) + ", Room " + (roomNo + 1) + "\n"
            + room.getType() + " - " + money(room.getPrice()) + " per night\n\n"
            + "This room is available. Registering a guest comes in phase 3.");
    }

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        floorButtons[floor].setSelected(true);
        refresh();
    }

    private void refresh()
    {
        int free = 0;
        int booked = 0;

        for (int row = 0; row < 2; row++)
        {
            for (int col = 0; col < 7; col++)
            {
                JButton button = cells[row][col];
                if (button == null) continue;

                int roomNo = roomNoAt(row, col);
                Room room = hotel().findRoom(floor, roomNo);

                if (room == null)
                {
                    button.setText("");
                    continue;
                }

                button.setText("<html><div style='text-align:center'>ROOM " + (roomNo + 1)
                    + "<br><font size='2'>" + room.getType() + "</font></div></html>");

                if (room.isAvailable())
                {
                    button.setBackground(EMPTY);
                    free++;
                }
                else
                {
                    button.setBackground(FULL);
                    booked++;
                }

                button.setToolTipText("Floor " + (floor + 1) + " / Room " + (roomNo + 1)
                    + " - " + room.getType() + " - " + money(room.getPrice())
                    + (room.isAvailable() ? " - available" : " - booked"));
            }
        }

        status.setText("Floor " + (floor + 1) + "   empty: " + free + "   full: " + booked);
    }
}
