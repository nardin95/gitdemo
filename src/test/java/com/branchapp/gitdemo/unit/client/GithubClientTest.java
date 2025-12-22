package com.branchapp.gitdemo.unit.client;

import com.branchapp.gitdemo.client.GithubClient;
import com.branchapp.gitdemo.dto.GithubRepoResponse;
import com.branchapp.gitdemo.dto.GithubUserResponse;
import com.branchapp.gitdemo.error.UpstreamException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GithubClientTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;

    @Mock
    private RestClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private GithubClient githubClient;

    @BeforeEach
    void setUp() {
        githubClient = new GithubClient(restClient);
    }

    @Test
    void getUser_successfulResponse_returnsGithubUserResponse() {
        String username = "octocat";
        GithubUserResponse expectedResponse =
                new GithubUserResponse(
                        "octocat",
                        "The Octocat",
                        "avatar-url",
                        "San Francisco",
                        "octocat@github.com",
                        "https://github.com/octocat",
                        "2020-01-01T00:00:00Z"
                );

        doReturn(requestHeadersUriSpec).when(restClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri("/users/{username}", username);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GithubUserResponse.class)).thenReturn(expectedResponse);

        GithubUserResponse actualResponse = githubClient.getUser(username);

        assertThat(actualResponse).isEqualTo(expectedResponse);
    }

    @Test
    void getUser_whenGithubReturns404_throwsUpstreamException404UserNotFound() {
        String username = "missing-user";
        RestClientResponseException github404 =
                new RestClientResponseException(
                        "Not Found",
                        404,
                        "Not Found",
                        new HttpHeaders(),
                        new byte[0],
                        StandardCharsets.UTF_8
                );

        doReturn(requestHeadersUriSpec).when(restClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri("/users/{username}", username);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GithubUserResponse.class)).thenThrow(github404);

        assertThatThrownBy(() -> githubClient.getUser(username))
                .isInstanceOf(UpstreamException.class)
                .hasMessage("User not found.");
    }

    @Test
    void getUser_whenGithubReturns403_throwsUpstreamException403RateLimited() {
        String username = "octocat";
        RestClientResponseException github403 =
                new RestClientResponseException(
                        "Forbidden",
                        403,
                        "Forbidden",
                        new HttpHeaders(),
                        new byte[0],
                        StandardCharsets.UTF_8
                );

        doReturn(requestHeadersUriSpec).when(restClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri("/users/{username}", username);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GithubUserResponse.class)).thenThrow(github403);

        assertThatThrownBy(() -> githubClient.getUser(username))
                .isInstanceOf(UpstreamException.class)
                .hasMessage("GitHub rate limit exceeded. Try again later.");
    }

    @Test
    void getUser_whenResourceAccessException_throwsUpstreamException503Unavailable() {
        String username = "octocat";
        ResourceAccessException timeout =
                new ResourceAccessException("I/O timeout");

        doReturn(requestHeadersUriSpec).when(restClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri("/users/{username}", username);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(GithubUserResponse.class)).thenThrow(timeout);

        assertThatThrownBy(() -> githubClient.getUser(username))
                .isInstanceOf(UpstreamException.class)
                .hasMessage("GitHub is unavailable (timeout/connection).");

    }

    @Test
    void getRepos_successfulResponse_returnsRepoList() {
        String username = "octocat";
        int page = 1;
        int perPage = 30;

        List<GithubRepoResponse> expectedRepos = List.of(
                new GithubRepoResponse("repo-1", "https://github.com/octocat/repo-1"),
                new GithubRepoResponse("repo-2", "https://github.com/octocat/repo-2")
        );

        doReturn(requestHeadersUriSpec).when(restClient).get();
        doReturn(requestHeadersSpec).when(requestHeadersUriSpec).uri(any(Function.class));
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(any(ParameterizedTypeReference.class))).thenReturn(expectedRepos);

        List<GithubRepoResponse> actualRepos = githubClient.getRepos(username, page, perPage);

        assertThat(actualRepos).isEqualTo(expectedRepos);
    }

}
