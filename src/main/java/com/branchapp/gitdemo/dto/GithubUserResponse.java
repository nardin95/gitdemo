package com.branchapp.gitdemo.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GithubUserResponse(
        String login,
        @JsonProperty("avatar_url") String avatarUrl,
        String url,
        String name,
        String location,
        String email,
        @JsonProperty("created_at") String createdAt
) {}