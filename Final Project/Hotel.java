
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

    // Checkin
    public boolean checkIn(String noIc, String name, int dayIn, String type)
    {
        if (customerCount >= customers.length) return false;

        Room room = findAvailableRoom(type);
        if (room == null) return false;

        room.book();
        customers[customerCount] = new Customer(noIc,name,room,dayIn);
        customerCount++;
        return true;
    }

    // Checkout
    public double checkOut(String noIc)
    {
        for (int i=0; i < customerCount; i++)
        {
            if (customers[i].getNoIc().equals(noIc))
            {
                double total = customers[i].calcTotal();
                customers[i].getRoom().free();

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
