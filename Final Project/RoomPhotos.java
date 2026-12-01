import javax.imageio.ImageIO;
import java.awt.Image;
import java.io.File;

/**
 * Room photographs.
 *
 * The wireframe shows a picture beside the room description. The files are not
 * in the project yet, so every screen asks this class for the image and falls
 * back to the grey placeholder block when the file is missing. Dropping
 * images/room_compact_single.png (and friends) into the folder is enough to
 * replace the placeholder - no code change, no rebuild of the layout.
 *
 * File name comes from the room type: "Large Family" -> room_large_family.png
 *
 * @author Group CSC435
 * @version 1.0
 */
public class RoomPhotos
{
    /** Folder the pictures are looked up in, relative to the project folder. */
    public static final String FOLDER = "images";

    private RoomPhotos() { }

    /** Where a room type's picture would live, whether or not it exists. */
    public static String path(String type)
    {
        return FOLDER + "/room_" + slug(type) + ".png";
    }

    /** "Large Family" -> "large_family". Used for the file name only. */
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

    /** The picture, or null when it has not been supplied yet. */
    public static Image load(String type)
    {
        File file = new File(path(type));
        if (!file.isFile()) return null;

        try
        {
            return ImageIO.read(file);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public static boolean exists(String type)
    {
        return new File(path(type)).isFile();
    }
}
