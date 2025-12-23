package com.branchapp.gitdemo.client;

import com.branchapp.gitdemo.dto.GithubRepoResponse;
import com.branchapp.gitdemo.dto.GithubUserResponse;
import com.branchapp.gitdemo.error.UpstreamException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
@RequiredArgsConstructor
@Slf4j
public class GithubClient {

  private final RestClient restClient;

  @CircuitBreaker(name = "github")
  @Retry(name = "github")
  public GithubUserResponse getUser(String username) {
    try {
      return restClient
          .get()
          .uri("/users/{username}", username)
          .retrieve()
          .body(GithubUserResponse.class);
    } catch (RestClientResponseException e) {
      throw handleErrorResponseFromGithub(username, "GET /users/{username}", e);
    } catch (ResourceAccessException e) {
      log.error("GitHub call failed (timeout/connection). username={}", username, e);
      throw e;
    }
  }

  @CircuitBreaker(name = "github")
  @Retry(name = "github")
  public List<GithubRepoResponse> getRepos(String username, int page, int perPage) {
    try {
      return restClient
          .get()
          .uri(
              uriBuilder ->
                  uriBuilder
                      .path("/users/{username}/repos")
                      .queryParam("page", page)
                      .queryParam("per_page", perPage)
                      .build(username))
          .retrieve()
          .body(new ParameterizedTypeReference<List<GithubRepoResponse>>() {});
    } catch (RestClientResponseException e) {
      throw handleErrorResponseFromGithub(username, "GET /users/{username}/repos", e);
    } catch (ResourceAccessException e) {
      log.error("GitHub call failed (timeout/connection). username={}", username, e);
      throw e;
    }
  }

  private UpstreamException handleErrorResponseFromGithub(
      String username, String call, RestClientResponseException e) {
    int status = e.getStatusCode().value();

    log.warn(
        "GitHub call failed. username={} call={} status={} message={} stackTrace{}",
        username,
        call,
        status,
        e.getMessage(),
        e.getStackTrace());

    if (status == 404) {
      return new UpstreamException(404, "User not found.");
    }
    if (status == 403 || status == 429) {
      return new UpstreamException(status, "GitHub rate limit exceeded. Try again later.");
    }

    if (status >= 500 && status <= 599) {
      return new UpstreamException(status, "GitHub is temporarily unavailable. Try again later.");
    }

    return new UpstreamException(502, "GitHub request failed.");
  }
}
