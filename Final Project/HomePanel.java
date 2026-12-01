import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Module 1 - Home.
 * Shows the hotel banner (image), the hotel information (labels),
 * and the live layout of all 3 floors x 12 rooms (port of ViewHotel).
 *
 * @author Group CSC435
 * @version 1.0
 */
public class HomePanel extends JPanel
{
    private Hotel hotel;
    private JLabel[][] roomLabels;
    private JLabel counterLabel;
    private JLabel refreshLabel;
    private JLabel fileLabel;

    public HomePanel(Hotel hotel)
    {
        this.hotel = hotel;
        this.roomLabels = new JLabel[3][12];

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildBanner(), BorderLayout.NORTH);
        add(buildInfo(), BorderLayout.WEST);
        add(buildFloorMap(), BorderLayout.CENTER);
        add(buildCounter(), BorderLayout.SOUTH);
    }

    private JLabel buildBanner()
    {
        JLabel banner;
        ImageIcon icon = new ImageIcon("hotel_banner.png");

        if (icon.getIconWidth() > 0)
        {
            banner = new JLabel(icon);
        }
        else
        {
            // fallback when the picture file is not found
            banner = new JLabel("TRANSLYVANIA'S HOTEL", SwingConstants.CENTER);
            banner.setFont(new Font("Serif", Font.BOLD, 34));
            banner.setOpaque(true);
            banner.setBackground(new Color(28, 42, 74));
            banner.setForeground(Color.WHITE);
            banner.setPreferredSize(new Dimension(900, 130));
        }
        return banner;
    }

    private JPanel buildInfo()
    {
        JPanel info = new JPanel(new GridLayout(0, 1, 4, 4));
        info.setBorder(BorderFactory.createTitledBorder("Hotel Information"));
        info.setPreferredSize(new Dimension(300, 400));

        info.add(new JLabel("Welcome to Transylvania's Hotel"));
        info.add(new JLabel("Jalan Bukit Nusantara, 40450 Shah Alam"));
        info.add(new JLabel("Rating: ****  (4 star)"));
        info.add(new JLabel("Floors: 3"));
        info.add(new JLabel("Rooms : 36"));
        info.add(new JLabel("Check-in : 2:00 p.m."));
        info.add(new JLabel("Check-out: 12:00 p.m."));
        info.add(new JLabel(" "));
        info.add(new JLabel("Green = available room"));
        info.add(new JLabel("Red   = room is booked"));
        return info;
    }

    private JPanel buildFloorMap()
    {
        JPanel map = new JPanel(new GridLayout(3, 12, 5, 5));
        map.setBorder(BorderFactory.createTitledBorder("Hotel Room and Floor"));

        for (int floor = 0; floor < 3; floor++)
        {
            for (int room = 0; room < 12; room++)
            {
                JLabel label = new JLabel("R" + (room + 1), SwingConstants.CENTER);
                label.setOpaque(true);
                label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));
                roomLabels[floor][room] = label;
                map.add(label);
            }
        }
        return map;
    }

    private JPanel buildCounter()
    {
        JPanel row = new JPanel(new BorderLayout(8, 8));

        counterLabel = new JLabel(" ");
        counterLabel.setFont(counterLabel.getFont().deriveFont(Font.BOLD, 14f));

        refreshLabel = new JLabel("Floor 1, 2, 3 left to right - hover a room to see its details");
        refreshLabel.setFont(refreshLabel.getFont().deriveFont(Font.PLAIN, 11f));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refresh());

        row.add(counterLabel, BorderLayout.WEST);
        row.add(refreshLabel, BorderLayout.CENTER);
        row.add(refreshButton, BorderLayout.EAST);

        // tells the user whether the last save/load worked - the text file part
        fileLabel = new JLabel(" ");
        fileLabel.setFont(fileLabel.getFont().deriveFont(Font.PLAIN, 11f));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(row, BorderLayout.CENTER);
        bottom.add(fileLabel, BorderLayout.SOUTH);
        return bottom;
    }

    /** Shows what the last save or load did (file names, counts). */
    public void showFileStatus(String text)
    {
        fileLabel.setText(text);
    }

    /** Re-colours every room and updates the counters. */
    public void refresh()
    {
        Room[] rooms = hotel.getRooms();
        int available = 0;

        for (int i = 0; i < rooms.length; i++)
        {
            int floor = rooms[i].getFloor();
            int room  = rooms[i].getRoomNo();
            JLabel label = roomLabels[floor][room];

            if (rooms[i].isAvailable())
            {
                label.setBackground(new Color(198, 232, 198));
                available++;
            }
            else
            {
                label.setBackground(new Color(232, 190, 190));
            }

            label.setToolTipText("Floor " + (floor + 1) + " / Room " + (room + 1)
                                 + " - " + rooms[i].getType()
                                 + " - RM" + String.format("%.2f", rooms[i].getPrice()));
        }

        int total = rooms.length;
        int booked = total - available;
        double rate = (total == 0) ? 0 : (booked * 100.0 / total);

        counterLabel.setText("Total rooms: " + total
                             + "   Booked: " + booked
                             + "   Available: " + available
                             + "   Occupancy: " + String.format("%.1f", rate) + "%");
    }
}
