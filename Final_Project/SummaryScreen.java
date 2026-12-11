import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;

public class SummaryScreen extends Screen
{
    private static final long serialVersionUID = 1L;

    private static final String ALL_TYPES = "All room types";

    private final JList<String> choices = new JList<String>(ReportBuilder.CHOICES);
    private final JComboBox<String> roomBox = new JComboBox<String>();
    private final JTextArea report = new JTextArea();
    private final JLabel status = new JLabel(" ");

    // Room type the report is narrowed to; empty means every type
    private String roomFilter = "";

    // True while the combo is being refilled, so its own events are ignored
    private boolean rebuilding;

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

        roomBox.setFont(SMALL);
        roomBox.setPreferredSize(new Dimension(10, 28));
        roomBox.addActionListener(e -> {
            if (!rebuilding) applyFilter();
        });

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
        right.add(roomBox, BorderLayout.CENTER);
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
        Object chosen = roomBox.getSelectedItem();

        roomFilter = (chosen == null || ALL_TYPES.equals(chosen)) ? "" : chosen.toString();

        refresh();
    }

    // Fills the combo with every room type, keeping the current choice
    private void reloadRooms()
    {
        String keep = (roomFilter.length() == 0) ? ALL_TYPES : roomFilter;

        rebuilding = true;
        roomBox.removeAllItems();
        roomBox.addItem(ALL_TYPES);

        for (String type : hotel().getRoomTypes())
        {
            roomBox.addItem(type);
        }

        roomBox.setSelectedItem(keep);

        if (roomBox.getSelectedItem() == null)
        {
            roomBox.setSelectedItem(ALL_TYPES);
        }
        rebuilding = false;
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

        reloadRooms();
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
