package engine;

import java.util.concurrent.atomic.AtomicLong;

public class DurableContext {

    private final String workflowId;
    private final Database database;
    private final AtomicLong sequence = new AtomicLong(0);

    public DurableContext(String workflowId, Database database) {
        this.workflowId = workflowId;
        this.database = database;
    }

    public String getWorkflowId() {
        return workflowId;
    }

    public Database getDatabase() {
        return database;
    }

    public long nextSequence() {
        return sequence.incrementAndGet();
    }

    public void resetSequence() {
        sequence.set(0);
    }
}
