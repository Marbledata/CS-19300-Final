# AI-Powered Group Project Coordinator

A Java desktop application that helps student project managers organize team projects, identify risks, and receive AI-generated recommendations.

## Project Goal

The goal is to help student teams manage assignments, deadlines, blockers, and workloads in one place. Unlike a basic task tracker, the application detects project risks and uses AI to explain those risks and recommend practical next actions. The project manager remains responsible for approving all recommendations.

## Video Link

https://youtu.be/caQwDoD9aTk

## MVP Scope

Version 1.0 will allow users to:

- Create projects and add team members
- split the work between members based on their strengths


## Future Plans

Possible Version 2.0 features include:

- Generate meeting agendas from current project risks
- Extract action items and decisions from meeting notes
- Send deadline and blocker notifications
- Suggest workload rebalancing between team members
- Display project-health trends over time
- Export project reports as PDF files
- Integrate with calendars and other project-management tools

## Tech Stack

- **Language:** Java 21, or the Java version required by the course
- **User interface:** Java Swing
- **Build and dependency management:** Maven
- **Data storage:** Local JSON files
- **JSON processing:** Jackson
- **External requests:** Java `HttpClient`
- **AI service:** Google's Gemini API (`gemini-3.1-flash-lite`) over HTTPS
- **Testing:** JUnit 5 and Mockito
- **Version control:** Git and GitHub

See [docs/Tech-Stack.md](docs/Tech-Stack.md) for more detail.

## Run the application

Requirements: Java 21 and Maven.

1. Create a Gemini API key in [Google AI Studio](https://aistudio.google.com/apikey).
2. Either paste the key into the masked **Gemini API key** field in the app, or set `GEMINI_API_KEY` in the terminal where you will run it.
3. From the repository root, run `mvn compile exec:java`.

PowerShell:

```powershell
$env:GEMINI_API_KEY = "your-api-key"
mvn compile exec:java
```

macOS/Linux:

```sh
export GEMINI_API_KEY="your-api-key"
mvn compile exec:java
```

The app sends the entered team-member profiles and assignment to Google's
`gemini-3.1-flash-lite` model when **Split task** is clicked. Use only
information you are comfortable sending to the Gemini API. Never commit your
API key; the repository's `.gitignore` already excludes local `.env` files.
The in-app password field masks the key and keeps it in memory only; it is not
saved to disk. Setting `GEMINI_API_KEY` lets you avoid re-entering the key each
time the app starts.

## Project Structure

```text
ai-project-coordinator/
├── README.md
├── .gitignore
├── docs/
│   ├── Eisenhower-Matrix.md
│   ├── System-Diagram.md
│   └── Tech-Stack.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       ├── java/
│       └── resources/
└── data/
    └── sample/
```

- `docs/` contains planning and design documents.
- `src/main/java/` will contain application code.
- `src/main/resources/` will contain application resources and configuration templates.
- `src/test/java/` will contain automated tests.
- `data/sample/` will contain non-sensitive demonstration data.
- Local user data and API keys will not be committed.

## Planned Git Milestones

1. Initialize the application and project structure
2. Implement project and team-member management
3. Implement task creation and progress tracking
4. Add task dependencies and project milestones
5. Create the project-management dashboard
6. Implement structured team progress updates
7. Build the rule-based project risk detector
8. Integrate the AI project-management coach
9. Finalize testing, error handling, and documentation

## Design Documents

- [Eisenhower Matrix](docs/Eisenhower-Matrix.md)
- [System Diagram](docs/System-Diagram.md)
- [Tech Stack](docs/Tech-Stack.md)

## Security

The AI API key can be entered in the app or provided through `GEMINI_API_KEY`; it must never be stored in the repository. Only project information required for a requested AI analysis will be sent to the external service.
