
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;


// ── CONCEPT: Proper OOP ──────────────────────────────────────────────────────
// No more "static everything". tasks and scanner are INSTANCE variables.
// main() just creates one instance and calls run() — the app lives in the object.

public class ToDoApp {

    private final ArrayList<Task> tasks   = new ArrayList<>();
    private final Scanner         scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new ToDoApp().run();
    }

    private void run() {
        System.out.println("=== To-Do List ===");
        while (true) {
            printMenu();
            try {
                int choice = readInt();
                switch (choice) {
                    case 1  -> addTask();
                    case 2  -> viewList();
                    case 3  -> markTask();
                    case 4  -> deleteTask();
                    case 5  -> editTask();
                    case 6  -> filterByPriority();
                    case 7  -> sortByDueDate();
                    case 8  -> save();
                    case 9  -> load();
                    case 10 -> { System.out.println("Goodbye."); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Please enter a number.");
                scanner.nextLine();
            } catch (TaskNotFoundException e) {
                // ── CONCEPT: Custom Exception ─────────────────────────────────
                // We catch OUR exception specifically, not bare Exception.
                // The message is meaningful — no more "An error occurred!"
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            }
        }
    }

    // ── CONCEPT: DRY Helper Methods ──────────────────────────────────────────
    // readInt(), getValidIndex(), promptNonEmpty() are used in multiple places.
    // Before: the same pattern was copy-pasted into Marked(), Delete(), etc.
    // Now: one method, called everywhere. Fix it once, fixed everywhere.

    private int readInt() {
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private String promptNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) return input;
            System.out.println("Cannot be empty.");
        }
    }

    // ── CONCEPT: Guard Clause ─────────────────────────────────────────────────
    // Instead of wrapping the whole method in an if-else, we exit EARLY on failure.
    // The "happy path" code is flat, not nested.
    private int getValidIndex(String prompt) throws TaskNotFoundException {
        System.out.print(prompt);
        int index = readInt();
        if (index < 0 || index >= tasks.size()) {
            throw new TaskNotFoundException(index); // ← custom exception thrown here
        }
        return index;
    }


    // ─────────────────────────────────────────────────────────────────────────

    private void printMenu() {
        System.out.println("""
                
                1. Add Task       6. Filter by Priority
                2. View List      7. Sort by Due Date
                3. Mark Done      8. Save
                4. Delete         9. Load
                5. Edit Task      10. Exit
                """);
        System.out.print("Choice: ");
    }

    private void addTask() {
        String description = promptNonEmpty("Task description: ");

        String dueDate = promptDueDate();

        Priority priority = promptPriority();

        tasks.add(new Task(description, dueDate, priority));
        System.out.println("Task added!");
    }

    private String promptDueDate() {
        while (true) {
            System.out.print("Due date (YYYY-MM-DD): ");
            String input = scanner.nextLine().trim();
            if (input.matches("\\d{4}-\\d{2}-\\d{2}")) {
                try {
                    LocalDate.parse(input);
                    return input;
                } catch (DateTimeParseException e) {
                    System.out.println("That date doesn't exist. Try again.");
                }
            } else {
                System.out.println("Use the format YYYY-MM-DD.");
            }
        }
    }

    private Priority promptPriority() {
        while (true) {
            System.out.print("Priority (LOW / MEDIUM / HIGH): ");
            // ── CONCEPT: Enum.fromString() ────────────────────────────────────
            // We use the safe converter we defined in the enum.
            // No more: priority.equals("LOW") || priority.equals("MEDIUM") ...
            Priority p = Priority.fromString(scanner.nextLine().trim());
            if (p != null) return p;
            System.out.println("Invalid priority.");
        }
    }

    private void viewList() {
        if (tasks.isEmpty()) { System.out.println("No tasks."); return; }

        for (int i = 0; i < tasks.size(); i++) {
            System.out.println(i + ": " + tasks.get(i));
        }
    }

    private void markTask() throws TaskNotFoundException {
        if (tasks.isEmpty()) { System.out.println("No tasks."); return; }
        viewList();
        int index = getValidIndex("Index to mark: ");
        tasks.get(index).setMarked(true);
        System.out.println("Marked as done!");
    }

    private void deleteTask() throws TaskNotFoundException {
        if (tasks.isEmpty()) { System.out.println("No tasks."); return; }
        viewList();
        int index = getValidIndex("Index to delete: ");
        String removed = tasks.get(index).getDescription();
        tasks.remove(index);
        System.out.println("Deleted: " + removed);
    }

    // ── NEW: Edit Task ────────────────────────────────────────────────────────
    private void editTask() throws TaskNotFoundException {
        if (tasks.isEmpty()) { System.out.println("No tasks."); return; }
        viewList();
        int index = getValidIndex("Index to edit: ");
        Task t = tasks.get(index);

        System.out.println("Edit: 1. Description  2. Due Date  3. Priority");
        System.out.print("Choice: ");
        int choice = readInt();

        switch (choice) {
            case 1 -> t.setDescription(promptNonEmpty("New description: "));
            case 2 -> t.setDueDate(promptDueDate());
            case 3 -> t.setPriority(promptPriority());
            default -> System.out.println("Invalid choice.");
        }
        System.out.println("Task updated!");
    }

    // ── CONCEPT: Collections — stream().filter() ──────────────────────────────
    // Instead of a manual for-loop with an if-check inside,
    // stream().filter() reads like plain English:
    // "give me all tasks where priority equals what the user chose."
    private void filterByPriority() {
        Priority filter = promptPriority();

        List<Task> filtered = tasks.stream()
                .filter(t -> t.getPriority() == filter)
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            System.out.println("No " + filter + " priority tasks.");
            return;
        }
        filtered.forEach(System.out::println);
    }

    // ── CONCEPT: Collections — sort() with Comparator ────────────────────────
    // Comparator.comparing() takes a method reference (Task::getDueDate)
    // and builds a sort rule from it. No manual loop needed.
    private void sortByDueDate() {
        if (tasks.isEmpty()) { System.out.println("No tasks."); return; }

        tasks.sort(Comparator.comparing(Task::getDueDate));
        System.out.println("Sorted by due date:");
        viewList();
    }

    private void save() throws IOException {
        String fileName = promptNonEmpty("File name to save: ");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Task t : tasks) {
                writer.write(t.getDescription() + "," +
                             t.getDueDate()     + "," +
                             t.getPriority()    + "," +
                             t.isMarked());
                writer.newLine();
            }
        }
        System.out.println("Saved to " + fileName);
    }

    private void load() throws IOException {
        String fileName = promptNonEmpty("File name to load: ");
        File file = new File(fileName);
        if (!file.exists()) { System.out.println("File not found."); return; }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            tasks.clear();
            String line;
            while ((line = reader.readLine()) != null) {
                // split into exactly 4 parts — fixes the comma-in-description bug
                String[] parts = line.split(",", 4);
                if (parts.length < 4) continue; // skip malformed lines, don't crash

                String   description = parts[0];
                String   dueDate     = parts[1];
                Priority priority    = Priority.fromString(parts[2]);
                boolean  marked      = Boolean.parseBoolean(parts[3]);

                if (priority == null) continue; // skip corrupted lines

                Task t = new Task(description, dueDate, priority);
                t.setMarked(marked);
                tasks.add(t);
            }
        }
        System.out.println("Loaded " + tasks.size() + " tasks.");
    }
}