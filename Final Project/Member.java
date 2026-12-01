
/**
 * A guest who joined the hotel's membership programme: 10% off the bill.
 *
 * This class adds no fields at all. That is the point - inheritance lets it
 * reuse everything Customer already has (IC, name, room, nights) and answer
 * only the two questions Customer leaves open.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class Member extends Customer
{
    /** Rate taken off a member's bill. */
    public static final double DISCOUNT = 0.10;

    public Member(String noIc, String name, Room room, int dayIn)
    {
        super(noIc, name, room, dayIn);
    }

    public double discountRate()
    {
        return DISCOUNT;
    }

    public String getCustomerType()
    {
        return "Member";
    }
}
