package org.bsc.langgraph4j.spring.ai;


import org.bsc.langgraph4j.prebuilt.MessagesState;
import org.bsc.langgraph4j.spring.ai.generators.StreamingChatGenerator;
import org.bsc.langgraph4j.streaming.StreamingOutput;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StreamingTest {

    private ChatResponse createChatResponseWithChunk( String chunk ) {
        final var message = AssistantMessage.builder().content(chunk).build();

        final var generation  = new Generation( message );

        return ChatResponse.builder().generations( List.of(generation) ).build();
    }

    /**
     * refer issue <a href="https://github.com/langgraph4j/langgraph4j/issues/355">#335</a>
     */
    @Test
    public void issue335() throws Exception {

        // The producer cannot send the second chunk until the consumer has observed the first.
        Sinks.One<Void> firstReceived = Sinks.one();
        Flux<ChatResponse> flux = Flux.just(createChatResponseWithChunk("first"))
                .concatWith(firstReceived.asMono().timeout(Duration.ofSeconds(10))
                        .thenReturn(createChatResponseWithChunk("second")));

        final var generator = StreamingChatGenerator.<MessagesState<Message>>builder()
                .mapResult(res -> Map.of("messages", res ))
                .startingNode("node")
                .startingState(new MessagesState<>( Map.of() ))
                .build( flux.subscribeOn(Schedulers.parallel()) );

        List<String> chunks = new ArrayList<>();
        for (var output : generator) {
            if (output instanceof StreamingOutput<MessagesState<Message>> streamingOutput) {
                chunks.add(streamingOutput.chunk());
                if (chunks.size() == 1) {
                    assertEquals("first", streamingOutput.chunk());
                    assertEquals(Sinks.EmitResult.OK, firstReceived.tryEmitEmpty());
                }
            }
        }
        assertEquals(List.of("first", "second"), chunks);
    }
}
