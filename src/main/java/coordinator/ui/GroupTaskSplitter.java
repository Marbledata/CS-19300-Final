package coordinator.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Arrays;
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

import coordinator.api.TaskPlannerClient;
/* This is the builder for my Systems UI, it uses Jframe to build the GUI */

public class GroupTaskSplitter extends JFrame {

    private final JTextArea memberProfilesArea = new JTextArea();
    private final JTextArea assignmentArea = new JTextArea();
    private final JTextArea resultsArea = new JTextArea();
    // uses a password field because API keys need to be kept safe.
    private final JPasswordField apiKeyField = new JPasswordField();
    private final JButton splitButton = new JButton("Split task");

    public GroupTaskSplitter() {
        super("Group Task Splitter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        // setting up the basic rules for the gui
        memberProfilesArea.setLineWrap(true);
        memberProfilesArea.setWrapStyleWord(true);
        assignmentArea.setLineWrap(true);
        assignmentArea.setWrapStyleWord(true);
        resultsArea.setEditable(false);
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        //apiKeyField.setToolTipText("Masked and kept in this app's memory only; it is not saved to disk.");
        // the section for inputing the peoples names and their specialties
        JPanel inputPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        inputPanel.add(createLabeledArea(
                "Team members (one per line: name - one-sentence strengths)", memberProfilesArea));
        // section for placing your assignment
        inputPanel.add(createLabeledArea("Assignment", assignmentArea));
        // section for adding your gemini API key
        JPanel apiKeyPanel = new JPanel(new BorderLayout(0, 6));
        apiKeyPanel.add(new JLabel("Gemini API key (optional if GEMINI_API_KEY is set)"), BorderLayout.NORTH);
        apiKeyPanel.add(apiKeyField, BorderLayout.CENTER);

        JPanel inputSection = new JPanel(new BorderLayout(0, 12));
        inputSection.add(apiKeyPanel, BorderLayout.NORTH);
        inputSection.add(inputPanel, BorderLayout.CENTER);
            // the part that actually listens and reads clicking the split assignment button.
        splitButton.addActionListener(event -> splitAssignment());
            // creates the results display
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


    private JPanel createLabeledArea(String label, JTextArea textArea) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.add(new JLabel(label), BorderLayout.NORTH);
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        return panel;
    }
    // This method is how you actually split the assignment, not just set things up
    private void splitAssignment() {
        String memberProfiles = memberProfilesArea.getText().trim();
        String assignment = assignmentArea.getText();
        char[] keyCharacters = apiKeyField.getPassword();
        String enteredApiKey = new String(keyCharacters).trim();
        Arrays.fill(keyCharacters, '\0');
        // for if you leave the boxes blank
        if (memberProfiles.isBlank() || assignment.isBlank()) {
            resultsArea.setText("Enter at least one team member and an assignment.");
            return;
        }
        // for if you cant get a response from gemini, something got screwed up somewhere.
        if (enteredApiKey.isEmpty() && (System.getenv("GEMINI_API_KEY") == null
                || System.getenv("GEMINI_API_KEY").isBlank())) {
            resultsArea.setText("Enter a Gemini API key above or set the GEMINI_API_KEY environment variable.");
            return;
        }
        // turns off the button and tells you its contacting the API
        splitButton.setEnabled(false);
        resultsArea.setText("Contacting Gemini...");
        // uses worker logic to actually write to the results section.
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
                // writes gemini's response to the results box
                try {
                    resultsArea.setText(get());
                // if your connection gets screwed up or destroyed
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    resultsArea.setText("The Gemini request was interrupted.");
                // the general exception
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

        SwingUtilities.invokeLater(() -> new GroupTaskSplitter().setVisible(true));
    }
}
