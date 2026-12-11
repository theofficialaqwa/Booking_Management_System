public class ReportBuilder
{
    public static final String OCCUPANCY = "Occupancy by room type";
    public static final String IN_HOUSE = "Guests in house";
    public static final String REVENUE = "Revenue and spenders";
    public static final String SALES = "Completed sales";
    public static final String BEST = "Best seller and monthly sales";

    public static final String[] CHOICES = { OCCUPANCY, IN_HOUSE, REVENUE, SALES, BEST };

    private static final String RULE =
        "--------------------------------------------------------------\n";

    private ReportBuilder() { }

    // Reports
    public static String build(Hotel hotel, String choice)
    {
        return build(hotel, choice, null);
    }

    // roomType null or empty means every room type
    public static String build(Hotel hotel, String choice, String roomType)
    {
        String filter = normalise(hotel, roomType);

        if (OCCUPANCY.equals(choice)) return occupancy(hotel, filter);
        if (IN_HOUSE.equals(choice)) return inHouse(hotel, filter);
        if (REVENUE.equals(choice)) return revenue(hotel, filter);
        if (SALES.equals(choice)) return sales(hotel, filter);
        if (BEST.equals(choice)) return best(hotel, filter);

        return heading("SUMMARY REPORT") + "\nChoose a report on the left.\n";
    }

    private static boolean matches(String rowType, String filter)
    {
        return filter.length() == 0 || filter.equalsIgnoreCase(rowType);
    }

    // Resolves what the user typed to the hotel's own spelling of the type,
    // so "big room" becomes "Big Room". Unknown text is kept as typed, so the
    // report still shows what was searched for.
    private static String normalise(Hotel hotel, String roomType)
    {
        if (roomType == null) return "";

        String typed = roomType.trim();
        if (typed.length() == 0) return "";

        for (String type : hotel.getRoomTypes())
        {
            if (type.equalsIgnoreCase(typed)) return type;
        }
        return typed;
    }

    // "Room type: X" line under the heading, or "all" when no filter is set
    private static String scopeLine(String filter)
    {
        return "Room type: " + (filter.length() == 0 ? "all" : filter) + "\n";
    }

    private static String heading(String text)
    {
        return "============== " + text + " ==============\n";
    }

    private static String occupancy(Hotel hotel, String filter)
    {
        String[] types = hotel.getRoomTypes();

        StringBuilder text = new StringBuilder();
        text.append(heading("ROOM OCCUPANCY"))
            .append(scopeLine(filter))
            .append(String.format("%-18s %6s %7s %6s %10s\n",
                "ROOM TYPE", "ROOMS", "BOOKED", "FREE", "RATE"));

        int totalRooms = 0;
        int totalBooked = 0;

        for (int i = 0; i < types.length; i++)
        {
            if (!matches(types[i], filter)) continue;

            int free = hotel.countAvailable(types[i]);
            int booked = hotel.countBooked(types[i]);

            totalRooms = totalRooms + free + booked;
            totalBooked = totalBooked + booked;

            text.append(String.format("%-18s %6d %7d %6d %10s\n",
                types[i], free + booked, booked, free,
                "RM" + String.format("%.2f", hotel.priceOf(types[i]))));
        }

        text.append(RULE)
            .append(String.format("%-18s %6d %7d %6d\n", "TOTAL", totalRooms, totalBooked,
                totalRooms - totalBooked))
            .append("Occupancy rate: ")
            .append(String.format("%.1f", totalRooms == 0 ? 0.0 : totalBooked * 100.0 / totalRooms))
            .append("%\n");

        return text.toString();
    }

    private static String inHouse(Hotel hotel, String filter)
    {
        Customer[] customers = hotel.getCustomers();
        int count = hotel.getCustomerCount();

        StringBuilder text = new StringBuilder();
        text.append(heading("GUESTS IN HOUSE"))
            .append(scopeLine(filter))
            .append(String.format("%-16s %-14s %-6s %-16s %5s %10s\n",
                "NAME", "IDENTITY CARD", "ROOM", "TYPE", "DAYS", "TOTAL"));

        if (count == 0)
        {
            text.append("\nNobody is checked in at the moment.\n");
            return text.toString();
        }

        double total = 0;
        int shown = 0;

        for (int i = 0; i < count; i++)
        {
            Customer c = customers[i];
            Room room = c.getRoom();

            if (!matches(room.getType(), filter)) continue;

            double guestTotal = c.calcTotal();
            total += guestTotal;
            shown++;

            text.append(String.format("%-16s %-14s %-6s %-16s %5d %10s\n",
                cut(c.getName(), 15),
                c.getNoIc(),
                "F" + (room.getFloor() + 1) + "/" + (room.getRoomNo() + 1),
                cut(room.getType(), 15),
                c.getDayIn(),
                "RM" + String.format("%.2f", guestTotal)));
        }

        if (shown == 0)
        {
            return text.toString() + "\nNo guest in a " + filter + " room is checked in.\n";
        }

        text.append(RULE)
            .append(String.format("%-16s %d guest(s)   %s\n", "TOTAL", shown,
                "RM" + String.format("%.2f", total)));

        return text.toString();
    }

    private static String revenue(Hotel hotel, String filter)
    {
        int live = 0;
        double liveTotal = 0;

        for (int i = 0; i < hotel.getCustomerCount(); i++)
        {
            Customer c = hotel.getCustomers()[i];

            if (!matches(c.getRoom().getType(), filter)) continue;

            live++;
            liveTotal = liveTotal + c.calcTotal();
        }

        int completed = 0;
        double collected = 0;
        Sale[] allSales = hotel.getAllSales();

        int memberSales = 0;
        int nonMemberSales = 0;
        double memberTotal = 0;
        double nonMemberTotal = 0;

        for (int i = 0; i < allSales.length; i++)
        {
            if (!matches(allSales[i].getRoomType(), filter)) continue;

            if ("in house".equals(allSales[i].getPaymentMethod()))
            {
                // already counted under "customers checked in" above
            }
            else
            {
                completed++;
                collected = collected + allSales[i].getTotal();
            }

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
            + scopeLine(filter)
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

        if (allSales.length == 0 || (live == 0 && completed == 0))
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

    private static String sales(Hotel hotel, String filter)
    {
        Sale[] sales = hotel.getSales();
        int count = hotel.getSalesCount();

        StringBuilder text = new StringBuilder();
        text.append(heading("COMPLETED SALES"))
            .append(scopeLine(filter));

        int shown = 0;
        double total = 0;

        for (int i = count - 1; i >= 0; i--)
        {
            if (!matches(sales[i].getRoomType(), filter)) continue;

            shown++;
            total = total + sales[i].getTotal();
            text.append(sales[i]).append('\n');
        }

        if (shown == 0)
        {
            return text.toString() + "\nNo completed sale yet.\n";
        }

        text.append(RULE)
            .append(String.format("%-16s %d sale(s)   %s\n", "TOTAL", shown,
                "RM" + String.format("%.2f", total)));

        return text.toString();
    }

    private static String best(Hotel hotel, String filter)
    {
        Sale[] all = hotel.getSales();
        int count = hotel.getSalesCount();

        StringBuilder text = new StringBuilder();
        text.append(heading("BEST SELLER AND MONTHLY SALES"))
            .append(scopeLine(filter));

        // Keep only the sales that pass the room-type filter
        int kept = 0;
        for (int i = 0; i < count; i++)
        {
            if (matches(all[i].getRoomType(), filter)) kept++;
        }

        Sale[] rows = new Sale[kept];
        int n = 0;
        for (int i = 0; i < count; i++)
        {
            if (matches(all[i].getRoomType(), filter)) rows[n++] = all[i];
        }

        all = rows;
        count = kept;

        if (count == 0)
        {
            return text.append("\nNo completed sale yet.\n").toString();
        }

        String[] types = hotel.getRoomTypes();
        int[] sold = new int[types.length];
        double[] earned = new double[types.length];

        for (int i = 0; i < count; i++)
        {
            for (int j = 0; j < types.length; j++)
            {
                if (types[j].equals(all[i].getRoomType()))
                {
                    sold[j]++;
                    earned[j] = earned[j] + all[i].getTotal();
                    break;
                }
            }
        }

        text.append("BEST SELLING ROOM TYPE\n");

        int bestType = -1;
        for (int i = 0; i < types.length; i++)
        {
            if (sold[i] > 0 && (bestType < 0 || sold[i] > sold[bestType])) bestType = i;
        }

        if (bestType < 0)
        {
            text.append("  no room type has sold yet\n");
        }
        else
        {
            text.append(String.format("  %-18s %d sale(s)   RM%.2f\n",
                types[bestType], sold[bestType], earned[bestType]));
        }

        // Highest-selling month: most sales, ties broken by revenue
        String bestMonth = "";
        int bestMonthSales = 0;
        double bestMonthTotal = 0;

        for (int i = 0; i < count; i++)
        {
            String month = all[i].getSaleMonth();
            int monthSales = 0;
            double monthTotal = 0;

            for (int j = 0; j < count; j++)
            {
                if (all[j].getSaleMonth().equals(month))
                {
                    monthSales++;
                    monthTotal = monthTotal + all[j].getTotal();
                }
            }

            if (monthSales > bestMonthSales
                || (monthSales == bestMonthSales && monthTotal > bestMonthTotal))
            {
                bestMonth = month;
                bestMonthSales = monthSales;
                bestMonthTotal = monthTotal;
            }
        }

        text.append(RULE).append("HIGHEST SELLING MONTH\n");
        text.append(String.format("  %-10s %d sale(s)   RM%.2f\n",
            bestMonth, bestMonthSales, bestMonthTotal));

        text.append(RULE).append("SALES BY MONTH\n");

        String[] months = new String[count];
        int monthCount = 0;

        for (int i = 0; i < count; i++)
        {
            String month = all[i].getSaleMonth();
            boolean seen = false;

            for (int j = 0; j < monthCount; j++)
            {
                if (months[j].equals(month)) { seen = true; break; }
            }
            if (!seen) months[monthCount++] = month;
        }

        for (int i = 0; i < monthCount - 1; i++)
        {
            for (int j = 0; j < monthCount - 1 - i; j++)
            {
                if (months[j].compareTo(months[j + 1]) > 0)
                {
                    String swap = months[j];
                    months[j] = months[j + 1];
                    months[j + 1] = swap;
                }
            }
        }

        for (int i = 0; i < monthCount; i++)
        {
            int inMonth = 0;
            double total = 0;

            for (int j = 0; j < count; j++)
            {
                if (all[j].getSaleMonth().equals(months[i]))
                {
                    inMonth++;
                    total = total + all[j].getTotal();
                }
            }
            text.append(String.format("  %-10s %d sale(s)   RM%.2f\n", months[i], inMonth, total));
        }

        text.append(RULE).append("SALES BY YEAR\n");

        String[] years = new String[count];
        int yearCount = 0;

        for (int i = 0; i < count; i++)
        {
            String year = all[i].getSaleYear();
            boolean seen = false;

            for (int j = 0; j < yearCount; j++)
            {
                if (years[j].equals(year)) { seen = true; break; }
            }
            if (!seen) years[yearCount++] = year;
        }

        for (int i = 0; i < yearCount - 1; i++)
        {
            for (int j = 0; j < yearCount - 1 - i; j++)
            {
                if (years[j].compareTo(years[j + 1]) > 0)
                {
                    String swap = years[j];
                    years[j] = years[j + 1];
                    years[j + 1] = swap;
                }
            }
        }

        for (int i = 0; i < yearCount; i++)
        {
            int inYear = 0;
            double total = 0;

            for (int j = 0; j < count; j++)
            {
                if (all[j].getSaleYear().equals(years[i]))
                {
                    inYear++;
                    total = total + all[j].getTotal();
                }
            }
            text.append(String.format("  %-10s %d sale(s)   RM%.2f\n", years[i], inYear, total));
        }

        return text.toString();
    }

    private static String cut(String text, int length)
    {
        if (text == null) return "";
        if (text.length() <= length) return text;
        return text.substring(0, length);
    }
}
