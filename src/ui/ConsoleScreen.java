package ui;

import java.util.ArrayList;
import java.util.List;

public class ConsoleScreen {
    private final List<String> sections;

    public ConsoleScreen() {
        this.sections = new ArrayList<>();
    }

    public void addSection(String content) {
        sections.add(content);
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sections.size(); i++) {
            sb.append(sections.get(i));
            if (i < sections.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
