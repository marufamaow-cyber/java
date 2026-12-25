import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

public class TicketBookTest {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Unexpected result");
    }
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("test-book");
        Path path=dir.resolve("tickets.tsv"), out=dir.resolve("test.csv");
        LocalDate yesterday=LocalDate.now().minusDays(1);
        TicketBook book = new TicketBook(path);
        Ticket a=book.save(0,"Mira","Fix, \"screen\"",yesterday,"Urgent","Open");
        Ticket b=book.save(0,"রিমা","Backup",LocalDate.now(),"Normal","In progress");
        book=new TicketBook(path);
        check(book.search("miRA","Overdue").equals(List.of(a)));
        check(book.search("রিমা","All").equals(List.of(b)));
        check(book.search("","In progress").size()==1);
        book.export(out,book.search("","Open"));
        check(Files.readAllLines(out).size()==2 && Files.readString(out).contains("\"Fix, \"\"screen\"\"\""));
        try { book.export(out,List.of()); throw new AssertionError(); } catch (FileAlreadyExistsException ok) {}
        book.save(a.id(),a.customer(),a.request(),yesterday,a.priority(),"Done");
        book=new TicketBook(path);
        check(book.search("","Overdue").isEmpty() && book.search("","Done").size()==1);
        try { book.save(0," ","Fix",yesterday,"Normal","Open"); throw new AssertionError(); }
        catch (IllegalArgumentException ok) {}
        check(book.search("","All").size()==2);
        Files.writeString(path,"corrupt row");
        try { new TicketBook(path); throw new AssertionError(); } catch (IOException ok) {}
        Files.delete(path); Files.delete(out); Files.delete(dir);
        System.out.println("TaskDesk checks passed");
    }
}
