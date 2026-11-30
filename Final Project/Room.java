
/**
 * Write a description of class Room here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Room
{
    private int floor;
    private int roomNo;
    private String type;
    private double price;
    private boolean booked;

    public Room(int floor,int roomNo,String type,double price)
    {
        this.floor = floor;
        this.roomNo = roomNo;
        this.type = type;
        this.price = price;
    }

    public int getFloor()
    {
        return floor;
    }

    public int getRoomNo()
    {
        return roomNo;
    }

    public String getType()
    {
        return type;
    }

    public double getPrice()
    {
        return price;
    }

    public void setPrice(double price)
    {
        this.price = price;
    }

    public boolean isAvailable()
    {
        return !booked;
    }

    public void book()
    {
        booked = true;
    }

    public void free()
    {
        booked = false;
    }

    public String toString()
    {
        return "Floor: " + (floor + 1) + "\nRoom: " + (roomNo + 1) + " (" + type + ")" + "\nRM" + String.format("%.2f",price);
    }

}
