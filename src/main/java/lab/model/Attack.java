package lab.model;

/** Một bước demo tấn công trên trang level (JavaBean cho EL). */
public final class Attack {

    private final String title;
    private final String steps;
    private final String command;   // lệnh curl, có thể null
    private final String sample;    // tên file mẫu để tải, có thể null
    private final String expected;

    public Attack(String title, String steps, String command, String sample, String expected) {
        this.title = title;
        this.steps = steps;
        this.command = command;
        this.sample = sample;
        this.expected = expected;
    }

    public String getTitle() {
        return title;
    }

    public String getSteps() {
        return steps;
    }

    public String getCommand() {
        return command;
    }

    public String getSample() {
        return sample;
    }

    public String getExpected() {
        return expected;
    }
}
