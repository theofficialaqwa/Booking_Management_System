import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

/**
 * Module 5 - Summary (Admin).
 * Occupancy per room type plus the sales report: total revenue and the
 * highest / lowest spending customer. Port of the old Sales_Report().
 *
 * @author Group CSC435
 * @version 1.0
 */
public class SummaryPanel extends JPanel
{
    private Hotel hotel;
    private JTextArea reportArea;

    public SummaryPanel(Hotel hotel)
    {
        this.hotel = hotel;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton refreshButton = new JButton("Refresh report");
        refreshButton.addActionListener(e -> refresh());
        bottom.add(refreshButton);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setBorder(BorderFactory.createTitledBorder("Hotel summary report"));
        holder.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        add(holder, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh()
    {
        String[] types = hotel.getRoomTypes();
        String line = "--------------------------------------------------------------\n";

        String text = "============== ROOM OCCUPANCY ==============\n";
        text = text + String.format("%-18s %6s %7s %6s %10s\n", "ROOM TYPE", "ROOMS", "BOOKED", "FREE", "RATE");

        int totalRooms = 0;
        int totalBooked = 0;

        for (int i = 0; i < types.length; i++)
        {
            int free = hotel.countAvailable(types[i]);
            int booked = hotel.countBooked(types[i]);
            totalRooms = totalRooms + free + booked;
            totalBooked = totalBooked + booked;

            text = text + String.format("%-18s %6s %7s %6s %10s\n",
                types[i],
                "" + (free + booked),
                "" + booked,
                "" + free,
                "RM" + String.format("%.2f", hotel.priceOf(types[i])));
        }

        text = text + line;
        text = text + String.format("%-18s %6s %7s %6s\n", "TOTAL", "" + totalRooms, "" + totalBooked, "" + (totalRooms - totalBooked));
        text = text + "Occupancy rate: "
            + String.format("%.1f", totalRooms == 0 ? 0.0 : totalBooked * 100.0 / totalRooms) + "%\n";

        text = text + "\n=============== SALES SUMMARY ===============\n";

        Customer[] customers = hotel.getCustomers();
        int count = hotel.getCustomerCount();
        Customer highest = null;
        Customer lowest = null;

        for (int i = 0; i < count; i++)
        {
            if (highest == null || customers[i].calcTotal() > highest.calcTotal())
            {
                highest = customers[i];
            }
            if (lowest == null || customers[i].calcTotal() < lowest.calcTotal())
            {
                lowest = customers[i];
            }
        }

        text = text + "Customers checked in : " + count + "\n";
        text = text + "Total revenue        : RM" + String.format("%.2f", hotel.totalRevenue()) + "\n";

        if (highest != null)
        {
            text = text + "Highest spender      : " + highest.getName()
                + " (RM" + String.format("%.2f", highest.calcTotal()) + ")\n";
            text = text + "Lowest spender       : " + lowest.getName()
                + " (RM" + String.format("%.2f", lowest.calcTotal()) + ")\n";
            text = text + "Average per customer : RM" + String.format("%.2f", hotel.totalRevenue() / count) + "\n";
        }
        else
        {
            text = text + "\nNo customer has checked in yet. No sales to report.\n";
        }

        reportArea.setText(text);
        reportArea.setCaretPosition(0);
    }
}
