import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

/**
 * Screen 9 - Summary report (admin).
 *
 * The report choice list on the left decides what the panel on the right shows.
 * The PDF button saves exactly what is on screen, so the file and the demo can
 * never disagree.
 *
 * @author Group CSC435
 * @version 2.0
 */
public class SummaryScreen extends Screen
{
    private final JList<String> choices = new JList<String>(ReportBuilder.CHOICES);
    private final JTextArea report = new JTextArea();
    private final JLabel status = new JLabel(" ");

    public SummaryScreen(MainFrame app)
    {
        super(app);

        report.setEditable(false);
        report.setFont(MONO);
        report.setBackground(PAPER);

        add(head("SUMMARY REPORT", MainFrame.ADMIN_MENU), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody()
    {
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildChoices(), BorderLayout.WEST);
        body.add(buildReport(), BorderLayout.CENTER);
        body.add(buildFooter(), BorderLayout.SOUTH);
        return body;
    }

    private JPanel buildChoices()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 8));
        holder.setOpaque(false);
        holder.setPreferredSize(new Dimension(260, 0));
        holder.add(caption("REPORT CHOICE"), BorderLayout.NORTH);

        choices.setFont(BODY);
        choices.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        choices.setBorder(new EmptyBorder(8, 10, 8, 10));
        choices.setSelectedIndex(0);
        choices.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) refresh();
        });

        JScrollPane scroll = new JScrollPane(choices);
        scroll.setBorder(BorderFactory.createLineBorder(BLOCK, 1));
        holder.add(scroll, BorderLayout.CENTER);
        return holder;
    }

    private JPanel buildReport()
    {
        JPanel holder = new JPanel(new BorderLayout(0, 8));
        holder.setOpaque(false);
        holder.add(caption("SUMMARY"), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(report);
        scroll.setBorder(BorderFactory.createLineBorder(BLOCK, 1));
        holder.add(scroll, BorderLayout.CENTER);
        return holder;
    }

    private JPanel buildFooter()
    {
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);

        status.setFont(SMALL);
        status.setForeground(INK);

        JButton refreshButton = new JButton("Refresh report");
        refreshButton.setFont(SMALL);
        refreshButton.setBackground(CARD);
        refreshButton.setOpaque(true);
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> refresh());

        JButton pdfButton = new JButton("Save report as PDF");
        pdfButton.setFont(SMALL);
        pdfButton.setBackground(BLOCK);
        pdfButton.setOpaque(true);
        pdfButton.setFocusPainted(false);
        pdfButton.addActionListener(e -> savePdf());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(refreshButton);
        buttons.add(pdfButton);

        footer.add(status, BorderLayout.WEST);
        footer.add(buttons, BorderLayout.EAST);
        return footer;
    }

    // ---------- actions ----------

    private String chosenReport()
    {
        String choice = choices.getSelectedValue();
        return (choice == null) ? ReportBuilder.CHOICES[0] : choice;
    }

    private void savePdf()
    {
        String choice = chosenReport();

        File target = PdfWriter.askTarget(this, "Save report as PDF",
            "hotel_report_" + PdfWriter.safeFileName(choice, "summary") + ".pdf");

        if (target == null) return;

        PdfWriter pdf = new PdfWriter("Hotel summary report - " + choice);
        pdf.addText(report.getText());

        if (pdf.save(target.getAbsolutePath()))
        {
            status.setText("Saved " + target.getName());
            say("Report saved to:\n" + target.getAbsolutePath());
        }
        else
        {
            warn("Could not save " + target.getAbsolutePath());
        }
    }

    // ---------- refresh ----------

    @Override
    public void onShow()
    {
        if (!app.isAdminUnlocked())
        {
            app.go(MainFrame.SIGN_IN);
            return;
        }

        refresh();
    }

    private void refresh()
    {
        String choice = chosenReport();

        report.setText(ReportBuilder.build(hotel(), choice));
        report.setCaretPosition(0);

        status.setText(choice + " - " + hotel().getRooms().length + " rooms, "
            + hotel().getCustomerCount() + " guest(s) in house, "
            + hotel().getSalesCount() + " completed sale(s)");
    }
}
