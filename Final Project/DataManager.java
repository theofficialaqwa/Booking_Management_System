import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Reads and writes the hotel data as plain text files (port of the old
 * console SaveData() / LoadData()).
 *
 * Three files, because three different things have to survive a restart:
 *   hotel_database.csv - guests who are staying now
 *   sales_history.csv  - guests who have already checked out (Sale records)
 *   hotel_prices.csv   - the room rates the Admin tab may have changed
 *
 * The booking file keeps the EXACT header and column order of the C++
 * version, so an old hotel_database.csv still loads.
 *
 * Load order matters: prices, then bookings, then sales. Customer.calcTotal()
 * is price * nights, so the rate has to be back before the booking is.
 *
 * @author Group CSC435
 * @version 1.0
 */
public class DataManager
{
    public static final String BOOKING_FILE = "hotel_database.csv";
    public static final String SALES_FILE   = "sales_history.csv";
    public static final String PRICE_FILE   = "hotel_prices.csv";

    // the customer-type column is APPENDED, so the old C++ file still loads:
    // a row with no ninth column is read as a Non-member
    private static final String BOOKING_HEADER =
        "floor,room,No.ic,Name,Duration,total price,package,feedback validation,customer type";
    private static final String SALES_HEADER =
        "No.ic,Name,package,Duration,total price,payment method,customer type";
    private static final String PRICE_HEADER = "package,price";

    // ---------- whole-hotel save / load ----------

    /** Writes all three files. Returns false if any of them could not be written. */
    public boolean save(Hotel hotel)
    {
        boolean bookings = saveBookings(hotel);
        boolean sales = saveSales(hotel);
        boolean prices = savePrices(hotel);
        return bookings && sales && prices;
    }

    /**
     * Reads whatever files are present and returns a one-line summary for the
     * user. A missing file is not an error - it just means "nothing saved yet",
     * which is exactly what the C++ LoadData() did.
     */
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

    // ---------- bookings: guests who are still in house ----------

    private boolean saveBookings(Hotel hotel)
    {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(BOOKING_FILE)))
        {
            out.write(BOOKING_HEADER);
            out.newLine();

            Customer[] customers = hotel.getCustomers();
            for (int i = 0; i < hotel.getCustomerCount(); i++)
            {
                Customer c = customers[i];
                Room room = c.getRoom();

                // floor and room are written 1-based, like the C++ version
                out.write((room.getFloor() + 1) + ","
                        + (room.getRoomNo() + 1) + ","
                        + c.getNoIc() + ","
                        + c.getName() + ","
                        + c.getDayIn() + ","
                        + String.format("%.2f", c.calcTotal()) + ","
                        + room.getType() + ",,"
                        + c.getCustomerType());
                out.newLine();
            }
            return true;
        }
        catch (IOException ex)
        {
            return false;
        }
    }

    /** Returns how many bookings were restored (rows that failed are skipped). */
    private int loadBookings(Hotel hotel)
    {
        int loaded = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(BOOKING_FILE)))
        {
            String line = in.readLine();          // header
            if (line == null) return 0;

            while ((line = in.readLine()) != null)
            {
                String[] f = line.split(",", -1);
                if (f.length < 7) continue;       // blank or broken row

                int floor = toInt(f[0], 0) - 1;
                int room  = toInt(f[1], 0) - 1;
                String ic = f[2].trim();
                String name = f[3].trim();
                int nights = toInt(f[4], 0);

                if (ic.length() == 0 || nights <= 0) continue;

                boolean member = f.length > 8 && f[8].trim().equals("Member");

                if (hotel.restoreBooking(ic, name, nights, floor, room, member)) loaded++;
            }
        }
        catch (IOException ex)
        {
            return loaded;                        // no file yet: nothing to load
        }
        return loaded;
    }

    // ---------- sales: guests who already checked out ----------

    private boolean saveSales(Hotel hotel)
    {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(SALES_FILE)))
        {
            out.write(SALES_HEADER);
            out.newLine();

            Sale[] sales = hotel.getSales();
            for (int i = 0; i < hotel.getSalesCount(); i++)
            {
                Sale s = sales[i];
                out.write(s.getNoIc() + ","
                        + s.getName() + ","
                        + s.getRoomType() + ","
                        + s.getDayIn() + ","
                        + String.format("%.2f", s.getTotal()) + ","
                        + s.getPaymentMethod() + ","
                        + s.getCustomerType());
                out.newLine();
            }
            return true;
        }
        catch (IOException ex)
        {
            return false;
        }
    }

    private int loadSales(Hotel hotel)
    {
        int loaded = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(SALES_FILE)))
        {
            String line = in.readLine();          // header
            if (line == null) return 0;

            while ((line = in.readLine()) != null)
            {
                String[] f = line.split(",", -1);
                if (f.length < 6) continue;

                String ic = f[0].trim();
                if (ic.length() == 0) continue;

                String customerType = (f.length > 6) ? f[6].trim() : "Non-member";
                if (customerType.length() == 0) customerType = "Non-member";

                hotel.restoreSale(ic, f[1].trim(), f[2].trim(),
                    toInt(f[3], 0), toDouble(f[4]), f[5].trim(), customerType);
                loaded++;
            }
        }
        catch (IOException ex)
        {
            return loaded;
        }
        return loaded;
    }

    // ---------- prices: whatever the Admin tab last set ----------

    private boolean savePrices(Hotel hotel)
    {
        try (BufferedWriter out = new BufferedWriter(new FileWriter(PRICE_FILE)))
        {
            out.write(PRICE_HEADER);
            out.newLine();

            String[] types = hotel.getRoomTypes();
            for (int i = 0; i < types.length; i++)
            {
                out.write(types[i] + "," + String.format("%.2f", hotel.priceOf(types[i])));
                out.newLine();
            }
            return true;
        }
        catch (IOException ex)
        {
            return false;
        }
    }

    private int loadPrices(Hotel hotel)
    {
        int loaded = 0;

        try (BufferedReader in = new BufferedReader(new FileReader(PRICE_FILE)))
        {
            String line = in.readLine();          // header
            if (line == null) return 0;

            while ((line = in.readLine()) != null)
            {
                String[] f = line.split(",", -1);
                if (f.length < 2) continue;

                double price = toDouble(f[1]);
                if (price <= 0) continue;

                // updatePrice returns how many rooms of that type it changed,
                // so an unknown type changes nothing and is simply ignored
                if (hotel.updatePrice(f[0].trim(), price) > 0) loaded++;
            }
        }
        catch (IOException ex)
        {
            return loaded;
        }
        return loaded;
    }

    // ---------- small helpers ----------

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
