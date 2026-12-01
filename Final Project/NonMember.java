
/**
 * A walk-in guest with no membership: pays the full rate.
 *
 * Kept as its own class rather than "a Member with 0%", so the report can tell
 * the two apart and so every guest is honestly one type or the other.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class NonMember extends Customer
{
    /** No discount at all. */
    public static final double DISCOUNT = 0.0;

    public NonMember(String noIc, String name, Room room, int dayIn)
    {
        super(noIc, name, room, dayIn);
    }

    public double discountRate()
    {
        return DISCOUNT;
    }

    public String getCustomerType()
    {
        return "Non-member";
    }
}
