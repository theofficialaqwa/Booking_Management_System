import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class Account
{
    private static final int SALT_BYTES = 16;
    private static final String ALGORITHM = "SHA-256";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final String ic;
    private final String name;
    private final String salt;
    private final String hash;

    private Account(String ic, String name, String salt, String hash)
    {
        this.ic = ic;
        this.name = name;
        this.salt = salt;
        this.hash = hash;
    }

    // Password
    public static Account create(String ic, String name, String password)
    {
        String salt = newSalt();
        return new Account(ic, name, salt, digest(salt, password));
    }

    static Account restore(String ic, String name, String salt, String hash)
    {
        return new Account(ic, name, salt, hash);
    }

    public String getIc()
    {
        return ic;
    }

    public String getName()
    {
        return name;
    }

    public String getSalt()
    {
        return salt;
    }

    public String getHash()
    {
        return hash;
    }

    public boolean matches(String password)
    {
        if (password == null) return false;

        String attempt = digest(salt, password);

        return MessageDigest.isEqual(
            attempt.getBytes(StandardCharsets.UTF_8),
            hash.getBytes(StandardCharsets.UTF_8));
    }

    static String digest(String salt, String password)
    {
        String text = salt + (password == null ? "" : password);

        try
        {
            MessageDigest sha = MessageDigest.getInstance(ALGORITHM);
            return hex(sha.digest(text.getBytes(StandardCharsets.UTF_8)));
        }
        catch (NoSuchAlgorithmException ex)
        {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    static String newSalt()
    {
        byte[] bytes = new byte[SALT_BYTES];
        RANDOM.nextBytes(bytes);
        return hex(bytes);
    }

    private static String hex(byte[] bytes)
    {
        StringBuilder out = new StringBuilder(bytes.length * 2);

        for (int i = 0; i < bytes.length; i++)
        {
            int value = bytes[i] & 0xff;

            if (value < 16) out.append('0');
            out.append(Integer.toHexString(value));
        }
        return out.toString();
    }

    @Override
    public String toString()
    {
        return name + " (" + ic + ")";
    }
}
