// ── CONCEPT: Custom Exceptions ───────────────────────────────────────────────
// Instead of catching bare Exception (which hides what actually went wrong),
// we define our OWN exception types that describe the problem clearly.
// When you read "throws TaskNotFoundException" in a method signature, you
// immediately know what can go wrong — no guessing.

public class TaskNotFoundException extends Exception {
    public TaskNotFoundException(int index) {
        super("No task found at index " + index + ".");
    }// this is basically better because it is custom exception. It's cooler so yeah.
}