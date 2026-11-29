# Tech Stack

## Language

- **Java** is the primary programming language.
- The project will use **Java 21** or the version required by the course.
- **Java Swing** will provide the desktop interface.

## Libraries and Tools

- **Java Swing:** Desktop user interface
- **Jackson:** Read and write JSON data
- **Java `HttpClient`:** Call the Gemini API over HTTPS
- **JUnit 5:** Unit and integration testing
- **Mockito:** Mock the AI service during tests
- **Maven:** Build and dependency management
- **Git and GitHub:** Version control and project hosting

## Data Storage

The MVP will use local JSON files rather than a full database. The files will store projects, members, tasks, dependencies, progress updates, risks, and approved recommendations. Jackson will convert between JSON and Java objects. Sample data may be committed, but personal project data will be ignored by Git.

## External Data Source

The application will use Java `HttpClient` to send team-member profiles and assignment text to Google's `gemini-3.1-flash-lite` model over HTTPS. Jackson will encode the request and process the response. The API key is read from the `GEMINI_API_KEY` environment variable.

The API key will be stored in an environment variable and will not be committed to GitHub. If the API is unavailable, the rule-based features will remain usable and the application will report the connection problem.

## Technical Design Principles

- Java code determines project facts and risks.
- AI explains risks and suggests possible actions.
- Users approve recommendations before data changes.
- Storage and AI services are separated from the user interface so they can be tested independently.
