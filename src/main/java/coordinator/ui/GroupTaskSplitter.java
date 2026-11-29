package coordinator.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Provides a GUI for entering an assignment and each team member's strengths.
 */
public class GroupTaskSplitter extends JFrame {
    // The results area is reserved for output from a future AI integration.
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
        splitButton.setEnabled(false);
        splitButton.setToolTipText("AI task splitting will be available when AI integration is added.");

        // Keep the output area in the GUI for a future AI-generated response.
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

    public static void main(String[] args) {
        // Swing components should be created and shown on Swing's event-dispatch thread.
        SwingUtilities.invokeLater(() -> new GroupTaskSplitter().setVisible(true));
    }
}
