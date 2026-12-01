import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

/**
 * Module 5 - Summary (Admin).
 * Occupancy per room type plus the sales report: money collected, total sales
 * and the highest / lowest spending customer. Port of the old Sales_Report().
 *
 * A JComboBox filters the whole report down to one room type: the occupancy
 * table, the money totals and the completed-sales list all follow it.
 *
 * @author Group CSC435
 * @version 1.1
 */
public class SummaryPanel extends JPanel
{
    /** First choice in the filter: no filtering at all. */
    public static final String ALL_TYPES = "All room types";

    private Hotel hotel;
    private JTextArea reportArea;
    private JComboBox<String> typeFilter;

    public SummaryPanel(Hotel hotel)
    {
        this.hotel = hotel;

        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.add(new JLabel("Room type:"));

        typeFilter = new JComboBox<String>(filterChoices());
        typeFilter.addActionListener(e -> refresh());
        bottom.add(typeFilter);

        JButton refreshButton = new JButton("Refresh report");
        refreshButton.addActionListener(e -> refresh());
        bottom.add(refreshButton);

        JButton pdfButton = new JButton("Save report as PDF");
        pdfButton.addActionListener(e -> saveReportPdf());
        bottom.add(pdfButton);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setBorder(BorderFactory.createTitledBorder("Hotel summary report"));
        holder.add(new JScrollPane(reportArea), BorderLayout.CENTER);

        add(holder, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    /** "All room types" followed by every type the hotel actually has. */
    private String[] filterChoices()
    {
        String[] types = hotel.getRoomTypes();
        String[] choices = new String[types.length + 1];

        choices[0] = ALL_TYPES;
        for (int i = 0; i < types.length; i++)
        {
            choices[i + 1] = types[i];
        }
        return choices;
    }

    /** The selected type, or null when the filter is set to "All room types". */
    private String selectedType()
    {
        Object chosen = typeFilter.getSelectedItem();

        if (chosen == null || chosen.equals(ALL_TYPES)) return null;
        return chosen.toString();
    }

    /** True when a room type is selected - used for the report headings. */
    private boolean isFiltered()
    {
        return selectedType() != null;
    }

    private String title(String text)
    {
        String heading = "============== " + text + " ==============";

        if (isFiltered()) heading = "============== " + text + " - " + selectedType() + " ==============";
        return heading + "\n";
    }

    public void refresh()
    {
        String type = selectedType();               // null = every room type
        String line = "--------------------------------------------------------------\n";

        String[] types = (type == null) ? hotel.getRoomTypes() : new String[] { type };

        String text = title("ROOM OCCUPANCY");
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

        text = text + "\n" + title("SALES SUMMARY");

        // Live bookings and completed sales are counted separately, then
        // combined: a guest who checks out must not erase their own sale
        // from the report. Both sides obey the room-type filter.
        int live = countLive(type);
        int completed = countCompleted(type);
        double liveTotal = liveTotal(type);
        double collected = completedTotal(type);

        Sale[] allSales = combinedSales(type);
        int memberSales = 0;
        int nonMemberSales = 0;
        double memberTotal = 0;
        double nonMemberTotal = 0;

        for (int i = 0; i < allSales.length; i++)
        {
            if (allSales[i].getCustomerType().equals("Member"))
            {
                memberSales++;
                memberTotal = memberTotal + allSales[i].getTotal();
            }
            else
            {
                nonMemberSales++;
                nonMemberTotal = nonMemberTotal + allSales[i].getTotal();
            }
        }

        text = text + String.format("%-22s %d\n", "Customers checked in", live);
        text = text + String.format("%-22s RM%.2f\n", "Current bookings", liveTotal);
        text = text + String.format("%-22s %d\n", "Completed bookings", completed);
        text = text + String.format("%-22s RM%.2f\n", "Collected", collected);
        text = text + String.format("%-22s RM%.2f\n", "Total sales", liveTotal + collected);
        text = text + String.format("%-22s %d sale(s)  RM%.2f\n", "Members (10% off)", memberSales, memberTotal);
        text = text + String.format("%-22s %d sale(s)  RM%.2f\n", "Non-members", nonMemberSales, nonMemberTotal);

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
            text = text + "\nNo sales for this choice yet.\n";
        }

        text = text + "\n" + title("COMPLETED SALES");

        if (completed == 0)
        {
            text = text + "No completed sale for this choice yet.\n";
        }
        else
        {
            // newest first, last 10 only - a long list would scroll away
            int shown = 0;
            for (int i = hotel.getSalesCount() - 1; i >= 0 && shown < 10; i--)
            {
                Sale sale = hotel.getSales()[i];
                if (type != null && !sale.getRoomType().equals(type)) continue;

                text = text + sale + "\n";
                shown++;
            }
        }

        reportArea.setText(text);
        reportArea.setCaretPosition(0);
    }

    /**
     * Saves the report exactly as it is on screen - including the room-type
     * filter - as a PDF file.
     */
    private void saveReportPdf()
    {
        String type = selectedType();
        String suffix = (type == null)
            ? "all_room_types"
            : PdfWriter.safeFileName(type, "room_type");

        File target = PdfWriter.askTarget(this, "Save summary report as PDF",
            "hotel_summary_" + suffix + ".pdf");

        if (target == null) return;

        if (writeReportPdf(target))
        {
            JOptionPane.showMessageDialog(this,
                "Report saved to:\n" + target.getAbsolutePath(),
                "Report saved", JOptionPane.INFORMATION_MESSAGE);
        }
        else
        {
            JOptionPane.showMessageDialog(this,
                "Could not save " + target.getAbsolutePath(),
                "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Writes the report currently on screen to target, filter and all.
     * Not private, so the test harness can check the file without a dialog.
     */
    public boolean writeReportPdf(File target)
    {
        if (target == null) return false;

        String text = reportArea.getText();
        if (text.trim().length() == 0) return false;

        String type = selectedType();
        PdfWriter pdf = new PdfWriter("Hotel summary report"
            + (type == null ? "" : " - " + type));
        pdf.addText(text);

        return pdf.save(target.getAbsolutePath());
    }

    // ---------- filters: one place that decides what a type means ----------

    /** type == null means "every room type". */
    private boolean matches(Sale sale, String type)
    {
        return type == null || sale.getRoomType().equals(type);
    }

    /** Guests still in the hotel, optionally only of one room type. */
    private int countLive(String type)
    {
        Customer[] customers = hotel.getCustomers();
        int count = 0;

        for (int i = 0; i < hotel.getCustomerCount(); i++)
        {
            if (type == null || customers[i].getRoom().getType().equals(type)) count++;
        }
        return count;
    }

    private double liveTotal(String type)
    {
        Customer[] customers = hotel.getCustomers();
        double total = 0;

        for (int i = 0; i < hotel.getCustomerCount(); i++)
        {
            if (type == null || customers[i].getRoom().getType().equals(type))
            {
                total = total + customers[i].calcTotal();
            }
        }
        return total;
    }

    private int countCompleted(String type)
    {
        int count = 0;

        for (int i = 0; i < hotel.getSalesCount(); i++)
        {
            if (matches(hotel.getSales()[i], type)) count++;
        }
        return count;
    }

    private double completedTotal(String type)
    {
        double total = 0;

        for (int i = 0; i < hotel.getSalesCount(); i++)
        {
            Sale sale = hotel.getSales()[i];
            if (matches(sale, type)) total = total + sale.getTotal();
        }
        return total;
    }

    /** Completed sales plus the guests still in house, kept to one room type. */
    private Sale[] combinedSales(String type)
    {
        Sale[] everything = hotel.getAllSales();
        int count = 0;

        for (int i = 0; i < everything.length; i++)
        {
            if (matches(everything[i], type)) count++;
        }

        Sale[] kept = new Sale[count];
        int next = 0;

        for (int i = 0; i < everything.length; i++)
        {
            if (matches(everything[i], type))
            {
                kept[next] = everything[i];
                next++;
            }
        }
        return kept;
    }
}
