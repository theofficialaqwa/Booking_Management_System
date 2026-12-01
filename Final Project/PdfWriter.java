import java.awt.Component;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

public class PdfWriter
{

    private static final double PAGE_WIDTH = 595;
    private static final double PAGE_HEIGHT = 842;
    private static final double MARGIN = 45;
    private static final double LINE_HEIGHT = 11.5;
    private static final double FONT_SIZE = 9;

    private ArrayList<String> lines = new ArrayList<String>();
    private String title;

    // Document
    public PdfWriter(String title)
    {
        this.title = (title == null) ? "" : title;
    }

    public void add(String line)
    {
        lines.add(line == null ? "" : line);
    }

    public void addText(String text)
    {
        if (text == null) return;

        String[] rows = text.split("\n", -1);
        for (int i = 0; i < rows.length; i++)
        {
            lines.add(rows[i]);
        }
    }

    // Save
    public boolean save(String fileName)
    {
        try (FileOutputStream out = new FileOutputStream(fileName))
        {
            out.write(build());
            return true;
        }
        catch (IOException ex)
        {
            return false;
        }
    }

    public static File askTarget(Component parent, String dialogTitle, String suggestedName)
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(dialogTitle);
        chooser.setSelectedFile(new File(suggestedName));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF file (*.pdf)", "pdf"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return null;

        File chosen = chooser.getSelectedFile();
        if (chosen == null) return null;

        if (!chosen.getName().toLowerCase().endsWith(".pdf"))
        {
            chosen = new File(chosen.getAbsolutePath() + ".pdf");
        }
        return chosen;
    }

    public static String safeFileName(String text, String fallback)
    {
        if (text == null) return fallback;

        String safe = text.trim().replaceAll("[^A-Za-z0-9]+", "_");
        safe = safe.replaceAll("^_+|_+$", "");

        return (safe.length() == 0) ? fallback : safe;
    }

    private byte[] build()
    {
        int perPage = (int) ((PAGE_HEIGHT - 2 * MARGIN) / LINE_HEIGHT);

        int totalLines = Math.max(lines.size(), 1);
        int pageCount = (totalLines + perPage - 1) / perPage;

        ArrayList<String> objects = new ArrayList<String>();

        int firstPageObject = 3;
        int fontRegular = firstPageObject + pageCount * 2;
        int fontBold = fontRegular + 1;

        String kids = "";
        for (int p = 0; p < pageCount; p++)
        {
            int pageObject = firstPageObject + p * 2;
            if (p > 0) kids = kids + " ";
            kids = kids + pageObject + " 0 R";
        }

        objects.add("<< /Type /Catalog /Pages 2 0 R >>");
        objects.add("<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>");

        for (int p = 0; p < pageCount; p++)
        {
            int contentObject = firstPageObject + p * 2 + 1;
            objects.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 "
                + (int) PAGE_WIDTH + " " + (int) PAGE_HEIGHT + "]"
                + " /Resources << /Font << /F1 " + fontRegular + " 0 R /F2 "
                + fontBold + " 0 R >> >>"
                + " /Contents " + contentObject + " 0 R >>");

            String content = pageContent(p, perPage, pageCount);
            objects.add("<< /Length " + content.length() + " >>\nstream\n"
                + content + "\nendstream");
        }

        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>");
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");

        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");

        int[] offsets = new int[objects.size() + 1];

        for (int i = 0; i < objects.size(); i++)
        {
            offsets[i + 1] = pdf.length();
            pdf.append(i + 1).append(" 0 obj\n").append(objects.get(i)).append("\nendobj\n");
        }

        int xrefOffset = pdf.length();
        pdf.append("xref\n0 ").append(objects.size() + 1).append("\n");
        pdf.append("0000000000 65535 f \n");

        for (int i = 1; i <= objects.size(); i++)
        {
            pdf.append(pad(offsets[i])).append(" 00000 n \n");
        }

        pdf.append("trailer\n<< /Size ").append(objects.size() + 1)
           .append(" /Root 1 0 R /Info << /Title (").append(escape(title))
           .append(") /Producer (Transylvania Hotel Booking System) >> >>\n");
        pdf.append("startxref\n").append(xrefOffset).append("\n%%EOF\n");

        return pdf.toString().getBytes();
    }

    private String pageContent(int page, int perPage, int pageCount)
    {
        StringBuilder body = new StringBuilder();

        body.append("BT\n/F1 ").append(FONT_SIZE).append(" Tf\n1 0 0 1 ")
            .append(MARGIN).append(" ").append((int) (PAGE_HEIGHT - MARGIN))
            .append(" Tm\n").append(LINE_HEIGHT).append(" TL\n");

        int from = page * perPage;
        int to = Math.min(from + perPage, lines.size());

        for (int i = from; i < to; i++)
        {
            body.append("(").append(escape(lines.get(i))).append(") Tj\nT*\n");
        }
        body.append("ET\n");

        body.append("BT\n/F2 8 Tf\n1 0 0 1 ")
            .append(MARGIN).append(" ").append(MARGIN / 2).append(" Tm\n")
            .append("(Page ").append(page + 1).append(" of ").append(pageCount)
            .append(") Tj\nET\n");

        return body.toString();
    }

    private String escape(String text)
    {
        StringBuilder safe = new StringBuilder();

        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);

            if (c == '(' || c == ')' || c == '\\')
            {
                safe.append('\\').append(c);
            }
            else if (c == '\t')
            {
                safe.append("    ");
            }
            else if (c < 32)
            {
                safe.append(' ');
            }
            else if (c > 126)
            {
                safe.append('?');
            }
            else
            {
                safe.append(c);
            }
        }
        return safe.toString();
    }

    private String pad(int value)
    {
        String text = Integer.toString(value);

        while (text.length() < 10)
        {
            text = "0" + text;
        }
        return text;
    }
}
