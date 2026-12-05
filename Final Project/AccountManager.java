import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class AccountManager
{
    public static final String FILE = "accounts.csv";
    private static final String HEADER = "ic,name,salt,hash";

    private static final int MAX = 200;

    private Account[] accounts = new Account[MAX];
    private int count = 0;

    // Load
    public String load()
    {
        accounts = new Account[MAX];
        count = 0;

        ArrayList<String> lines = readLines();

        if (lines == null)
        {
            return "No accounts file yet (" + FILE + "). Starting with none.";
        }

        for (int i = 0; i < lines.size(); i++)
        {
            String line = lines.get(i).trim();

            if (line.length() == 0) continue;
            if (line.toLowerCase().startsWith("ic,")) continue;

            String[] f = DataManager.splitLine(line);

            if (f.length < 4) continue;

            String ic = f[0].trim();
            String name = f[1].trim();
            String salt = f[2].trim();
            String hash = f[3].trim();

            if (ic.length() == 0 || salt.length() == 0 || hash.length() == 0) continue;
            if (count >= accounts.length) break;

            accounts[count] = Account.restore(ic, name, salt, hash);
            count++;
        }

        return "Loaded " + count + " account(s).";
    }

    // Save
    public boolean save()
    {
        String[] lines = new String[count + 1];
        lines[0] = HEADER;

        for (int i = 0; i < count; i++)
        {
            lines[i + 1] = DataManager.quote(accounts[i].getIc()) + ","
                + DataManager.quote(accounts[i].getName()) + ","
                + accounts[i].getSalt() + ","
                + accounts[i].getHash();
        }

        return DataManager.writeAtomically(FILE, lines);
    }

    // Accounts
    public Account find(String ic)
    {
        if (ic == null) return null;

        for (int i = 0; i < count; i++)
        {
            if (accounts[i].getIc().equals(ic)) return accounts[i];
        }
        return null;
    }

    public boolean isRegistered(String ic)
    {
        return find(ic) != null;
    }

    public boolean register(String ic, String name, String password)
    {
        if (ic == null || ic.length() == 0) return false;
        if (password == null || password.length() == 0) return false;
        if (isRegistered(ic)) return false;
        if (count >= accounts.length) return false;

        accounts[count] = Account.create(ic, name, password);
        count++;
        return true;
    }

    public Account authenticate(String ic, String password)
    {
        Account account = find(ic);

        if (account == null) return null;
        if (!account.matches(password)) return null;
        return account;
    }

    private ArrayList<String> readLines()
    {
        File file = new File(FILE);

        if (!file.isFile())
        {
            return null;
        }

        ArrayList<String> lines = new ArrayList<String>();

        try (BufferedReader in = new BufferedReader(new FileReader(file)))
        {
            String line = in.readLine();

            while (line != null)
            {
                lines.add(line);
                line = in.readLine();
            }
        }
        catch (IOException ex)
        {
            return new ArrayList<String>();
        }
        return lines;
    }
}
