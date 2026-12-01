/**
 * Builds the four reports the summary screen offers.
 *
 * Lifted out of the old SummaryPanel so the report maths lives in one place:
 * every figure here is read from Hotel, nothing is recomputed twice. Live
 * bookings and completed sales stay separate and are then added together, so a
 * guest who checks out does not erase their own sale from the report.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class ReportBuilder
{
    public static final String OCCUPANCY = "Occupancy by room type";
    public static final String IN_HOUSE = "Guests in house";
    public static final String REVENUE = "Revenue and spenders";
    public static final String SALES = "Completed sales";

    /** The order the report choice list shows them in. */
    public static final String[] CHOICES = { OCCUPANCY, IN_HOUSE, REVENUE, SALES };

    private static final String RULE =
        "--------------------------------------------------------------\n";

    private ReportBuilder() { }

    /** The text for one report choice. */
    public static String build(Hotel hotel, String choice)
    {
        if (OCCUPANCY.equals(choice)) return occupancy(hotel);
        if (IN_HOUSE.equals(choice)) return inHouse(hotel);
        if (REVENUE.equals(choice)) return revenue(hotel);
        if (SALES.equals(choice)) return sales(hotel);

        return heading("SUMMARY REPORT") + "\nChoose a report on the left.\n";
    }

    private static String heading(String text)
    {
        return "============== " + text + " ==============\n";
    }

    /** Rooms, booked, free and occupancy rate per room type. */
    private static String occupancy(Hotel hotel)
    {
        String[] types = hotel.getRoomTypes();

        String text = heading("ROOM OCCUPANCY")
            + String.format("%-18s %6s %7s %6s %10s\n",
                "ROOM TYPE", "ROOMS", "BOOKED", "FREE", "RATE");

        int totalRooms = 0;
        int totalBooked = 0;

        for (int i = 0; i < types.length; i++)
        {
            int free = hotel.countAvailable(types[i]);
            int booked = hotel.countBooked(types[i]);

            totalRooms = totalRooms + free + booked;
            totalBooked = totalBooked + booked;

            text = text + String.format("%-18s %6d %7d %6d %10s\n",
                types[i], free + booked, booked, free,
                "RM" + String.format("%.2f", hotel.priceOf(types[i])));
        }

        text = text + RULE
            + String.format("%-18s %6d %7d %6d\n", "TOTAL", totalRooms, totalBooked,
                totalRooms - totalBooked)
            + "Occupancy rate: "
            + String.format("%.1f", totalRooms == 0 ? 0.0 : totalBooked * 100.0 / totalRooms)
            + "%\n";

        return text;
    }

    /** Everyone still in the hotel, room by room. */
    private static String inHouse(Hotel hotel)
    {
        Customer[] customers = hotel.getCustomers();
        int count = hotel.getCustomerCount();

        String text = heading("GUESTS IN HOUSE")
            + String.format("%-16s %-14s %-14s %5s %10s\n",
                "NAME", "IDENTITY CARD", "ROOM", "DAYS", "TOTAL");

        double total = 0;

        for (int i = 0; i < count; i++)
        {
            Customer c = customers[i];
            Room room = c.getRoom();

            text = text + String.format("%-16s %-14s %-14s %5d %10s\n",
                cut(c.getName(), 15),
                c.getNoIc(),
                "F" + (room.getFloor() + 1) + " / " + (room.getRoomNo() + 1) + " " + room.getType(),
                c.getDayIn(),
                "RM" + String.format("%.2f", c.calcTotal()));
        }

        if (count == 0)
        {
            text = text + "\nNobody is checked in at the moment.\n";
            return text;
        }

        for (int i = 0; i < count; i++)
        {
            total = total + customers[i].calcTotal();
        }

        return text + RULE
            + String.format("%-16s %d guest(s)   %s\n", "TOTAL", count,
                "RM" + String.format("%.2f", total));
    }

    /** Money: collected, still in house, and who spent the most. */
    private static String revenue(Hotel hotel)
    {
        int live = hotel.getCustomerCount();
        double liveTotal = 0;

        for (int i = 0; i < live; i++)
        {
            liveTotal = liveTotal + hotel.getCustomers()[i].calcTotal();
        }

        int completed = hotel.getSalesCount();
        double collected = hotel.salesTotal();

        Sale[] allSales = hotel.getAllSales();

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

        String text = heading("SALES SUMMARY")
            + String.format("%-22s %d\n", "Customers checked in", live)
            + String.format("%-22s RM%.2f\n", "Current bookings", liveTotal)
            + String.format("%-22s %d\n", "Completed bookings", completed)
            + String.format("%-22s RM%.2f\n", "Collected", collected)
            + String.format("%-22s RM%.2f\n", "Total sales", liveTotal + collected)
            + RULE
            + String.format("%-22s %d sale(s)   RM%.2f\n", "Members (10% off)",
                memberSales, memberTotal)
            + String.format("%-22s %d sale(s)   RM%.2f\n", "Non-members",
                nonMemberSales, nonMemberTotal);

        if (allSales.length == 0)
        {
            return text + "\nNo sales yet.\n";
        }

        Sale highest = allSales[0];
        Sale lowest = allSales[0];
        double grandTotal = 0;

        for (int i = 0; i < allSales.length; i++)
        {
            grandTotal = grandTotal + allSales[i].getTotal();

            if (allSales[i].getTotal() > highest.getTotal()) highest = allSales[i];
            if (allSales[i].getTotal() < lowest.getTotal()) lowest = allSales[i];
        }

        return text
            + String.format("%-22s %s (%s)\n", "Highest spender", highest.getName(),
                "RM" + String.format("%.2f", highest.getTotal()))
            + String.format("%-22s %s (%s)\n", "Lowest spender", lowest.getName(),
                "RM" + String.format("%.2f", lowest.getTotal()))
            + String.format("%-22s RM%.2f\n", "Average per sale",
                grandTotal / allSales.length);
    }

    /** Completed sales only, newest first. */
    private static String sales(Hotel hotel)
    {
        Sale[] sales = hotel.getSales();
        int count = hotel.getSalesCount();

        String text = heading("COMPLETED SALES");

        if (count == 0)
        {
            return text + "\nNo completed sale yet.\n";
        }

        for (int i = count - 1; i >= 0; i--)
        {
            text = text + sales[i] + "\n";
        }

        return text + RULE
            + String.format("%-16s %d sale(s)   %s\n", "TOTAL", count,
                "RM" + String.format("%.2f", hotel.salesTotal()));
    }

    /** Keeps a wide name from pushing the columns out of line. */
    private static String cut(String text, int length)
    {
        if (text == null) return "";
        if (text.length() <= length) return text;
        return text.substring(0, length);
    }
}
