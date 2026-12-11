import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;

public class DataManager
{
    public static final String BOOKING_FILE = "hotel_database.csv";
    public static final String SALES_FILE   = "sales_history.csv";
    public static final String PRICE_FILE   = "hotel_prices.csv";

    private static final String BOOKING_HEADER =
        "floor,room,No.ic,Name,Duration,total price,package,feedback validation,customer type,breakfast,check-in date";
    private static final String SALES_HEADER =
        "No.ic,Name,package,Duration,total price,payment method,customer type,sale date";
    private static final String PRICE_HEADER = "package,price";

    // Save
    public boolean save(Hotel hotel)
    {
        boolean bookings = saveBookings(hotel);
        boolean sales = saveSales(hotel);
        boolean prices = savePrices(hotel);
        return bookings && sales && prices;
    }

    // Load
    public String load(Hotel hotel)
    {
        if (hotel == null) return "No hotel to load into.";

        int prices = loadPrices(hotel);
        int bookings = loadBookings(hotel);
        int sales = loadSales(hotel);

        if (prices == 0 && bookings == 0 && sales == 0)
        {
            return "No saved data found (" + BOOKING_FILE + ", " + SALES_FILE
                 + ", " + PRICE_FILE + "). Starting with an empty hotel.";
        }
        return "Loaded " + bookings + " booking(s), " + sales + " completed sale(s), "
             + prices + " room rate(s).";
    }

    private boolean saveBookings(Hotel hotel)
    {
        ArrayList<String> rows = new ArrayList<String>();
        rows.add(BOOKING_HEADER);

        Customer[] customers = hotel.getCustomers();
        for (int i = 0; i < hotel.getCustomerCount(); i++)
        {
            Customer c = customers[i];
            Room room = c.getRoom();

            rows.add((room.getFloor() + 1) + ","
                   + (room.getRoomNo() + 1) + ","
                   + quote(c.getNoIc()) + ","
                   + quote(c.getName()) + ","
                   + c.getDayIn() + ","
                   + String.format("%.2f", c.calcTotal()) + ","
                   + quote(room.getType()) + ",,"
                   + quote(c.getCustomerType()) + ","
                   + (c.hasBreakfast() ? "yes" : "no") + ","
                   + (c.getCheckInDate().length() == 0 ? "" : c.getCheckInDate()));
        }
        return writeAtomically(BOOKING_FILE, rows.toArray(new String[rows.size()]));
    }

    private int loadBookings(Hotel hotel)
    {
        int loaded = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(BOOKING_FILE)))
        {
            String line = in.readLine();
            if (line == null) return 0;

            while ((line = in.readLine()) != null)
            {
                String[] f = splitLine(line);
                if (f.length < 7) continue;

                int floor = toInt(f[0], 0) - 1;
                int room  = toInt(f[1], 0) - 1;
                String ic = f[2].trim();
                String name = f[3].trim();
                int nights = toInt(f[4], 0);

                if (ic.length() == 0 || nights <= 0) continue;

                boolean member = f.length > 8 && f[8].trim().equals("Member");
                boolean breakfast = f.length > 9 && f[9].trim().equalsIgnoreCase("yes");
                String checkInDate = (f.length > 10) ? f[10].trim() : "";

                if (hotel.restoreBooking(ic, name, nights, floor, room, member, breakfast, checkInDate)) loaded++;
            }
        }
        catch (IOException ex)
        {
            return loaded;
        }
        return loaded;
    }

    private boolean saveSales(Hotel hotel)
    {
        ArrayList<String> rows = new ArrayList<String>();
        rows.add(SALES_HEADER);

        Sale[] sales = hotel.getSales();
        for (int i = 0; i < hotel.getSalesCount(); i++)
        {
            Sale sale = sales[i];
            rows.add(quote(sale.getNoIc()) + ","
                   + quote(sale.getName()) + ","
                   + quote(sale.getRoomType()) + ","
                   + sale.getDayIn() + ","
                   + String.format("%.2f", sale.getTotal()) + ","
                   + quote(sale.getPaymentMethod()) + ","
                   + quote(sale.getCustomerType()) + ","
                   + quote(sale.getSaleDate()));
        }
        return writeAtomically(SALES_FILE, rows.toArray(new String[rows.size()]));
    }

    private int loadSales(Hotel hotel)
    {
        int loaded = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(SALES_FILE)))
        {
            String line = in.readLine();
            if (line == null) return 0;

            while ((line = in.readLine()) != null)
            {
                String[] f = splitLine(line);
                if (f.length < 6) continue;

                String ic = f[0].trim();
                if (ic.length() == 0) continue;

                String customerType = (f.length > 6) ? f[6].trim() : "Non-member";
                if (customerType.length() == 0) customerType = "Non-member";

                String saleDate = (f.length > 7) ? f[7].trim() : "";

                hotel.restoreSale(ic, f[1].trim(), f[2].trim(),
                    toInt(f[3], 0), toDouble(f[4]), f[5].trim(), customerType, saleDate);
                loaded++;
            }
        }
        catch (IOException ex)
        {
            return loaded;
        }
        return loaded;
    }

    private boolean savePrices(Hotel hotel)
    {
        ArrayList<String> rows = new ArrayList<String>();
        rows.add(PRICE_HEADER);

        String[] types = hotel.getRoomTypes();
        for (int i = 0; i < types.length; i++)
        {
            rows.add(quote(types[i]) + "," + String.format("%.2f", hotel.priceOf(types[i])));
        }
        return writeAtomically(PRICE_FILE, rows.toArray(new String[rows.size()]));
    }

    private int loadPrices(Hotel hotel)
    {
        int loaded = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(PRICE_FILE)))
        {
            String line = in.readLine();
            if (line == null) return 0;

            while ((line = in.readLine()) != null)
            {
                String[] f = splitLine(line);
                if (f.length < 2) continue;

                double price = toDouble(f[1]);
                if (price <= 0) continue;

                if (hotel.updatePrice(f[0].trim(), price) > 0) loaded++;
            }
        }
        catch (IOException ex)
        {
            return loaded;
        }
        return loaded;
    }

    static boolean writeAtomically(String fileName, String[] lines)
    {
        Path target = Paths.get(fileName);
        Path temp = Paths.get(fileName + ".tmp");

        try (FileOutputStream file = new FileOutputStream(temp.toFile());
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(file)))
        {
            for (int i = 0; i < lines.length; i++)
            {
                out.write(lines[i]);
                out.newLine();
            }
            out.flush();
            file.getChannel().force(true);
        }
        catch (IOException ex)
        {
            return false;
        }

        try
        {
            try
            {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException ex)
            {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        }
        catch (IOException ex)
        {
            return false;
        }
    }

    static String quote(String value)
    {
        if (value == null) return "";

        if (value.indexOf(',') < 0 && value.indexOf('"') < 0)
        {
            return value;
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    static String[] splitLine(String line)
    {
        ArrayList<String> parts = new ArrayList<String>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;

        for (int i = 0; i < line.length(); i++)
        {
            char c = line.charAt(i);

            if (quoted)
            {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"')
                {
                    field.append('"');
                    i++;
                }
                else if (c == '"')
                {
                    quoted = false;
                }
                else
                {
                    field.append(c);
                }
            }
            else if (c == '"')
            {
                quoted = true;
            }
            else if (c == ',')
            {
                parts.add(field.toString());
                field.setLength(0);
            }
            else
            {
                field.append(c);
            }
        }
        parts.add(field.toString());

        return parts.toArray(new String[parts.size()]);
    }

    private int toInt(String text, int fallback)
    {
        try
        {
            return Integer.parseInt(text.trim());
        }
        catch (NumberFormatException ex)
        {
            return fallback;
        }
    }

    private double toDouble(String text)
    {
        try
        {
            return Double.parseDouble(text.trim());
        }
        catch (NumberFormatException ex)
        {
            return 0.0;
        }
    }
}
