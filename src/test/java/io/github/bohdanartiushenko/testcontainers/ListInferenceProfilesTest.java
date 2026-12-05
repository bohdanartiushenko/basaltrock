package io.github.bohdanartiushenko.testcontainers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import software.amazon.awssdk.services.bedrock.model.ListInferenceProfilesRequest;

import static io.github.bohdanartiushenko.testcontainers.AwsBedrockUtils.createBedrockClient;
import static org.assertj.core.api.Assertions.assertThat;

@EnabledIfSystemProperty(named = "RUN_DOCKER_LLM_MODEL_TEST", matches = "true")
public class ListInferenceProfilesTest extends BaseBasaltrockTest {

    @Test
    void testListInferenceProfiles() {
        try (var client = createBedrockClient(container)) {
            var response = client.listInferenceProfiles(ListInferenceProfilesRequest.builder().build());
            assertThat(response.inferenceProfileSummaries()).isNotEmpty();
            var profile = response.inferenceProfileSummaries().get(0);
            assertThat(profile.inferenceProfileId()).isNotBlank();
            assertThat(profile.statusAsString()).isEqualTo("ACTIVE");
            assertThat(profile.models()).isNotEmpty();
        }
    }
}
