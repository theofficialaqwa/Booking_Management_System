/**
 * The one hardcoded staff login.
 *
 * Deliberately not an Account: it lives in the code, is never written to
 * accounts.csv, and can therefore never be duplicated, edited or deleted from
 * the interface. There is exactly one admin and it always signs in the same way.
 *
 * It also uses a *username* rather than an identity card. Guests only ever have
 * twelve digits, so "admin" and a card can never collide - no reserved IC has
 * to be blocked at sign-up, because the two namespaces are different shapes.
 *
 * @author Group CSC435
 * @version 1.0
 */
public class Admin
{
    public static final String USERNAME = "admin";
    public static final String PASSWORD = "1234";

    private Admin() { }

    /** True when the identifier typed is the staff name, not a card. */
    public static boolean isAdminName(String identifier)
    {
        if (identifier == null) return false;
        return identifier.trim().equalsIgnoreCase(USERNAME);
    }

    public static boolean authenticate(String identifier, String password)
    {
        if (!isAdminName(identifier)) return false;
        return PASSWORD.equals(password);
    }
}
