public abstract class Customer
{
    private String noIc;
    private String name;
    private Room room;
    private int dayIn;
    private String checkInDate;
    private boolean breakfast;

    public Customer(String noIc, String name, Room room, int dayIn)
    {
        this(noIc, name, room, dayIn, today(), false);
    }

    public Customer(String noIc, String name, Room room, int dayIn, boolean breakfast)
    {
        this(noIc, name, room, dayIn, today(), breakfast);
    }

    public Customer(String noIc, String name, Room room, int dayIn,
                    String checkInDate, boolean breakfast)
    {
        this.noIc = noIc;
        this.name = name;
        this.room = room;
        this.dayIn = dayIn;
        this.checkInDate = normaliseDate(checkInDate);
        this.breakfast = breakfast;
    }

    // Today's date as yyyy-MM-dd, the one format the rest of the system stores
    private static String today()
    {
        return new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
    }

    // Accepts yyyy-MM-dd, yyyy/MM/dd, dd-mm-yyyy or dd/mm/yyyy.
    // Returns the date as yyyy-MM-dd, or null when the text is not a real date.
    public static String parseDate(String text)
    {
        if (text == null) return null;

        String t = text.trim().replace('/', '-').replace('.', '-');
        if (t.length() == 0) return null;

        java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd");
        iso.setLenient(false);
        java.text.SimpleDateFormat dayFirst = new java.text.SimpleDateFormat("dd-MM-yyyy");
        dayFirst.setLenient(false);

        try
        {
            return iso.format(iso.parse(t));
        }
        catch (java.text.ParseException e)
        {
            // try the day-first format below
        }

        try
        {
            return iso.format(dayFirst.parse(t));
        }
        catch (java.text.ParseException e)
        {
            return null;
        }
    }

    // Blank or unparseable text falls back to today
    public static String normaliseDate(String text)
    {
        String iso = parseDate(text);
        return iso == null ? today() : iso;
    }

    // yyyy-MM-dd -> dd/MM/yyyy, for what the user reads
    public static String displayDate(String iso)
    {
        if (iso == null) return "";
        if (iso.length() != 10) return iso;

        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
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

    public String getCheckInDate()
    {
        return checkInDate;
    }

    public void setCheckInDate(String checkInDate)
    {
        this.checkInDate = normaliseDate(checkInDate);
    }

    // Check-out date = check-in date + number of nights
    public String getCheckOutDate()
    {
        try
        {
            java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd");
            iso.setLenient(false);
            java.util.Date in = iso.parse(checkInDate);
            java.util.Calendar cal = java.util.Calendar.getInstance();
            cal.setTime(in);
            cal.add(java.util.Calendar.DAY_OF_MONTH, dayIn);
            return iso.format(cal.getTime());
        }
        catch (java.text.ParseException e)
        {
            return "";
        }
    }

    public abstract double discountRate();

    public abstract String getCustomerType();

    public static final double BREAKFAST_RATE = 25.0;

    public boolean hasBreakfast()
    {
        return breakfast;
    }

    public void setBreakfast(boolean breakfast)
    {
        this.breakfast = breakfast;
    }

    public double breakfastTotal()
    {
        return breakfast ? BREAKFAST_RATE * dayIn : 0.0;
    }

    public double subtotal()
    {
        return room.getPrice() * dayIn + breakfastTotal();
    }

    public double discount()
    {
        return subtotal() * discountRate();
    }

    public double calcTotal()
    {
        return subtotal() - discount();
    }
}
