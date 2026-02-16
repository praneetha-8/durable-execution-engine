package app;

import engine.Database;
import engine.DurableContext;
import examples.onboarding.EmployeeOnboardingWorkflow;

public class Main {

    public static void main(String[] args) throws Exception {

        // Simulate crash
        if (System.getenv("CRASH") != null) {
            System.exit(1);
        }

        Database db = new Database("state.db");
        DurableContext ctx = new DurableContext("workflow-001", db);

        // Reset sequence for deterministic replay
        ctx.resetSequence();

        // Start or resume workflow
        EmployeeOnboardingWorkflow.run(ctx);

        System.out.println("Workflow completed");
    }
}
