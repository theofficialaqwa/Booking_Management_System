public class Member extends Customer
{
    public static final double DISCOUNT = 0.10;

    public Member(String noIc, String name, Room room, int dayIn)
    {
        super(noIc, name, room, dayIn);
    }

    public Member(String noIc, String name, Room room, int dayIn, boolean breakfast)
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
        return "Member";
    }
}
