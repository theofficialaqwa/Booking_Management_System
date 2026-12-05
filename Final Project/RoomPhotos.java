import javax.imageio.ImageIO;
import java.awt.Image;
import java.io.File;
import java.io.IOException;

public class RoomPhotos
{
    public static final String FOLDER = "images";

    private RoomPhotos() { }

    // Photos
    public static String path(String type)
    {
        return FOLDER + "/room_" + slug(type) + ".jpg";
    }

    public static String slug(String type)
    {
        if (type == null) return "unknown";

        String lower = type.trim().toLowerCase();
        StringBuilder out = new StringBuilder();

        for (int i = 0; i < lower.length(); i++)
        {
            char c = lower.charAt(i);

            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9'))
            {
                out.append(c);
            }
            else if (out.length() > 0 && out.charAt(out.length() - 1) != '_')
            {
                out.append('_');
            }
        }

        while (out.length() > 0 && out.charAt(out.length() - 1) == '_')
        {
            out.setLength(out.length() - 1);
        }

        return out.length() == 0 ? "unknown" : out.toString();
    }

    public static Image load(String type)
    {
        File file = new File(path(type));
        if (!file.isFile()) return null;

        try
        {
            return ImageIO.read(file);
        }
        catch (IOException e)
        {
            return null;
        }
    }

    public static boolean exists(String type)
    {
        return new File(path(type)).isFile();
    }
}
