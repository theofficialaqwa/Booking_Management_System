/**
 * One completed booking, kept as a sales record after the guest checks out.
 *
 * The amount is COPIED when the sale is recorded, not recalculated later:
 * Customer.calcTotal() reads Room.getPrice(), and the Admin tab can change
 * that price. A sales record must not move when a rate is edited.
 *
 * @author Group CSC435
 * @version 1.0
 */
public class Sale
{
    private String noIc;
    private String name;
    private String roomType;
    private int dayIn;
    private double total;
    private String paymentMethod;
    private String customerType;

    public Sale(String noIc, String name, String roomType, int dayIn, double total,
                String paymentMethod, String customerType)
    {
        this.noIc = noIc;
        this.name = name;
        this.roomType = roomType;
        this.dayIn = dayIn;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.customerType = customerType;
    }

    public String getNoIc()
    {
        return noIc;
    }

    public String getName()
    {
        return name;
    }

    public String getRoomType()
    {
        return roomType;
    }

    public int getDayIn()
    {
        return dayIn;
    }

    public double getTotal()
    {
        return total;
    }

    public String getPaymentMethod()
    {
        return paymentMethod;
    }

    public String getCustomerType()
    {
        return customerType;
    }

    public String toString()
    {
        return String.format("%-14s %-16s %2d night(s)  RM%8.2f  %-10s %s",
            name, roomType, dayIn, total, customerType, paymentMethod);
    }
}
