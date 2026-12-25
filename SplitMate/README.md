# SplitMate

Split a group bill equally, even when different people paid at different times. Each person enters their total contribution in BDT. At the end, choose **y** to save a local text receipt.

Try entering Mira, Rina and Sam with contributions of 900, 300 and 0. Their shares are BDT 400 each. Rina pays Mira 100 and Sam pays Mira 400. No money moves automatically.

Amounts use integer poisha. If the split leaves a remainder, the first few people in entry order each take one extra poisha. Enter 2 to 100 unique names. The test replays 1,000 groups to check that each net contribution matches the assigned share.

## Run with Java 17+

On Windows, double-click `Run-Windows.bat` with a JDK on PATH. In IntelliJ IDEA, open this folder, select a JDK and run `SplitMate.java`. Alternatively, open a terminal in the project folder and run these commands.

```sh
javac -encoding UTF-8 SplitMate.java
java SplitMate
```

## Reproduce the tests

```sh
javac -encoding UTF-8 SplitMate.java SplitMateTest.java
java SplitMateTest
```

Uses only the Java standard library. No accounts, network services or API keys are needed.
