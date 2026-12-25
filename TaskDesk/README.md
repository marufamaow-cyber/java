# TaskDesk

A Java Swing desktop application for someone who handles customer requests. Keep a queue of work, filter it by status and see overdue requests. Each request keeps the same ticket number as it moves from Open to In progress to Done.

## Run

Use a desktop JDK 17 or newer. On Windows, double-click `Run-Windows.bat`. From a terminal in this directory, compile and launch with these commands.

```sh
javac -encoding UTF-8 TaskDesk.java TicketBook.java
java TaskDesk
```

In IntelliJ IDEA, open this folder, choose a JDK and run the main method in `TaskDesk.java`. Keep the working directory consistent across launches.

## Try a service request

1. Click **New request** and enter a fictional customer and a short task, such as replacing a keyboard.
2. Set the due date to yesterday in YYYY-MM-DD format. Choose **High** and save.
3. Select **Overdue**. Select the ticket, click **Edit selected**, and set its status to **In progress**.
4. Search for the customer and select **Mark done**. The ticket disappears from the overdue view. Use **Done** to find it again.
5. **Export view** writes the filtered records as a new CSV file. Pick an unused filename.

## Files and tests

`TicketBook.java` handles validation, status filtering and UTF-8 storage. `TaskDesk.java` handles the desktop view. The working directory contains `tickets.tsv` once you save a request. Back it up locally. Records are plain text, so use one copy at a time and keep client data out of public repos.

```sh
javac -encoding UTF-8 TicketBook.java TicketBookTest.java
java TicketBookTest
```

The test exercises the data model without a desktop. It covers save and reopen, Bangla text, due dates, filtering, CSV quoting, input validation and file errors.
