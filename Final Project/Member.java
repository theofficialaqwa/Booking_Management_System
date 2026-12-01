public class Member extends Customer
{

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
