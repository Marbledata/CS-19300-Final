# Task splitter starter

Open the folder containing `pom.xml` in VS Code. The four Java files are empty class shells, ready for you to implement. The original README and design documents describe the earlier proposal.

## One trip through the app

A group enters names (one per line) and an assignment in the window. Clicking **Split task** sends both inputs to the planner client. The client asks the AI for smaller tasks, each paired with a member, and returns a list. The window displays that list. One member may own multiple tasks. Each entered member should receive at least one.

For example, enter **Maya** and **Jordan** with the assignment **Prepare a five-minute presentation on campus transit**. A possible result is “Maya — Compare two transit options” and “Jordan — Turn the comparison into slides.” Both people have work, and every name in the result came from the input.

## Files and imports

Paths below start at `src/main/java/coordinator/`. Java import statements go after the package declaration. Add each import when you first use its type.

### `App.java` opens the window

```java
import coordinator.ui.PlannerWindow;
import javax.swing.SwingUtilities;
```

The future `main` method starts the window on Swing's event thread using `SwingUtilities.invokeLater`.

### `ui/PlannerWindow.java` collects the inputs and displays the result

```java
import coordinator.api.TaskPlannerClient;
import coordinator.model.AssignedTask;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
```

Text areas can hold the names, assignment, and read-only results. Use panels and layouts to arrange them. A `SwingWorker` lets the API call run in the background while the window stays responsive. When retrieving the result from a finished worker, `get()` can throw `ExecutionException` or `InterruptedException`. The latter is in `java.lang` and needs no import.

### `api/TaskPlannerClient.java` talks to the AI service

```java
import coordinator.model.AssignedTask;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
```

Use `HttpClient` to send the request and `Duration` to bound the wait. Jackson's `ObjectMapper` writes JSON and reads the response as a `JsonNode` tree. The endpoint, authentication header, and response format depend on the AI provider you choose. Read its key from an environment variable when you implement the call.

The client hands back a `List<AssignedTask>`. Before displaying it, check that descriptions are nonblank, owners match the entered names, and everyone received work. If the service fails or the response is incomplete, show a message in the window and keep the inputs available to retry.

### `model/AssignedTask.java` represents one result

One assigned task needs two pieces of data, the member's name and the subtask description. Both can be `String` values. This file needs no imports.

## Dependencies

The build targets Java 21. Swing, the HTTP client, and collections come with the JDK. Maven obtains Jackson through the dependency in `pom.xml`. An import lets Java refer to a type by its short name. The Maven dependency makes the external library available to compile against.

## First checkpoint

Build the window first and display a sample assignment for two names. That gives you a way to check the button and the display before connecting an AI account. Once the client is wired in, try the same inputs and check the actual owners and tasks.
