//DEPS org.bsc.langgraph4j:langgraph4j-core:1.9.11

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphInput;
import org.bsc.langgraph4j.NodeOutput;
import org.bsc.langgraph4j.RunnableConfig;
import org.bsc.langgraph4j.StateGraph;
import org.bsc.langgraph4j.state.AgentState;

import static org.bsc.langgraph4j.StateGraph.END;
import static org.bsc.langgraph4j.StateGraph.START;
import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

/**
 * Self-contained reproduction for langgraph4j issue #522.
 *
 * Run using JBang.
 *
 * Scenarios:
 *   default   one-node graph, consumed fully, no emitterExecutor   -> the case reported in #522
 *   managed   same, with a caller-provided executor                -> control
 *   abandoned a stream whose node is still working is dropped      -> exit blocked by a live thread
 */
public class Issue522Repro {

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            for (String scenario : new String[] { "default", "managed", "abandoned" }) {
                for (int run = 1; run <= 3; run++) {
                    System.out.printf("%-10s run %d -> result-to-exit: %d ms%n",
                            scenario, run, measureChild(scenario));
                }
            }
            return;
        }
        switch (args[0]) {
            case "default":
                runGraph(false);
                break;
            case "managed":
                runGraph(true);
                break;
            case "abandoned":
                abandonStream();
                break;
            default:
                throw new IllegalArgumentException(args[0]);
        }
    }

    /** one-node graph, fully consumed; prints RESULT once the value is available */
    private static void runGraph(boolean callerExecutor) throws Exception {
        CompiledGraph<AgentState> graph = new StateGraph<AgentState>(AgentState::new)
                .addNode("answer", node_async(state -> Collections.singletonMap("answer", 42)))
                .addEdge(START, "answer")
                .addEdge("answer", END)
                .compile();

        ExecutorService executor = callerExecutor ? Executors.newSingleThreadExecutor() : null;
        RunnableConfig config = executor == null
                ? RunnableConfig.empty()
                : RunnableConfig.builder().emitterExecutor(executor).build();
        try {
            int answer = graph.invoke(GraphInput.noArgs(), config).orElseThrow(NoSuchElementException::new)
                    .<Integer>value("answer").orElseThrow(NoSuchElementException::new);
            System.out.println("RESULT " + answer);
        } finally {
            if (executor != null) {
                executor.shutdown();
            }
        }
    }

    /** takes the first output of a graph whose node sleeps, then drops the stream */
    private static void abandonStream() throws Exception {
        CompiledGraph<AgentState> graph = new StateGraph<AgentState>(AgentState::new)
                .addNode("slow", node_async(state -> {
                    Thread.sleep(10_000);
                    return Collections.singletonMap("done", true);
                }))
                .addEdge(START, "slow")
                .addEdge("slow", END)
                .compile();

        NodeOutput<AgentState> first = graph.stream(GraphInput.noArgs(), RunnableConfig.empty())
                .stream()
                .findFirst()
                .orElseThrow(NoSuchElementException::new);

        System.out.println("RESULT abandoned-after=" + first.node());
    }

    /** forks a child JVM and measures the interval between its RESULT line and its exit */
    private static long measureChild(String scenario) throws Exception {
        String java = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
        List<String> command = Arrays.asList(java,
                "-cp", System.getProperty("java.class.path"),
                Issue522Repro.class.getName(),
                scenario);

        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        long resultAt = 0;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("RESULT")) {
                    resultAt = System.nanoTime();
                }
            }
        }
        process.waitFor();
        long exitAt = System.nanoTime();
        if (resultAt == 0) {
            throw new IllegalStateException("child never printed RESULT");
        }
        return (exitAt - resultAt) / 1_000_000;
    }
}
