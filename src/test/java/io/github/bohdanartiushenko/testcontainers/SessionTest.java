package io.github.bohdanartiushenko.testcontainers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import software.amazon.awssdk.services.bedrockagentruntime.model.CreateSessionRequest;
import software.amazon.awssdk.services.bedrockagentruntime.model.DeleteSessionRequest;
import software.amazon.awssdk.services.bedrockagentruntime.model.GetSessionRequest;
import software.amazon.awssdk.services.bedrockagentruntime.model.ListSessionsRequest;

import static io.github.bohdanartiushenko.testcontainers.AwsBedrockUtils.createBedrockAgentRuntimeClient;
import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfSystemProperty(named = "RUN_DOCKER_LLM_MODEL_TEST", matches = "true")
public class SessionTest extends BaseBasaltrockTest {

    @Test
    void testListSessions() {
        try (var client = createBedrockAgentRuntimeClient(container)) {
            var created = client.createSession(CreateSessionRequest.builder().build());
            var sessionId = created.sessionId();

            var list = client.listSessions(ListSessionsRequest.builder().maxResults(100).build());
            assertThat(list.sessionSummaries()).anyMatch(s -> s.sessionId().equals(sessionId));

            client.deleteSession(DeleteSessionRequest.builder().sessionIdentifier(sessionId).build());
        }
    }

    @Test
    void testCreateGetDeleteSession() {
        try (var client = createBedrockAgentRuntimeClient(container)) {
            var createResponse = client.createSession(CreateSessionRequest.builder().build());
            assertThat(createResponse.sessionId()).isNotBlank();

            var sessionId = createResponse.sessionId();

            var getResponse = client.getSession(GetSessionRequest.builder()
                    .sessionIdentifier(sessionId)
                    .build());
            assertThat(getResponse.sessionId()).isEqualTo(sessionId);

            client.deleteSession(DeleteSessionRequest.builder()
                    .sessionIdentifier(sessionId)
                    .build());
        }
    }
}