
/**
 * Write a description of class Customer here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Customer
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

    public double calcTotal()
    {
        return room.getPrice() * dayIn;
    }

    public String toString()
    {
        return "IC Number: " + noIc + "\nName: " + name + "\nRoom: " + room + "\nDays: " + dayIn + "\nTotal: RM" + String.format("%.2f", calcTotal());
    }
}
