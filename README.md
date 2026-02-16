Native Durable Execution Engine – Java

Overview  
This project implements a Native Durable Execution Engine inspired by systems such as
Temporal, Cadence, DBOS, and Azure Durable Functions.

The objective is to allow developers to write normal Java code using loops, conditionals,
and concurrency, while ensuring workflows can survive crashes and resume execution
without re-running previously completed side effects.

This project was built as part of a Software Engineer Intern assignment.

------------------------------------------------------------

Durable Execution Model  
The workflow code is replayed from the beginning on every run. Durability is achieved by
persisting the execution state of each step in an RDBMS (SQLite).

Before executing any step, the engine checks the persistent store:
- If the step has already completed, the cached result is returned
- If not, the step is executed and its result is persisted

This replay-based execution model ensures fault tolerance and crash recovery.

------------------------------------------------------------

Step Primitive  
All side-effecting operations are wrapped using a durable step primitive.

Each step:
- Executes at most once
- Persists its output in SQLite
- Returns cached output on workflow replay

This guarantees that external side effects (API calls, DB writes, etc.) are not repeated
after a crash.

------------------------------------------------------------

Sequence Tracking (Logical Clock)  
To support loops and conditional logic, the engine maintains an internal logical sequence
counter.

Each step execution is uniquely identified using a composite key:

step_key = step_id + ":" + sequence_number

The sequence counter is reset at the beginning of every workflow replay, ensuring that
the same logical steps are mapped deterministically across restarts. This allows the same
step to appear multiple times (for example, inside loops) without conflict.

------------------------------------------------------------

Automatic Step ID Generation (Bonus)  
As a bonus enhancement, the engine supports automatic step ID generation.

Users are not required to provide manual string identifiers for each step. Instead, the
engine internally generates deterministic step identifiers using an atomic sequence
counter. This reduces developer error while preserving replay safety and determinism.

------------------------------------------------------------

Persistence Layer  
SQLite is used as the durable state store.

The steps table stores:
- workflow_id
- step_key
- execution status (RUNNING / COMPLETED)
- serialized JSON output

This persistent state enables the engine to resume workflows safely after crashes.

------------------------------------------------------------

Concurrency and Thread Safety  
Parallel steps are executed using Java CompletableFuture.

SQLite allows only a single writer at a time. To avoid SQLITE_BUSY errors during parallel
execution, database access is synchronized. This ensures thread safety while still allowing
logical parallelism in workflow execution.

------------------------------------------------------------

Zombie Step Handling  
A step is marked as RUNNING before execution and updated to COMPLETED only after its
result is successfully persisted.

If a crash occurs between execution and commit:
- The step remains in RUNNING state
- On workflow replay, the step is re-executed

This behavior matches real-world durable execution systems and requires steps to be
idempotent.

------------------------------------------------------------

Example Workflow – Employee Onboarding  
The sample workflow demonstrates:

1. Creating an employee record (sequential)
2. Provisioning a laptop and setting up access (parallel)
3. Sending a welcome email (sequential)

This example validates both sequential and parallel durable execution.

------------------------------------------------------------

CLI Application  
A command-line application is provided to start and resume workflows.

The CLI supports crash simulation by exiting the process before workflow execution.
On re-running the application, the workflow resumes from the last completed step,
demonstrating durability.

------------------------------------------------------------

Non-Functional Considerations (Bonus Points)

Reliability  
The engine guarantees at-most-once execution of side-effecting steps using durable
persistence and deterministic replay.

Fault Tolerance  
Workflows can recover from process crashes or restarts without losing completed progress.

Concurrency Safety  
Thread-safe database access prevents write conflicts during parallel execution.

Performance  
Completed step results are cached and reused on replay, avoiding unnecessary re-execution
of expensive operations.

Extensibility and Security  
The separation of workflow logic and persistence allows future enhancements such as
authentication, authorization, encryption, or monitoring layers without modifying the
core execution engine.

------------------------------------------------------------

How to Run the Project

Compile:
mvn clean compile

Run:
mvn exec:java "-Dexec.mainClass=app.Main"

Re-running the command demonstrates workflow resumption without re-executing completed
steps.

------------------------------------------------------------

Conclusion  
This project demonstrates a replay-based durable execution engine using standard Java,
persistent step memoization, logical sequence tracking, crash recovery, and thread-safe
parallel execution, without relying on any external workflow DSLs or orchestrators.
