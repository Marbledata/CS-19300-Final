package coordinator.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Provides a GUI for splitting an assignment across team members.
 */
public class GroupTaskSplitter extends JFrame {
    // Team profiles use one line each: a name, followed by a hyphen and a strengths summary.
    private final JTextArea memberProfilesArea = new JTextArea();
    private final JTextArea assignmentArea = new JTextArea();
    private final JTextArea resultsArea = new JTextArea();

    public GroupTaskSplitter() {
        super("Group Task Splitter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        memberProfilesArea.setLineWrap(true);
        memberProfilesArea.setWrapStyleWord(true);
        assignmentArea.setLineWrap(true);
        assignmentArea.setWrapStyleWord(true);
        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);

        // Put the assignment and team member profiles side by side.
        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        inputPanel.add(createLabeledArea(
                "Team members (one per line: name - one-sentence strengths)", memberProfilesArea));
        inputPanel.add(createLabeledArea("Assignment", assignmentArea));

        JButton splitButton = new JButton("Split task");
        splitButton.addActionListener(event -> splitAssignment());

        JPanel resultPanel = createLabeledArea("Results", resultsArea);
        JPanel resultSection = new JPanel(new BorderLayout(0, 12));
        resultSection.add(resultPanel, BorderLayout.CENTER);
        resultSection.add(splitButton, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(inputPanel, BorderLayout.NORTH);
        content.add(resultSection, BorderLayout.CENTER);
        setContentPane(content);
    }

    /** Creates a panel with a heading and a scrollable text area. */
    private JPanel createLabeledArea(String label, JTextArea textArea) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        return panel;
    }

    /** Divides the assignment text into nearly equal consecutive portions. */
    private void splitAssignment() {
        List<String> names = memberProfilesArea.getText().lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .map(this::extractName)
                .filter(name -> !name.isEmpty())
                .toList();
        String assignment = assignmentArea.getText();

        if (names.isEmpty() || assignment.isBlank()) {
            resultsArea.setText("Enter at least one team member and an assignment.");
            return;
        }

        // Count Unicode code points so a split cannot cut an emoji or other surrogate pair in half.
        int characterCount = assignment.codePointCount(0, assignment.length());
        int charactersPerPerson = characterCount / names.size();
        int extraCharacters = characterCount % names.size();
        int start = 0;
        StringBuilder results = new StringBuilder();

        for (int i = 0; i < names.size(); i++) {
            // Give any leftover characters to the first few people.
            int portionSize = charactersPerPerson + (i < extraCharacters ? 1 : 0);
            int end = assignment.offsetByCodePoints(start, portionSize);

            if (i > 0) {
                results.append("\n\n");
            }
            results.append(names.get(i)).append(":\n")
                    .append(assignment, start, end);
            start = end;
        }

        resultsArea.setText(results.toString());
    }

    /** Uses the part before " - " as the person's name; a line without it is treated as a name. */
    private String extractName(String profile) {
        int separator = profile.indexOf(" - ");
        return separator < 0 ? profile : profile.substring(0, separator).trim();
    }

    public static void main(String[] args) {
        // Swing components should be created and shown on Swing's event-dispatch thread.
        SwingUtilities.invokeLater(() -> new GroupTaskSplitter().setVisible(true));
    }
}
