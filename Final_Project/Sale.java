public class Sale
{
    private String noIc;
    private String name;
    private String roomType;
    private int dayIn;
    private double total;
    private String paymentMethod;
    private String customerType;
    private String saleDate;

    public Sale(String noIc, String name, String roomType, int dayIn, double total,
                String paymentMethod, String customerType)
    {
        this(noIc, name, roomType, dayIn, total, paymentMethod, customerType, "");
    }

    public Sale(String noIc, String name, String roomType, int dayIn, double total,
                String paymentMethod, String customerType, String saleDate)
    {
        this.noIc = noIc;
        this.name = name;
        this.roomType = roomType;
        this.dayIn = dayIn;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.customerType = customerType;
        this.saleDate = saleDate;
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

    public String getSaleDate()
    {
        return saleDate;
    }

    public String getSaleMonth()
    {
        return saleDate.length() >= 7 ? saleDate.substring(0, 7) : "unknown";
    }

    public String getSaleYear()
    {
        return saleDate.length() >= 4 ? saleDate.substring(0, 4) : "unknown";
    }

    @Override
    public String toString()
    {
        return String.format("%-14s %-16s %2d night(s)  RM%8.2f  %-10s %s",
            name, roomType, dayIn, total, customerType, paymentMethod);
    }
}
