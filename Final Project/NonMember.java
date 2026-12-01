public class NonMember extends Customer
{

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
