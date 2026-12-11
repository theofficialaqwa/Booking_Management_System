public class NonMember extends Customer
{
    public static final double DISCOUNT = 0.0;

    public NonMember(String noIc, String name, Room room, int dayIn)
    {
        super(noIc, name, room, dayIn);
    }

    public NonMember(String noIc, String name, Room room, int dayIn, boolean breakfast)
    {
        super(noIc, name, room, dayIn, breakfast);
    }

    @Override
    public double discountRate()
    {
        return DISCOUNT;
    }

    @Override
    public String getCustomerType()
    {
        return "Non-member";
    }
}
