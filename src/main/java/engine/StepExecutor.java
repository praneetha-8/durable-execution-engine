package engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.Callable;

public class StepExecutor {

    private static final ObjectMapper mapper = new ObjectMapper();

    // Original step with explicit ID (kept for backward compatibility)
    public static <T> T step(
            DurableContext ctx,
            String id,
            Class<T> type,
            Callable<T> fn
    ) throws Exception {

        long seq = ctx.nextSequence();
        String stepKey = id + ":" + seq;

        Connection conn = ctx.getDatabase().getConnection();

        PreparedStatement check = conn.prepareStatement(
            "SELECT status, output FROM steps WHERE workflow_id=? AND step_key=?"
        );
        check.setString(1, ctx.getWorkflowId());
        check.setString(2, stepKey);

        ResultSet rs = check.executeQuery();
        if (rs.next() && "COMPLETED".equals(rs.getString("status"))) {
            return mapper.readValue(rs.getString("output"), type);
        }

        PreparedStatement insert = conn.prepareStatement(
            "INSERT OR REPLACE INTO steps (workflow_id, step_key, status) VALUES (?, ?, 'RUNNING')"
        );
        insert.setString(1, ctx.getWorkflowId());
        insert.setString(2, stepKey);
        insert.executeUpdate();

        T result = fn.call();

        String json = mapper.writeValueAsString(result);
        PreparedStatement update = conn.prepareStatement(
            "UPDATE steps SET status='COMPLETED', output=? WHERE workflow_id=? AND step_key=?"
        );
        update.setString(1, json);
        update.setString(2, ctx.getWorkflowId());
        update.setString(3, stepKey);
        update.executeUpdate();

        return result;
    }

    // BONUS: Automatic step ID generation (NO manual ID required)
    public static <T> T step(
            DurableContext ctx,
            Class<T> type,
            Callable<T> fn
    ) throws Exception {

        long seq = ctx.nextSequence();
        String autoId = "auto-step";

        return step(ctx, autoId, type, fn);
    }
}
