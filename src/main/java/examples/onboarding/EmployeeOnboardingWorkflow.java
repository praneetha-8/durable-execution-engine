package examples.onboarding;

import engine.DurableContext;
import engine.StepExecutor;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EmployeeOnboardingWorkflow {

    public static void run(DurableContext ctx) throws Exception {

        // Step 1: Sequential (AUTO ID)
        StepExecutor.step(ctx, String.class, () -> {
            System.out.println("Creating employee record");
            return "EMP-001";
        });

        // Step 2 & 3: Parallel (AUTO ID)
        ExecutorService executor = Executors.newFixedThreadPool(2);

        CompletableFuture<Void> laptop =
            CompletableFuture.runAsync(() -> {
                try {
                    StepExecutor.step(ctx, Boolean.class, () -> {
                        System.out.println("Provisioning laptop");
                        return true;
                    });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, executor);

        CompletableFuture<Void> access =
            CompletableFuture.runAsync(() -> {
                try {
                    StepExecutor.step(ctx, Boolean.class, () -> {
                        System.out.println("Setting up access");
                        return true;
                    });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, executor);

        CompletableFuture.allOf(laptop, access).join();
        executor.shutdown();

        // Step 4: Sequential (AUTO ID)
        StepExecutor.step(ctx, Boolean.class, () -> {
            System.out.println("Sending welcome email");
            return true;
        });
    }
}
