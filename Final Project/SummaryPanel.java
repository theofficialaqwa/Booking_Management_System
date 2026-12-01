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

        // Live bookings and completed sales are counted separately, then
        // combined: a guest who checks out must not erase their own sale
        // from the report. getAllSales() gives one list of both.
        int live = hotel.getCustomerCount();
        int completed = hotel.getSalesCount();
        double liveTotal = hotel.totalRevenue();
        double collected = hotel.salesTotal();

        text = text + String.format("%-22s %d\n", "Customers checked in", live);
        text = text + String.format("%-22s RM%.2f\n", "Current bookings", liveTotal);
        text = text + String.format("%-22s %d\n", "Completed bookings", completed);
        text = text + String.format("%-22s RM%.2f\n", "Collected", collected);
        text = text + String.format("%-22s RM%.2f\n", "Total sales", liveTotal + collected);

        Sale[] allSales = hotel.getAllSales();
        Sale highest = null;
        Sale lowest = null;
        double grandTotal = 0;

        for (int i = 0; i < allSales.length; i++)
        {
            grandTotal = grandTotal + allSales[i].getTotal();

            if (highest == null || allSales[i].getTotal() > highest.getTotal())
            {
                highest = allSales[i];
            }
            if (lowest == null || allSales[i].getTotal() < lowest.getTotal())
            {
                lowest = allSales[i];
            }
        }

        if (allSales.length > 0)
        {
            text = text + String.format("%-22s %s (RM%.2f)\n", "Highest spender", highest.getName(), highest.getTotal());
            text = text + String.format("%-22s %s (RM%.2f)\n", "Lowest spender", lowest.getName(), lowest.getTotal());
            text = text + String.format("%-22s RM%.2f\n", "Average per sale", grandTotal / allSales.length);
        }
        else
        {
            text = text + "\nNo customer has checked in yet. No sales to report.\n";
        }

        text = text + "\n--------------- COMPLETED SALES ---------------\n";

        if (completed == 0)
        {
            text = text + "No guest has checked out yet.\n";
        }
        else
        {
            Sale[] sales = hotel.getSales();
            // newest first, last 10 only - a long list would scroll away
            int first = completed > 10 ? completed - 10 : 0;
            for (int i = completed - 1; i >= first; i--)
            {
                text = text + sales[i] + "\n";
            }
        }

        reportArea.setText(text);
        reportArea.setCaretPosition(0);
    }
}
