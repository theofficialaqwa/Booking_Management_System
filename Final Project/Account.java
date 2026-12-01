import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * A guest's login.
 *
 * The password itself is never stored. Each account keeps a random salt and the
 * SHA-256 of salt + password, both as hex, so the same password on two accounts
 * produces two different hashes and the file never holds anything usable.
 *
 * An account is only the discount: it says who the guest is and that they are a
 * Member. The stay itself lives in the booking file, as it always did.
 *
 * @author Group CSC435
 * @version 1.0
 */
public class Account
{
    private static final int SALT_BYTES = 16;
    private static final String ALGORITHM = "SHA-256";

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

    /** A new account: fresh salt, hash of the password the guest typed. */
    public static Account create(String ic, String name, String password)
    {
        String salt = newSalt();
        return new Account(ic, name, salt, digest(salt, password));
    }

    /** Used by AccountManager when reading the file back. */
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

    /** True when the password typed now hashes to what is on file. */
    public boolean matches(String password)
    {
        if (password == null) return false;

        String attempt = digest(salt, password);

        // constant-time compare: the comparison itself should not leak how
        // much of the hash was right
        return MessageDigest.isEqual(
            attempt.getBytes(StandardCharsets.UTF_8),
            hash.getBytes(StandardCharsets.UTF_8));
    }

    /** SHA-256 of the salt followed by the password, as hex. */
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
            // SHA-256 is required of every Java platform; if it is missing,
            // nothing about this program can be trusted
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    /** 16 random bytes as hex - different for every account. */
    static String newSalt()
    {
        byte[] bytes = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(bytes);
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

    public String toString()
    {
        return name + " (" + ic + ")";
    }
}
