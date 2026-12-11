public abstract class Customer
{
    private String noIc;
    private String name;
    private Room room;
    private int dayIn;
    private boolean breakfast;

    public Customer(String noIc, String name, Room room, int dayIn)
    {
        this(noIc, name, room, dayIn, false);
    }

    public Customer(String noIc, String name, Room room, int dayIn, boolean breakfast)
    {
        this.noIc = noIc;
        this.name = name;
        this.room = room;
        this.dayIn = dayIn;
        this.breakfast = breakfast;
    }

    public String getNoIc()
    {
        return noIc;
    }

    public String getName()
    {
        return name;
    }

    public Room getRoom()
    {
        return room;
    }

    public int getDayIn()
    {
        return dayIn;
    }

    public void setNoIc(String noIc)
    {
        this.noIc = noIc;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setRoom(Room room)
    {
        this.room = room;
    }

    public void setDayIn(int dayIn)
    {
        this.dayIn = dayIn;
    }

    public abstract double discountRate();

    public abstract String getCustomerType();

    public static final double BREAKFAST_RATE = 25.0;

    public boolean hasBreakfast()
    {
        return breakfast;
    }

    public void setBreakfast(boolean breakfast)
    {
        this.breakfast = breakfast;
    }

    public double breakfastTotal()
    {
        return breakfast ? BREAKFAST_RATE * dayIn : 0.0;
    }

    public double subtotal()
    {
        return room.getPrice() * dayIn + breakfastTotal();
    }

    public double discount()
    {
        return subtotal() * discountRate();
    }

    public double calcTotal()
    {
        return subtotal() - discount();
    }
}
