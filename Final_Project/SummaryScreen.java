import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

public class SummaryScreen extends Screen
{
    private static final long serialVersionUID = 1L;

    private final JList<String> choices = new JList<String>(ReportBuilder.CHOICES);
    private final JTextField roomSearchField = new JTextField();
    private final JTextArea report = new JTextArea();
    private final JLabel status = new JLabel(" ");

    // Room type the report is narrowed to; empty means every type
    private String roomFilter = "";

    public SummaryScreen(MainFrame app)
    {
        super(app);

        report.setEditable(false);
        report.setFont(MONO);
        report.setBackground(PAPER);

        add(head("SUMMARY REPORT", MainFrame.ADMIN_MENU), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    // Layout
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
        holder.add(buildReportHead(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(report);
        scroll.setBorder(BorderFactory.createLineBorder(BLOCK, 1));
        holder.add(scroll, BorderLayout.CENTER);
        return holder;
    }

    // The SUMMARY caption bar carries the room-type filter and its SUBMIT button
    private JPanel buildReportHead()
    {
        JPanel head = new JPanel(new BorderLayout(10, 0));
        head.setOpaque(true);
        head.setBackground(BLOCK);

        JLabel title = new JLabel("SUMMARY");
        title.setFont(BODY);
        title.setForeground(INK);
        title.setBorder(new EmptyBorder(6, 12, 6, 12));
        head.add(title, BorderLayout.WEST);

        roomSearchField.setFont(SMALL);
        roomSearchField.setPreferredSize(new Dimension(10, 28));
        roomSearchField.setToolTipText("Type a room type, e.g. Big Room. Leave empty for every type.");
        roomSearchField.addActionListener(e -> applyFilter());

        JButton submit = new JButton("SUBMIT");
        submit.setFont(SMALL);
        submit.setOpaque(true);
        submit.setBackground(CARD);
        submit.setForeground(INK);
        submit.setFocusPainted(false);
        submit.setPreferredSize(new Dimension(96, 28));
        submit.addActionListener(e -> applyFilter());

        JPanel right = new JPanel(new BorderLayout(8, 0));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(0, 0, 0, 8));
        right.add(roomSearchField, BorderLayout.CENTER);
        right.add(submit, BorderLayout.EAST);

        head.add(right, BorderLayout.CENTER);
        return head;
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

    private String chosenReport()
    {
        String choice = choices.getSelectedValue();
        return (choice == null) ? ReportBuilder.CHOICES[0] : choice;
    }

    // Actions
    private void applyFilter()
    {
        String typed = roomSearchField.getText().trim();

        if (typed.length() == 0)
        {
            roomFilter = "";
        }
        else
        {
            // Accept any letter case, so "big room" finds "Big Room"
            String found = null;

            for (String type : hotel().getRoomTypes())
            {
                if (type.equalsIgnoreCase(typed))
                {
                    found = type;
                    break;
                }
            }

            if (found == null)
            {
                status.setText("No room type called \"" + typed + "\". Try: "
                    + String.join(", ", hotel().getRoomTypes()));
                return;
            }

            roomFilter = found;
            roomSearchField.setText(found);
        }

        refresh();
    }
    private void savePdf()
    {
        String choice = chosenReport();
        String scope = (roomFilter.length() == 0) ? "" : "_" + roomFilter;

        File target = PdfWriter.askTarget(this, "Save report as PDF",
            "hotel_report_" + PdfWriter.safeFileName(choice + scope, "summary") + ".pdf");

        if (target == null) return;

        PdfWriter pdf = new PdfWriter("Hotel summary report - " + choice
            + (roomFilter.length() == 0 ? "" : " (" + roomFilter + ")"));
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

    // Refresh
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

        report.setText(ReportBuilder.build(hotel(), choice, roomFilter));
        report.setCaretPosition(0);

        String scope = (roomFilter.length() == 0) ? "all room types" : roomFilter;

        status.setText(choice + " - " + scope + " - "
            + hotel().getRooms().length + " rooms, "
            + hotel().getCustomerCount() + " guest(s) in house, "
            + hotel().getSalesCount() + " completed sale(s)");
    }
}
