# FolderLens

A read-only disk usage report. Choose a local folder to see its ten largest files and the total space used by each extension. Hidden files are included. The scanner skips symbolic links and counts unreadable entries. File contents stay on your computer.

The desktop interface scans in a background thread. For a text report, run `java FolderLens "."` from the compiled directory, or pass a quoted path. The report measures logical sizes, so separate hard links can count twice. Scan a small folder first. The program never deletes or moves files.

## Run with Java 17+

On Windows, double-click `Run-Windows.bat` with a JDK on PATH. In IntelliJ IDEA, open this folder, select a JDK and run `FolderLens.java`. Alternatively, open a terminal in the project folder and run these commands.

```sh
javac -encoding UTF-8 FolderLens.java
java FolderLens
```

## Reproduce the tests

```sh
javac -encoding UTF-8 FolderLens.java FolderLensTest.java
java FolderLensTest
```

Uses only the Java standard library. No accounts, network services or API keys are needed.
