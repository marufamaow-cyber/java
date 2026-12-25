import java.nio.file.*;

public class FolderLensTest {
    public static void main(String[] args) throws Exception {
        Path root=Files.createTempDirectory("lens");
        Path sub=Files.createDirectory(root.resolve("nested"));
        if (FolderLens.scan(root).count!=0) throw new AssertionError();
        for (int n=1;n<=12;n++) Files.write(sub.resolve(n+".TxT"),new byte[n]);
        Files.write(root.resolve("big.bin"),new byte[2048]);
        FolderLens result=FolderLens.scan(root);
        String report=result.report(root);
        if (result.count!=13 || result.bytes!=2126 || !report.contains("2.00 KiB") ||
            !report.contains("78.00 B  .txt") || report.indexOf("big.bin")>report.indexOf("12.TxT") ||
            report.contains("nested"+java.io.File.separator+"1.TxT")) throw new AssertionError(report);
        for (int n=1;n<=12;n++) Files.delete(sub.resolve(n+".TxT"));
        Files.delete(root.resolve("big.bin")); Files.delete(sub); Files.delete(root);
        System.out.println("FolderLens checks passed");
    }
}
