public class IdentityCard
{
    public static final int LENGTH = 12;

    private IdentityCard() { }

    // Check
    public static String problem(String ic)
    {
        if (ic == null || ic.trim().length() == 0)
        {
            return "Please enter the guest's identity card number.";
        }

        if (!hasValidChars(ic))
        {
            return "Identity card must contain digits only.";
        }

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

        return null;
    }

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

    public static String format(String ic)
    {
        String digits = clean(ic);

        if (digits.length() != LENGTH) return digits;

        return digits.substring(0, 6) + "-" + digits.substring(6, 8) + "-" + digits.substring(8);
    }

    private static boolean hasValidChars(String text)
    {
        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);
            if ((c < '0' || c > '9') && c != '-' && c != ' ') return false;
        }
        return true;
    }
}
