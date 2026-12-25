import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

record Ticket(int id, String customer, String request, LocalDate due, String priority, String status) {
    Ticket {
        customer = clean(customer, 80);
        request = clean(request, 180);
        if (id <= 0 || due == null || !TicketBook.STATES.contains(status) ||
                !TicketBook.PRIORITIES.contains(priority)) {
            throw new IllegalArgumentException("Check the ID, date, priority and status.");
        }
    }

    private static String clean(String value, int max) {
        if (value == null || value.isBlank() || value.length() > max ||
                value.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Enter a customer (1-80 characters) and request (1-180) on one line.");
        }
        return value.strip();
    }

    boolean overdue(LocalDate today) {
        return !status.equals("Done") && due.isBefore(today);
    }

    String row() {
        return String.join("\t", Integer.toString(id), customer, request, due.toString(), priority, status);
    }
}

final class TicketBook {
    static final List<String> STATES = List.of("Open", "In progress", "Done");
    static final List<String> PRIORITIES = List.of("Normal", "High", "Urgent");
    private final Path file;
    private List<Ticket> tickets = new ArrayList<>();

    TicketBook(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        if (Files.notExists(this.file)) return;
        Set<Integer> ids = new HashSet<>();
        for (String line : Files.readAllLines(this.file)) {
            String[] f = line.split("\t", -1);
            try {
                if (f.length != 6) throw new IllegalArgumentException();
                Ticket t = new Ticket(Integer.parseInt(f[0]), f[1], f[2], LocalDate.parse(f[3]), f[4], f[5]);
                if (!ids.add(t.id())) throw new IllegalArgumentException();
                tickets.add(t);
            } catch (RuntimeException e) {
                throw new IOException("Invalid ticket on line " + (tickets.size()+1) + ". Check " + this.file, e);
            }
        }
    }

    // Only replace the live list once the file is safely written.
    private void commit(List<Ticket> next) throws IOException {
        Path tmp = Files.createTempFile(file.getParent(), "tickets-", ".tmp");
        try {
            Files.write(tmp, next.stream().map(Ticket::row).toList(), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            tickets = next;
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    Ticket save(int id, String customer, String request, LocalDate due, String priority, String status) throws IOException {
        List<Ticket> next = new ArrayList<>(tickets);
        int newId = id == 0 ? Math.addExact(tickets.stream().mapToInt(Ticket::id).max().orElse(0),1) : id;
        Ticket item = new Ticket(newId, customer, request, due, priority, status);
        if (id == 0) next.add(item);
        else {
            int index = -1;
            for (int i=0; i<next.size(); i++) if (next.get(i).id()==id) index=i;
            if (index < 0) throw new IllegalArgumentException("Ticket not found.");
            next.set(index,item);
        }
        commit(next);
        return item;
    }

    List<Ticket> search(String query, String filter) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        LocalDate today = LocalDate.now();
        return tickets.stream()
            .filter(t -> filter.equals("All") || t.status().equals(filter) ||
                    (filter.equals("Overdue") && t.overdue(today)))
            .filter(t -> (t.id()+" "+t.customer()+" "+t.request()).toLowerCase(Locale.ROOT).contains(q))
            .sorted(Comparator.comparing(Ticket::due).thenComparingInt(Ticket::id)).toList();
    }

    static String cell(String s) {
        if ("=+-@".indexOf(s.charAt(0)) >= 0) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    void export(Path target, List<Ticket> visible) throws IOException {
        List<String> rows = new ArrayList<>();
        rows.add("Ticket,Customer,Request,Due,Priority,Status");
        for (Ticket t : visible) {
            rows.add(t.id()+","+cell(t.customer())+","+cell(t.request())+","+t.due()+","+t.priority()+","+t.status());
        }
        Files.write(target, rows, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
    }
}
