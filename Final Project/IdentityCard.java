/**
 * Malaysian identity card checks, in one place.
 *
 * A card is twelve digits: YYMMDD-PB-###G. The screens used to accept anything,
 * which let a 5-digit IC into the booking file - and since check-out looks a
 * guest up by IC, a short or mistyped card is not a cosmetic problem.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class IdentityCard
{
    /** Twelve digits, no dashes, as it is stored. */
    public static final int LENGTH = 12;

    private IdentityCard() { }

    /** Null when the card is usable, otherwise the sentence to show the user. */
    public static String problem(String ic)
    {
        String digits = clean(ic);

        if (digits.length() == 0)
        {
            return "Please enter the guest's identity card number.";
        }

        if (digits.length() < LENGTH)
        {
            return "Identity card must be " + LENGTH + " digits - only "
                + digits.length() + " entered.";
        }

        if (digits.length() > LENGTH)
        {
            return "Identity card must be " + LENGTH + " digits - "
                + digits.length() + " entered.";
        }

        if (!onlyDigits(digits))
        {
            return "Identity card must contain digits only.";
        }

        return null;
    }

    public static boolean isValid(String ic)
    {
        return problem(ic) == null;
    }

    /** Dashes and spaces typed by the user are dropped before checking. */
    public static String clean(String ic)
    {
        if (ic == null) return "";

        StringBuilder out = new StringBuilder();

        for (int i = 0; i < ic.length(); i++)
        {
            char c = ic.charAt(i);

            if (c >= '0' && c <= '9') out.append(c);
        }
        return out.toString();
    }

    /** 900101015566 -> 900101-01-5566. Anything unexpected is returned as is. */
    public static String format(String ic)
    {
        String digits = clean(ic);

        if (digits.length() != LENGTH) return digits;

        return digits.substring(0, 6) + "-" + digits.substring(6, 8) + "-" + digits.substring(8);
    }

    private static boolean onlyDigits(String text)
    {
        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }
}
