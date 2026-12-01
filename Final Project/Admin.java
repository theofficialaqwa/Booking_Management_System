public class Admin
{
    public static final String USERNAME = "admin";
    public static final String PASSWORD = "1234";

    private Admin() { }

    // Login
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
