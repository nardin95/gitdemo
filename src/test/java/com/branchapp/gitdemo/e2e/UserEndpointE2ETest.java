package com.branchapp.gitdemo.e2e;

import com.branchapp.gitdemo.dto.UserAggregateResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "RUN_E2E", matches = "true")
class UserEndpointE2ETest {

    @LocalServerPort
    int port;

    @Test
    void endpoint_callsGithub_andReturnsAggregatedResponse_withPagination() {
        RestClient client = RestClient.create("http://localhost:" + port);

        UserAggregateResponse body = client.get()
                .uri("/users/{username}?page={page}&per_page={perPage}", "octocat", 1, 2)
                .retrieve()
                .body(UserAggregateResponse.class);

        assertThat(body).isNotNull();
        assertThat(body.userName()).isEqualTo("octocat");
        assertThat(body.url()).contains("api.github.com/users/octocat");

        assertThat(body.repos()).isNotNull();
        assertThat(body.repos().size()).isLessThanOrEqualTo(2);
    }
}
