package com.branchapp.gitdemo.it.client;

import com.branchapp.gitdemo.client.GithubClient;
import com.branchapp.gitdemo.dto.GithubRepoResponse;
import com.branchapp.gitdemo.error.UpstreamException;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GithubClientITTest {

    private static WireMockServer wm;
    private GithubClient githubClient;

    @BeforeAll
    static void start() {
        wm = new WireMockServer(0); // random port
        wm.start();
        configureFor("localhost", wm.port());
    }

    @AfterAll
    static void stop() {
        wm.stop();
    }

    @BeforeEach
    void setUp() {
        RestClient restClient = RestClient.builder()
                .baseUrl("http://localhost:" + wm.port())
                .build();

        githubClient = new GithubClient(restClient);
    }

    @Test
    void getRepos_includesPaginationParams() {
        wm.stubFor(get(urlPathEqualTo("/users/octocat/repos"))
                .withQueryParam("page", equalTo("3"))
                .withQueryParam("per_page", equalTo("2"))
                .willReturn(okJson("""
                        [
                          {"name":"n1","url":"u1"},
                          {"name":"n2","url":"u2"}
                        ]
                        """)));

        List<GithubRepoResponse> repos = githubClient.getRepos("octocat", 3, 2);

        assertThat(repos).hasSize(2);
        assertThat(repos.get(0).name()).isEqualTo("n1");
        assertThat(repos.get(1).url()).isEqualTo("u2");

        wm.verify(getRequestedFor(urlPathEqualTo("/users/octocat/repos"))
                .withQueryParam("page", equalTo("3"))
                .withQueryParam("per_page", equalTo("2")));
    }

    @Test
    void getUser_whenGithubReturns404_throwsUpstreamException404() {
        wm.stubFor(get(urlEqualTo("/users/nope"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"message\":\"Not Found\"}")));

        assertThatThrownBy(() -> githubClient.getUser("nope"))
                .isInstanceOf(UpstreamException.class)
                .hasMessageContaining("not found");
    }

}
