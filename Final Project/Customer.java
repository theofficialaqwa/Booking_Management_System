
/**
 * A guest of the hotel. Abstract, because a guest is always a Member or a
 * Non-member - there is no such thing as a plain, undiscounted Customer.
 *
 * calcTotal() is written ONCE here and asks discountRate() for the rate. That
 * question is abstract, so each subclass answers it: this is the polymorphism
 * the brief asks for. A Customer[] can hold both, and the JVM picks the right
 * discountRate() at runtime.
 *
 * @author Group CSC435
 * @version 2.0
 */
public abstract class Customer
{
    private String noIc;
    private String name;
    private Room room;
    private int dayIn;

    public Customer(String noIc,String name,Room room,int dayIn)
    {
        this.noIc = noIc;
        this.name = name;
        this.room = room;
        this.dayIn = dayIn;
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

    // ---------- the part each subclass decides ----------

    /** Fraction taken off the bill: 0.10 for a member, 0.0 otherwise. */
    public abstract double discountRate();

    /** "Member" or "Non-member" - also what the text files store. */
    public abstract String getCustomerType();

    // ---------- the shared arithmetic ----------

    /** Price before any discount: rate per night x nights. */
    public double subtotal()
    {
        return room.getPrice() * dayIn;
    }

    /** Money taken off, as an amount, not a fraction. */
    public double discount()
    {
        return subtotal() * discountRate();
    }

    /** What the guest actually pays. Same call for both subclasses. */
    public double calcTotal()
    {
        return subtotal() - discount();
    }

    public String toString()
    {
        return "IC Number: " + noIc
             + "\nName: " + name
             + "\nCustomer type: " + getCustomerType()
             + "\nRoom: " + room
             + "\nDays: " + dayIn
             + "\nSubtotal: RM" + String.format("%.2f", subtotal())
             + "\nDiscount: RM" + String.format("%.2f", discount())
             + "\nTotal: RM" + String.format("%.2f", calcTotal());
    }
}
