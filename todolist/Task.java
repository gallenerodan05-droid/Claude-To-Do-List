// ── CONCEPT: Proper OOP ──────────────────────────────────────────────────────
// Task now uses the Priority ENUM instead of a raw String.
// Private fields, public getters/setters — encapsulation.

public class Task {
    private String description;
    private String dueDate;
    private Priority priority;   // ← Enum, not String
    private boolean marked;

    public Task(String description, String dueDate, Priority priority) {
        this.description = description;
        this.dueDate     = dueDate;
        this.priority    = priority;
        this.marked      = false;
    }

    // Getters
    public String   getDescription() { return description; }
    public String   getDueDate()     { return dueDate; }
    public Priority getPriority()    { return priority; }
    public boolean  isMarked()       { return marked; }

    // Setters
    public void setDescription(String description) { this.description = description; }
    public void setDueDate(String dueDate)         { this.dueDate = dueDate; }
    public void setPriority(Priority priority)     { this.priority = priority; }
    public void setMarked(boolean marked)          { this.marked = marked; }

    @Override
    public String toString() {
        String status = marked ? "[DONE]" : "[    ]";
        return status + " " + description + " | " + dueDate + " | " + priority;
    }
}