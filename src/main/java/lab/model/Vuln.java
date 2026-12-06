package lab.model;

import java.util.List;

/** Một hàng trong ma trận lỗ hổng. states: "bad" (còn lỗi), "part" (fix một phần), "ok" (đã fix) cho Level 1..5. */
public final class Vuln {

    private final String name;
    private final List<String> states;

    public Vuln(String name, String... states) {
        this.name = name;
        this.states = List.of(states);
    }

    public String getName() {
        return name;
    }

    public List<String> getStates() {
        return states;
    }
}
