
/**
 * Write a description of class Hotel here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Hotel
{
    private Room[] rooms = new Room[36];
    private Customer[] customers = new Customer[100];
    private int customerCount = 0;

    // Completed bookings. Checkout frees the room but must NOT lose the sale,
    // otherwise the sales report forgets every guest who has already left.
    private Sale[] sales = new Sale[200];
    private int salesCount = 0;

    public Hotel()
    {
        setupRooms();
    }

    private void setupRooms()
    {
        for(int f = 0; f < 3; f++)
        {
            for(int r=0; r<12;r++)
            {
                String type;
                double price;

                if(f == 0)
                {
                    if(isCompactSingle(r))  { type = "Compact Single"; price = 80.00;}
                    else                    { type = "Twin Room"     ; price = 120.00;}
                }
                else if(f == 1)
                {
                    type = "Big Room";
                    price = 180.00;
                }
                else
                {
                    type = familyType(r);
                    price = familyPrice(r);
                }

                rooms[f * 12 + r] = new Room(f,r,type,price);
            }
        }
    }

    private boolean isCompactSingle(int r)
    {
        return r == 1 || r == 4 || r == 7 || r == 10;
    }

    private String familyType(int r)
    {
        if (r == 2 || r == 3 || r == 8 || r == 9) return "Family Room";
        if (r == 1 || r == 4 || r == 7 || r == 10) return "Large Family";
        return "Family Suite";
    }

    private double familyPrice(int r)
    {
        if (r == 2 || r == 3 || r == 8 || r == 9) return 250.00;
        if (r == 1 || r == 4 || r == 7 || r == 10) return 280.00;
        return 320.00; 
    }

    public int countAvailable(String type)
    {
        int count = 0;
        for (int i = 0; i < rooms.length; i++)
        {
            if (rooms[i].getType().equals(type) && rooms[i].isAvailable()) count++;
        }
        return count;
    }

    public Room findAvailableRoom(String type)
    {
        for (int i = 0; i < rooms.length; i++)
        {
            if (rooms[i].getType().equals(type) && rooms[i].isAvailable()) return rooms[i];
        }
        return null;
    }
    
    public Room findRoom(int floor,int roomNo)
    {
        return rooms[floor * 12 + roomNo];
    }

    // Checkin - a walk-in, no membership discount.
    public boolean checkIn(String noIc, String name, int dayIn, String type)
    {
        return checkIn(noIc, name, dayIn, type, false);
    }

    // Checkin - member decides which Customer subclass is created.
    public boolean checkIn(String noIc, String name, int dayIn, String type, boolean member)
    {
        if (customerCount >= customers.length) return false;

        Room room = findAvailableRoom(type);
        if (room == null) return false;

        room.book();
        customers[customerCount] = createCustomer(noIc, name, room, dayIn, member);
        customerCount++;
        return true;
    }

    // THE polymorphism: one line, two possible classes. Hotel stores Customer,
    // so every later calcTotal() resolves to Member or NonMember at runtime.
    private Customer createCustomer(String noIc, String name, Room room, int dayIn, boolean member)
    {
        if (member) return new Member(noIc, name, room, dayIn);
        return new NonMember(noIc, name, room, dayIn);
    }

    // What the guest would pay - used by the check-in form's price estimate, so
    // the estimate and the real booking go through the same calcTotal().
    public double estimateTotal(String type, int dayIn, boolean member)
    {
        Room room = findAvailableRoom(type);

        if (room == null)
        {
            // no room of that type is free: use a stand-in at the same rate
            room = new Room(0, 0, type, priceOf(type));
        }
        Customer preview = createCustomer("", "", room, dayIn, member);
        return preview.calcTotal();
    }

    // Checkout
    public double checkOut(String noIc, String paymentMethod)
    {
        for (int i=0; i < customerCount; i++)
        {
            if (customers[i].getNoIc().equals(noIc))
            {
                Customer leaving = customers[i];
                double total = leaving.calcTotal();

                recordSale(leaving, total, paymentMethod);
                leaving.getRoom().free();

                for (int j = i; j < customerCount -  1; j++)
                {
                    customers[j] = customers[j + 1];
                }
                customers[customerCount - 1] = null;
                customerCount--;

                return total;
            }
        }
        return -1;
    }

    // Used by DataManager when a saved file is loaded: the room is already
    // known from the file, so we do not search for the first free one.
    public boolean restoreBooking(String noIc, String name, int dayIn, int floor, int roomNo, boolean member)
    {
        if (customerCount >= customers.length) return false;
        if (floor < 0 || floor > 2 || roomNo < 0 || roomNo > 11) return false;

        Room room = findRoom(floor, roomNo);
        if (room == null || !room.isAvailable()) return false;

        room.book();
        customers[customerCount] = createCustomer(noIc, name, room, dayIn, member);
        customerCount++;
        return true;
    }

    // Older files have no customer-type column: a guest is then a Non-member.
    public boolean restoreBooking(String noIc, String name, int dayIn, int floor, int roomNo)
    {
        return restoreBooking(noIc, name, dayIn, floor, roomNo, false);
    }

    // Used by DataManager: a completed sale read back from the file.
    public boolean restoreSale(String noIc, String name, String roomType, int dayIn,
                               double total, String paymentMethod, String customerType)
    {
        makeRoomForOneMoreSale();

        sales[salesCount] = new Sale(noIc, name, roomType, dayIn, total, paymentMethod, customerType);
        salesCount++;
        return true;
    }

    /**
     * A full array must not throw a sale away: that would lose money from the
     * report without telling anyone. Double the array instead.
     */
    private void makeRoomForOneMoreSale()
    {
        if (salesCount < sales.length) return;

        Sale[] bigger = new Sale[sales.length * 2];
        for (int i = 0; i < sales.length; i++)
        {
            bigger[i] = sales[i];
        }
        sales = bigger;
    }

    // Keep the money side of the booking before the customer object is dropped.
    private void recordSale(Customer customer, double total, String paymentMethod)
    {
        makeRoomForOneMoreSale();

        sales[salesCount] = new Sale(customer.getNoIc(), customer.getName(),
            customer.getRoom().getType(), customer.getDayIn(), total, paymentMethod,
            customer.getCustomerType());
        salesCount++;
    }

    // Completed sales only (guests who have already checked out).
    public Sale[] getSales()
    {
        return sales;
    }

    public int getSalesCount()
    {
        return salesCount;
    }

    public double salesTotal()
    {
        double total = 0;
        for (int i = 0; i < salesCount; i++)
        {
            total = total + sales[i].getTotal();
        }
        return total;
    }

    // Every sale of the day: completed ones plus the guests still in house,
    // so the report is a single list the summary can sort and average.
    public Sale[] getAllSales()
    {
        Sale[] all = new Sale[salesCount + customerCount];

        for (int i = 0; i < salesCount; i++)
        {
            all[i] = sales[i];
        }
        for (int i = 0; i < customerCount; i++)
        {
            Customer c = customers[i];
            all[salesCount + i] = new Sale(c.getNoIc(), c.getName(),
                c.getRoom().getType(), c.getDayIn(), c.calcTotal(), "in house",
                c.getCustomerType());
        }
        return all;
    }

    // Used by DataManager: start again from an empty hotel before loading a file,
    // and put the default rates back (the file may then overwrite them).
    public void reset()
    {
        customers = new Customer[100];
        customerCount = 0;
        sales = new Sale[200];
        salesCount = 0;
        setupRooms();
    }

    public Room[] getRooms()
    {
        return rooms;
    }

    public Customer[] getCustomers()
    {
        return customers;
    }

    public int getCustomerCount()
    {
        return customerCount;
    }

    // Find a checked-in customer by IC number (checkout + receipt need this).
    public Customer findCustomer(String noIc)
    {
        for (int i = 0; i < customerCount; i++)
        {
            if (customers[i].getNoIc().equals(noIc))
            {
                return customers[i];
            }
        }
        return null;
    }

    // Price of one room type (0 if the type does not exist).
    public double priceOf(String type)
    {
        for (int i = 0; i < rooms.length; i++)
        {
            if (rooms[i].getType().equals(type))
            {
                return rooms[i].getPrice();
            }
        }
        return 0.0;
    }

    // Distinct room types, cheapest first - feeds the radio buttons.
    public String[] getRoomTypes()
    {
        String[] found = new String[rooms.length];
        int count = 0;

        for (int i = 0; i < rooms.length; i++)
        {
            boolean seen = false;
            for (int j = 0; j < count; j++)
            {
                if (found[j].equals(rooms[i].getType()))
                {
                    seen = true;
                }
            }
            if (!seen)
            {
                found[count] = rooms[i].getType();
                count++;
            }
        }

        String[] types = new String[count];
        for (int i = 0; i < count; i++)
        {
            types[i] = found[i];
        }

        // bubble sort by price, cheapest first
        for (int i = 0; i < types.length - 1; i++)
        {
            for (int j = 0; j < types.length - 1 - i; j++)
            {
                if (priceOf(types[j]) > priceOf(types[j + 1]))
                {
                    String temp = types[j];
                    types[j] = types[j + 1];
                    types[j + 1] = temp;
                }
            }
        }
        return types;
    }

    // Admin: change the price of every room of one type (port of Room_Price_Edit).
    public int updatePrice(String type, double newPrice)
    {
        int changed = 0;
        for (int i = 0; i < rooms.length; i++)
        {
            if (rooms[i].getType().equals(type))
            {
                rooms[i].setPrice(newPrice);
                changed++;
            }
        }
        return changed;
    }

    // Number of rooms of one type that are already booked.
    public int countBooked(String type)
    {
        int count = 0;
        for (int i = 0; i < rooms.length; i++)
        {
            if (rooms[i].getType().equals(type) && !rooms[i].isAvailable())
            {
                count++;
            }
        }
        return count;
    }

    // Money that is currently booked in the hotel.
    public double totalRevenue()
    {
        double total = 0;
        for (int i = 0; i < customerCount; i++)
        {
            total = total + customers[i].calcTotal();
        }
        return total;
    }

    // CRUD (Admin)
    
    // Summary (Admin)
}
