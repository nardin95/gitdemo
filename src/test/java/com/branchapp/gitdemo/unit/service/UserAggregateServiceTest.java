package com.branchapp.gitdemo.unit.service;

import com.branchapp.gitdemo.client.GithubClient;
import com.branchapp.gitdemo.dto.GithubRepoResponse;
import com.branchapp.gitdemo.dto.GithubUserResponse;
import com.branchapp.gitdemo.dto.UserAggregateResponse;
import com.branchapp.gitdemo.service.UserAggregateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserAggregateServiceTest {

    private GithubClient githubClient;
    private Executor directExecutor;
    private UserAggregateService service;

    @BeforeEach
    void setUp() {
        githubClient = Mockito.mock(GithubClient.class);
        directExecutor = Runnable::run;
        service = new UserAggregateService(githubClient, directExecutor);
    }

    @Test
    void getAggregatedUser_mergesUserAndRepos_andFormatsDate() {
        String username = "octocat";

        GithubUserResponse user = new GithubUserResponse(
                "octocat",
                "https://avatars.githubusercontent.com/u/583231?v=4",
                "https://api.github.com/users/octocat",
                "The Octocat",
                "San Francisco",
                null,
                "2011-01-25T18:44:36Z"
        );

        List<GithubRepoResponse> repos = List.of(
                new GithubRepoResponse("boysenberry-repo-1", "https://api.github.com/repos/octocat/boysenberry-repo-1"),
                new GithubRepoResponse("boysenberry-repo-2", "https://api.github.com/repos/octocat/boysenberry-repo-2")
        );

        when(githubClient.getUser(username)).thenReturn(user);
        when(githubClient.getRepos(username, 1, 30)).thenReturn(repos);

        UserAggregateResponse result = service.getAggregatedUser(username, 1, 30);

        UserAggregateResponse expected = new UserAggregateResponse(
                "octocat",
                "The Octocat",
                "https://avatars.githubusercontent.com/u/583231?v=4",
                "San Francisco",
                null,
                "https://api.github.com/users/octocat",
                "Tue, 25 Jan 2011 18:44:36 GMT",
                List.of(
                        new UserAggregateResponse.RepoItem(
                                "boysenberry-repo-1",
                                "https://api.github.com/repos/octocat/boysenberry-repo-1"
                        ),
                        new UserAggregateResponse.RepoItem(
                                "boysenberry-repo-2",
                                "https://api.github.com/repos/octocat/boysenberry-repo-2"
                        )
                )
        );

        assertThat(result)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    @Test
    void getAggregatedUser_whenCreatedAtBlank_returnsNullCreatedAt() {
        String username = "octocat";

        GithubUserResponse user = new GithubUserResponse(
                "octocat",
                "avatar",
                "url",
                "name",
                "location",
                null,
                "" // blank created_at
        );

        when(githubClient.getUser(username)).thenReturn(user);
        when(githubClient.getRepos(username, 1, 30)).thenReturn(List.of());

        UserAggregateResponse result = service.getAggregatedUser(username, 1, 30);

        assertThat(result.createdAt()).isNull();
        assertThat(result.repos()).isEmpty();
    }
}
