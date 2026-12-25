import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TaskDesk {
    private final TicketBook book;
    private final JFrame frame = new JFrame("TaskDesk  |  Service requests");
    private final JTextField search = new JTextField(18);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"All","Open","In progress","Done","Overdue"});
    private final JLabel count = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID","Customer","Request","Due","Priority","Status"},0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int col) { return col==0 ? Integer.class : String.class; }
    };
    private final JTable table = new JTable(model);
    private List<Ticket> visible;

    TaskDesk(TicketBook book) {
        this.book = book;
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel screen = new JPanel(new BorderLayout(0,16));
        screen.setBorder(new EmptyBorder(20,22,18,22));
        frame.setContentPane(screen);
        JPanel top = new JPanel(new BorderLayout(10,14));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(18,37,61));
        header.setBorder(new EmptyBorder(18,18,18,18));
        JLabel name = new JLabel("TaskDesk");
        name.setFont(new Font("SansSerif",Font.BOLD,26));
        name.setForeground(Color.WHITE);
        count.setForeground(new Color(255,220,158));
        header.add(name, BorderLayout.WEST);
        header.add(count, BorderLayout.EAST);
        top.add(header, BorderLayout.NORTH);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        filters.add(new JLabel("Find")); filters.add(search);
        filters.add(new JLabel("Status")); filters.add(status);
        JButton add = new JButton("+ New request");
        top.add(filters, BorderLayout.WEST); top.add(add, BorderLayout.EAST);
        screen.add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(33);
        table.setAutoCreateRowSorter(true);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(207,230,247));
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setReorderingAllowed(false);
        int[] widths = {45,130,290,110,90,115};
        for (int i=0;i<widths.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        screen.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));
        JButton edit = new JButton("Edit selected"), done = new JButton("Mark done"), export = new JButton("Export view");
        bottom.add(edit); bottom.add(done); bottom.add(export);
        screen.add(bottom,BorderLayout.SOUTH);
        add.addActionListener(e -> editTicket(null));
        edit.addActionListener(e -> { Ticket t=selected(); if (t!=null) editTicket(t); });
        done.addActionListener(e -> finish());
        export.addActionListener(e -> exportView());
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        status.addActionListener(e -> refresh());
        refresh();
        frame.setMinimumSize(new Dimension(725,395));
        frame.setSize(950,565);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void refresh() {
        visible = book.search(search.getText(), (String)status.getSelectedItem());
        model.setRowCount(0);
        int overdue = 0;
        for (Ticket t: visible) {
            if (t.overdue(LocalDate.now())) overdue++;
            model.addRow(new Object[]{t.id(), t.customer(), t.request(), t.due().toString(), t.priority(), t.status()});
        }
        count.setText(visible.size()+" shown    /    "+overdue+" overdue");
    }

    private Ticket selected() {
        int viewIndex=table.getSelectedRow();
        if (viewIndex < 0) { message("Select a row first."); return null; }
        return visible.get(table.convertRowIndexToModel(viewIndex));
    }

    private void finish() {
        Ticket t=selected();
        if (t==null) return;
        try {
            book.save(t.id(),t.customer(),t.request(),t.due(),t.priority(),"Done");
            refresh();
        } catch (IOException ex) { message(ex.getMessage()); }
    }

    private void editTicket(Ticket t) {
        JTextField customer = new JTextField(t==null ? "" : t.customer(),26);
        JTextField request = new JTextField(t==null ? "" : t.request());
        JTextField due = new JTextField((t==null ? LocalDate.now() : t.due()).toString());
        JComboBox<String> priority = new JComboBox<>(TicketBook.PRIORITIES.toArray(String[]::new));
        JComboBox<String> state = new JComboBox<>(TicketBook.STATES.toArray(String[]::new));
        if (t!=null) { priority.setSelectedItem(t.priority()); state.setSelectedItem(t.status()); }
        Object[] form = {"Customer",customer,"Request",request,"Due date (YYYY-MM-DD)",due,"Priority",priority,"Status",state};
        String title = t==null ? "New request" : "Edit #"+t.id();
        for (;;) {
            if (JOptionPane.showConfirmDialog(frame,form,title,JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            try {
                book.save(t==null?0:t.id(),customer.getText(),request.getText(),LocalDate.parse(due.getText().strip()),
                    (String)priority.getSelectedItem(),(String)state.getSelectedItem());
                search.setText(""); status.setSelectedItem("All"); refresh();
                return;
            } catch (DateTimeParseException ex) { message("Use a valid date, for example 2027-01-15."); }
            catch (IOException | IllegalArgumentException ex) { message(ex.getMessage()); }
        }
    }

    private void exportView() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("requests.csv"));
        if (chooser.showSaveDialog(frame)!=JFileChooser.APPROVE_OPTION) return;
        try {
            Path target = chooser.getSelectedFile().toPath();
            if (!target.toString().toLowerCase().endsWith(".csv")) target = Path.of(target + ".csv");
            book.export(target,visible);
            message("Saved "+visible.size()+" rows to "+target);
        } catch (FileAlreadyExistsException ex) { message("Choose a new filename to keep your old export."); }
        catch (IOException ex) { message(ex.getMessage()); }
    }

    private void message(String text) { JOptionPane.showMessageDialog(frame,text,"TaskDesk",JOptionPane.INFORMATION_MESSAGE); }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new TaskDesk(new TicketBook(Path.of("tickets.tsv")));
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,e.getMessage(),"Could not open TaskDesk",JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
