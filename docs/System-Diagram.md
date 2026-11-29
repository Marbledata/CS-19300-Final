# System Diagram

```mermaid
flowchart LR
    U[Project Manager / Team Member]
    UI[Java Swing User Interface]
    S[Java Application Services]
    R[Rule-Based Risk Detector]
    J[JSON Storage Service]
    F[(Local JSON Files)]
    A[AI Service Client]
    API[External AI API]

    U --> UI
    UI --> S
    S --> R
    R --> S
    S --> J
    J --> F
    F --> J
    S --> A
    A -->|HTTPS request| API
    API -->|JSON response| A
    A --> S
    S --> UI
```

## Component Responsibilities

- **Java Swing User Interface:** Collects input and displays projects, tasks, risks, and recommendations.
- **Java Application Services:** Applies project rules and coordinates storage, risk detection, and AI requests.
- **Rule-Based Risk Detector:** Identifies factual issues such as overdue, blocked, or unassigned tasks.
- **JSON Storage Service:** Saves and loads local project data with Jackson.
- **AI Service Client:** Sends team-member profiles and assignment text to Gemini and processes the response.
- **External AI API:** Gemini produces a proposed assignment breakdown based on the team members' strengths.

The AI cannot directly edit project data. A user must approve a recommendation through the interface before the application applies it.
