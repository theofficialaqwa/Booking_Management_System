import java.text.SimpleDateFormat;
import java.util.Date;

public class Hotel
{
    private Room[] rooms = new Room[36];
    private Customer[] customers = new Customer[100];
    private int customerCount = 0;

    private Sale[] sales = new Sale[200];
    private int salesCount = 0;

    public Hotel()
    {
        setupRooms();
    }

    // Setup
    private void setupRooms()
    {
        for (int f = 0; f < 3; f++)
        {
            for (int r = 0; r < 12; r++)
            {
                String type;
                double price;

                if (f == 0)
                {
                    if (isCompactSingle(r))
                    {
                        type = "Compact Single";
                        price = 80.00;
                    }
                    else
                    {
                        type = "Twin Room";
                        price = 120.00;
                    }
                }
                else if (f == 1)
                {
                    type = "Big Room";
                    price = 180.00;
                }
                else
                {
                    type = familyType(r);
                    price = familyPrice(r);
                }

                rooms[f * 12 + r] = new Room(f, r, type, price);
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

    public Room findRoom(int floor, int roomNo)
    {
        if (floor < 0 || floor >= 3 || roomNo < 0 || roomNo >= 12) return null;
        return rooms[floor * 12 + roomNo];
    }

    // Checkin
    public boolean checkIn(String noIc, String name, int dayIn, String type)
    {
        return checkIn(noIc, name, dayIn, type, false);
    }

    public boolean checkIn(String noIc, String name, int dayIn, String type, boolean member)
    {
        return checkIn(noIc, name, dayIn, type, member, null, false);
    }

    public boolean checkIn(String noIc, String name, int dayIn, String type,
                           boolean member, Room wanted, boolean breakfast)
    {
        return checkIn(noIc, name, dayIn, type, member, wanted, breakfast, null);
    }

    public boolean checkIn(String noIc, String name, int dayIn, String type,
                           boolean member, Room wanted, boolean breakfast,
                           String checkInDate)
    {
        if (customerCount >= customers.length) return false;

        Room room = null;

        if (wanted != null && wanted.isAvailable() && wanted.getType().equals(type))
        {
            room = wanted;
        }

        if (room == null) room = findAvailableRoom(type);
        if (room == null) return false;

        room.book();
        customers[customerCount] = createCustomer(noIc, name, room, dayIn, member,
            breakfast, checkInDate);
        customerCount++;
        return true;
    }

    private Customer createCustomer(String noIc, String name, Room room, int dayIn, boolean member)
    {
        return createCustomer(noIc, name, room, dayIn, member, false, null);
    }

    private Customer createCustomer(String noIc, String name, Room room, int dayIn,
                                    boolean member, boolean breakfast)
    {
        return createCustomer(noIc, name, room, dayIn, member, breakfast, null);
    }

    private Customer createCustomer(String noIc, String name, Room room, int dayIn,
                                    boolean member, boolean breakfast, String checkInDate)
    {
        if (member) return new Member(noIc, name, room, dayIn, checkInDate, breakfast);
        return new NonMember(noIc, name, room, dayIn, checkInDate, breakfast);
    }

    public double estimateTotal(String type, int dayIn, boolean member)
    {
        return estimateTotal(type, dayIn, member, false);
    }

    public double estimateTotal(String type, int dayIn, boolean member, boolean breakfast)
    {
        Room room = findAvailableRoom(type);

        if (room == null)
        {
            room = new Room(0, 0, type, priceOf(type));
        }
        Customer preview = createCustomer("", "", room, dayIn, member, breakfast);
        return preview.calcTotal();
    }

    // Checkout
    public double checkOut(String noIc, String paymentMethod)
    {
        for (int i = 0; i < customerCount; i++)
        {
            if (customers[i].getNoIc().equals(noIc))
            {
                Customer leaving = customers[i];
                double total = leaving.calcTotal();

                recordSale(leaving, total, paymentMethod);
                leaving.getRoom().free();

                for (int j = i; j < customerCount - 1; j++)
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

    // Cancel without payment: the room is freed and nothing is added to the
    // sales history, unlike checkOut. The member account is left alone.
    public boolean cancelBooking(String noIc)
    {
        for (int i = 0; i < customerCount; i++)
        {
            if (customers[i].getNoIc().equals(noIc))
            {
                customers[i].getRoom().free();

                for (int j = i; j < customerCount - 1; j++)
                {
                    customers[j] = customers[j + 1];
                }
                customers[customerCount - 1] = null;
                customerCount--;

                return true;
            }
        }
        return false;
    }

    // Load
    public boolean restoreBooking(String noIc, String name, int dayIn, int floor, int roomNo, boolean member)
    {
        return restoreBooking(noIc, name, dayIn, floor, roomNo, member, false);
    }

    public boolean restoreBooking(String noIc, String name, int dayIn, int floor, int roomNo,
                                  boolean member, boolean breakfast)
    {
        return restoreBooking(noIc, name, dayIn, floor, roomNo, member, breakfast, null);
    }

    public boolean restoreBooking(String noIc, String name, int dayIn, int floor, int roomNo,
                                  boolean member, boolean breakfast, String checkInDate)
    {
        if (customerCount >= customers.length) return false;
        if (floor < 0 || floor > 2 || roomNo < 0 || roomNo > 11) return false;

        Room room = findRoom(floor, roomNo);
        if (room == null || !room.isAvailable()) return false;

        room.book();
        customers[customerCount] = createCustomer(noIc, name, room, dayIn, member,
            breakfast, checkInDate);
        customerCount++;
        return true;
    }

    public boolean restoreBooking(String noIc, String name, int dayIn, int floor, int roomNo)
    {
        return restoreBooking(noIc, name, dayIn, floor, roomNo, false);
    }

    public boolean restoreSale(String noIc, String name, String roomType, int dayIn,
                               double total, String paymentMethod, String customerType)
    {
        return restoreSale(noIc, name, roomType, dayIn, total, paymentMethod, customerType, "");
    }

    public boolean restoreSale(String noIc, String name, String roomType, int dayIn,
                               double total, String paymentMethod, String customerType,
                               String saleDate)
    {
        makeRoomForOneMoreSale();

        sales[salesCount] = new Sale(noIc, name, roomType, dayIn, total, paymentMethod,
            customerType, saleDate);
        salesCount++;
        return true;
    }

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

    private void recordSale(Customer customer, double total, String paymentMethod)
    {
        makeRoomForOneMoreSale();

        sales[salesCount] = new Sale(customer.getNoIc(), customer.getName(),
            customer.getRoom().getType(), customer.getDayIn(), total, paymentMethod,
            customer.getCustomerType(), new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        salesCount++;
    }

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

    // Prices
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
                    break;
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
}
