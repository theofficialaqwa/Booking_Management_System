import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * The hotel receipt, used by both registration and check-out.
 *
 * Kept in one place so the slip a guest sees at the desk and the PDF file are
 * the same text, built from the same model numbers (subtotal, discount,
 * calcTotal) that the rest of the program uses.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class Receipts
{
    private Receipts() { }

    /** Shown at the desk and saved as a PDF by PdfWriter. */
    public static String build(Customer customer, String payment, String status)
    {
        if (customer == null) return "";

        Room room = customer.getRoom();
        String line = "--------------------------------------------------------------\n";
        String dash = "......................................................\n";

        String text = "          TRANSLYVANIA'S HOTEL\n"
            + "     Jalan Bukit Nusantara, 40450 Shah Alam\n"
            + line
            + String.format("  %-16s %s\n", "Guest", customer.getName())
            + String.format("  %-16s %s\n", "Identity card", customer.getNoIc())
            + String.format("  %-16s %s\n", "Customer type", customer.getCustomerType())
            + dash
            + String.format("  %-16s Floor %d / Room %d\n", "Room",
                room.getFloor() + 1, room.getRoomNo() + 1)
            + String.format("  %-16s %s\n", "Room type", room.getType())
            + String.format("  %-16s RM%.2f\n", "Rate per night", room.getPrice())
            + String.format("  %-16s %d\n", "Number of days", customer.getDayIn())
            + dash
            + String.format("  %-16s RM%.2f\n", "Subtotal", customer.subtotal());

        double discount = customer.discount();

        if (discount > 0)
        {
            text = text
                + String.format("  %-16s -RM%.2f\n", "Discount", discount)
                + String.format("  %-16s %s\n", "",
                    "(" + Math.round(customer.discountRate() * 100) + "% " + customer.getCustomerType() + ")");
        }

        text = text + line
            + String.format("  %-16s RM%.2f\n", "TOTAL", customer.calcTotal())
            + line
            + String.format("  %-16s %s\n", "Payment", payment)
            + String.format("  %-16s %s\n", "Status", status)
            + String.format("  %-16s %s\n", "Printed",
                new SimpleDateFormat("dd MMM yyyy, h:mm a").format(new Date()));

        return text;
    }
}
