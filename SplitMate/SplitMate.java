import java.nio.file.*;
import java.math.BigDecimal;
import java.util.*;
import java.io.IOException;

/** One line per person. Enter the total each roommate has already paid. */
public class SplitMate {
    record Payment(String from, String to, long poisha) {
        public String toString() { return from+" pays "+to+"  BDT "+money(poisha); }
    }
    static String money(long n) { return BigDecimal.valueOf(n, 2).toPlainString(); }
    static long parse(String s) {
        if (!s.matches("[0-9]{1,9}(\\.[0-9]{1,2})?"))
            throw new IllegalArgumentException("Use 0 to 999999999.99, with up to two decimal places.");
        return new BigDecimal(s).movePointRight(2).longValueExact();
    }
    static List<Payment> settle(List<String> names, long[] paid) {
        int n=names.size();
        if (n<2 || n>100 || n!=paid.length)
            throw new IllegalArgumentException("Enter 2 to 100 people and one amount per person.");
        long total=0;
        Set<String> used = new HashSet<>();
        for (int i=0; i<n; i++) {
            String name = names.get(i);
            if (name.isBlank() || !used.add(name.strip().toLowerCase(Locale.ROOT)) ||
                name.length()>60 || name.chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("Use short, distinct names.");
            if (paid[i]<0 || paid[i]>99999999999L) throw new IllegalArgumentException("Invalid amount.");
            total+=paid[i];
        }
        long[] balance=new long[n];
        for (int i=0; i<n; i++) {
            // Assign indivisible poisha in input order. Shares differ by at most one poisha.
            long share=total/n + (i<total%n ? 1 : 0);
            balance[i]=paid[i]-share;
        }
        List<Payment> result=new ArrayList<>();
        for (int i=0; i<n; i++) {
            for (int j=0; j<n && balance[i]<0; j++) {
                if (balance[j]<=0) continue;
                long amount=Math.min(-balance[i],balance[j]);
                result.add(new Payment(names.get(i),names.get(j),amount));
                balance[i]+=amount;
                balance[j]-=amount;
            }
        }
        return result;
    }
    static String input(Scanner in,String label) {
        System.out.print(label+" > ");
        if (!in.hasNextLine()) throw new NoSuchElementException();
        return in.nextLine().strip();
    }
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.println("SPLITMATE  |  Equal shares, in BDT");
        try {
            for (;;) {
                try {
                    String line=input(in,"Number of people (2-100, 0 to quit)");
                    if (line.equals("0")) return;
                    if (!line.matches("[0-9]{1,3}") || Integer.parseInt(line)<2 || Integer.parseInt(line)>100)
                        throw new IllegalArgumentException("Choose 2 to 100.");
                    int n=Integer.parseInt(line);
                    List<String> names=new ArrayList<>();
                    long[] paid=new long[n];
                    for (int i=0; i<n; i++) {
                        String name=input(in,"Person "+(i+1)+" name");
                        names.add(name);
                        for (;;) {
                            try { paid[i]=parse(input(in,"Already paid by "+name)); break; }
                            catch (IllegalArgumentException ex) { System.out.println(ex.getMessage()); }
                        }
                    }
                    List<Payment> payments=settle(names,paid);
                    long total=Arrays.stream(paid).sum();
                    List<String> summary=new ArrayList<>();
                    summary.add("Shared bill | BDT "+money(total));
                    for (int i=0;i<n;i++) summary.add(names.get(i)+"  paid "+money(paid[i])+
                        "  share "+money(total/n+(i<total%n?1:0)));
                    summary.add("");
                    if (payments.isEmpty()) summary.add("Everyone is settled.");
                    for (Payment p:payments) summary.add(p.toString());
                    summary.forEach(System.out::println);
                    if (input(in,"Save a local text receipt? (y/n)").equalsIgnoreCase("y")) {
                        Path file=Path.of("split-"+System.currentTimeMillis()+".txt");
                        Files.write(file,summary,StandardOpenOption.CREATE_NEW);
                        System.out.println("Saved "+file.toAbsolutePath());
                    }
                } catch (IllegalArgumentException | IOException ex) { System.out.println(ex.getMessage()); }
            }
        } catch (NoSuchElementException ignored) { /* end of input */ }
    }
}
