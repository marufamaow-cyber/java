import java.util.*;

public class SplitMateTest {
    public static void main(String[] args) {
        Random random=new Random(42);
        for (int run=0;run<1000;run++) {
            int n=2+random.nextInt(12);
            List<String> names=new ArrayList<>();
            long[] paid=new long[n];
            for (int i=0;i<n;i++) { names.add("P"+i); paid[i]=random.nextInt(1000000); }
            long total=Arrays.stream(paid).sum();
            for (var p: SplitMate.settle(names,paid)) {
                if (p.poisha()<=0) throw new AssertionError();
                paid[names.indexOf(p.from())]+=p.poisha();
                paid[names.indexOf(p.to())]-=p.poisha();
            }
            for (int i=0;i<n;i++) if (paid[i]!=total/n+(i<total%n?1:0)) throw new AssertionError();
        }
        if (SplitMate.parse("0.09")!=9) throw new AssertionError();
        try { SplitMate.parse("10.001"); throw new AssertionError(); } catch (IllegalArgumentException ok) {}
        try { SplitMate.settle(List.of("Sam","sam"), new long[]{1,2}); throw new AssertionError(); }
        catch (IllegalArgumentException ok) {}
        System.out.println("SplitMate passed 1,000 settlement scenarios and input checks.");
    }
}
