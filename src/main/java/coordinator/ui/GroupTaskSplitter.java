package coordinator.ui;

import coordinator.api.TaskPlannerClient;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Provides a GUI for splitting an assignment across team members.
 */
public class GroupTaskSplitter extends JFrame {
    // Team profiles use one line each: a name, followed by a hyphen and a strengths summary.
    private final JTextArea memberProfilesArea = new JTextArea();
    private final JTextArea assignmentArea = new JTextArea();
    private final JTextArea resultsArea = new JTextArea();
    private final JPasswordField apiKeyField = new JPasswordField();
    private final JButton splitButton = new JButton("Split task");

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
        apiKeyField.setToolTipText("Masked and kept in this app's memory only; it is not saved to disk.");

        // Put the assignment and team member profiles side by side.
        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        inputPanel.add(createLabeledArea(
                "Team members (one per line: name - one-sentence strengths)", memberProfilesArea));
        inputPanel.add(createLabeledArea("Assignment", assignmentArea));

        JPanel apiKeyPanel = new JPanel(new BorderLayout(0, 6));
        apiKeyPanel.add(new JLabel("Gemini API key (optional if GEMINI_API_KEY is set)"), BorderLayout.NORTH);
        apiKeyPanel.add(apiKeyField, BorderLayout.CENTER);

        JPanel inputSection = new JPanel(new BorderLayout(0, 12));
        inputSection.add(apiKeyPanel, BorderLayout.NORTH);
        inputSection.add(inputPanel, BorderLayout.CENTER);

        splitButton.addActionListener(event -> splitAssignment());

        JPanel resultPanel = createLabeledArea("Results", resultsArea);
        JPanel resultSection = new JPanel(new BorderLayout(0, 12));
        resultSection.add(resultPanel, BorderLayout.CENTER);
        resultSection.add(splitButton, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(inputSection, BorderLayout.NORTH);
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

    /** Sends the entered profiles and assignment to Gemini without blocking the UI. */
    private void splitAssignment() {
        String memberProfiles = memberProfilesArea.getText().trim();
        String assignment = assignmentArea.getText();
        char[] keyCharacters = apiKeyField.getPassword();
        String enteredApiKey = new String(keyCharacters).trim();
        Arrays.fill(keyCharacters, '\0');

        if (memberProfiles.isBlank() || assignment.isBlank()) {
            resultsArea.setText("Enter at least one team member and an assignment.");
            return;
        }
        if (enteredApiKey.isEmpty() && (System.getenv("GEMINI_API_KEY") == null
                || System.getenv("GEMINI_API_KEY").isBlank())) {
            resultsArea.setText("Enter a Gemini API key above or set the GEMINI_API_KEY environment variable.");
            return;
        }

        splitButton.setEnabled(false);
        resultsArea.setText("Contacting Gemini...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                TaskPlannerClient client = enteredApiKey.isEmpty()
                        ? new TaskPlannerClient()
                        : new TaskPlannerClient(enteredApiKey);
                return client.splitAssignment(memberProfiles, assignment);
            }

            @Override
            protected void done() {
                try {
                    resultsArea.setText(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    resultsArea.setText("The Gemini request was interrupted.");
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    String message = cause == null || cause.getMessage() == null
                            ? "Unknown error."
                            : cause.getMessage();
                    resultsArea.setText("Gemini request failed: " + message);
                } finally {
                    splitButton.setEnabled(true);
                }
            }
        }.execute();
    }

    public static void main(String[] args) {
        // Swing components should be created and shown on Swing's event-dispatch thread.
        SwingUtilities.invokeLater(() -> new GroupTaskSplitter().setVisible(true));
    }
}
