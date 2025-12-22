package com.branchapp.gitdemo.service;

import com.branchapp.gitdemo.client.GithubClient;
import com.branchapp.gitdemo.config.CacheConfig;
import com.branchapp.gitdemo.dto.GithubRepoResponse;
import com.branchapp.gitdemo.dto.GithubUserResponse;
import com.branchapp.gitdemo.dto.UserAggregateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UserAggregateService {

    private static final DateTimeFormatter RFC_1123 =
            DateTimeFormatter.RFC_1123_DATE_TIME.withZone(ZoneOffset.UTC);

    @Value("${github.api.aggregation-timeout-ms:10000}")
    private long aggregationTimeoutMs;

    private final GithubClient githubClient;
    private final Executor githubExecutor;

    @Cacheable(
            cacheNames = CacheConfig.USER_AGG_CACHE,
            key = "#username + ':' + #page + ':' + #perPage",
            sync = true
    )
    public UserAggregateResponse getAggregatedUser(String username, int page, int perPage) {
        // FIXME: What about resilience patterns here? Resilience4j, etc
        CompletableFuture<GithubUserResponse> userFuture =
                CompletableFuture.supplyAsync(() -> githubClient.getUser(username), githubExecutor);

        CompletableFuture<List<GithubRepoResponse>> reposFuture =
                CompletableFuture.supplyAsync(() -> githubClient.getRepos(username, page, perPage), githubExecutor);

        return userFuture.thenCombine(reposFuture, this::map)
                .orTimeout(aggregationTimeoutMs, TimeUnit.MILLISECONDS)
                .join();
    }

    private UserAggregateResponse map(GithubUserResponse user, List<GithubRepoResponse> repos) {
        String createdAt = formatGithubDate(user.createdAt());

        List<UserAggregateResponse.RepoItem> repoItems = repos.stream()
                .map(r -> new UserAggregateResponse.RepoItem(r.name(), r.url()))
                .toList();

        return new UserAggregateResponse(
                user.login(),
                user.name(),
                user.avatarUrl(),
                user.location(),
                user.email(),
                user.url(),
                createdAt,
                repoItems
        );
    }

    private String formatGithubDate(String githubIsoInstant) {
        if (githubIsoInstant == null || githubIsoInstant.isBlank()) return null;
        Instant instant = Instant.parse(githubIsoInstant);
        return RFC_1123.format(instant);
    }
}

