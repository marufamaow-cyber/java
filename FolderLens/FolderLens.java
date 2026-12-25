import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.util.*;
import javax.swing.*;

/** A read-only disk usage summary. No symlinks are followed. */
public class FolderLens extends SimpleFileVisitor<Path> {
    record Item(Path file, long bytes) {}
    private final Map<String,Long> types = new HashMap<>();
    private final PriorityQueue<Item> largest = new PriorityQueue<>(Comparator.comparingLong(Item::bytes));
    long count, bytes, skipped;

    static String size(long bytes) {
        double value=bytes;
        String[] units={"B","KiB","MiB","GiB","TiB","PiB","EiB"};
        int unit=0;
        for (;value>=1024 && unit<units.length-1;unit++) value/=1024;
        return String.format(Locale.ROOT, "%.2f %s",value,units[unit]);
    }
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
        if (!attrs.isRegularFile()) { skipped++; return FileVisitResult.CONTINUE; }
        count++; bytes+=attrs.size();
        String name=file.getFileName().toString();
        int dot=name.lastIndexOf('.');
        String type=dot>0 && dot<name.length()-1 ? name.substring(dot).toLowerCase(Locale.ROOT) : "(no extension)";
        types.merge(type,attrs.size(),Long::sum);
        largest.add(new Item(file,attrs.size()));
        if (largest.size()>10) largest.remove();
        return FileVisitResult.CONTINUE;
    }
    public FileVisitResult visitFileFailed(Path file, IOException ex) {
        skipped++;
        return FileVisitResult.CONTINUE;
    }
    public FileVisitResult postVisitDirectory(Path dir, IOException ex) {
        if (ex!=null) skipped++;
        return FileVisitResult.CONTINUE;
    }
    static FolderLens scan(Path root) throws IOException {
        if (!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS) || !Files.isReadable(root))
            throw new IOException("Choose a readable folder, not a link.");
        FolderLens result=new FolderLens();
        Files.walkFileTree(root,result);
        return result;
    }
    String report(Path root) {
        StringBuilder b=new StringBuilder("FOLDERLENS  |  "+root.toAbsolutePath()+"\n");
        b.append(count+" files   "+size(bytes)+"   "+skipped+" skipped\n\nLargest files\n");
        largest.stream().sorted(Comparator.comparingLong(Item::bytes).reversed().thenComparing(Item::file))
            .forEach(item -> b.append(String.format("%12s  %s%n",size(item.bytes()),root.relativize(item.file()))));
        b.append("\nSpace by file extension\n");
        types.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed()
            .thenComparing(Map.Entry::getKey))
            .forEach(e -> b.append(String.format("%12s  %s%n",size(e.getValue()),e.getKey())));
        return b.toString();
    }
    public static void main(String[] args) {
        if (args.length>0) {
            try {
                Path root=Path.of(args[0]);
                System.out.print(scan(root).report(root));
            } catch (IOException | InvalidPathException ex) { System.err.println(ex.getMessage()); System.exit(1); }
            return;
        }
        SwingUtilities.invokeLater(() -> {
            JFrame frame=new JFrame("FolderLens");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JTextArea text=new JTextArea("Choose a folder to see its ten largest files and space by type.",22,74);
            text.setEditable(false);
            text.setFont(new java.awt.Font("Monospaced",java.awt.Font.PLAIN,14));
            text.setMargin(new java.awt.Insets(15,15,15,15));
            JButton scanButton=new JButton("Choose a folder");
            scanButton.addActionListener(e -> {
                JFileChooser chooser=new JFileChooser();
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                if (chooser.showOpenDialog(frame)!=JFileChooser.APPROVE_OPTION) return;
                Path folder=chooser.getSelectedFile().toPath();
                text.setText("Scanning "+folder);
                scanButton.setEnabled(false);
                new SwingWorker<String,Void>() {
                    protected String doInBackground() throws Exception { return scan(folder).report(folder); }
                    protected void done() {
                        try { text.setText(get()); }
                        catch (Exception ex) { text.setText("Cannot read this folder. "+ex.getMessage()); }
                        finally { text.setCaretPosition(0); scanButton.setEnabled(true); }
                    }
                }.execute();
            });
            frame.add(scanButton,"North");
            frame.add(new JScrollPane(text));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
