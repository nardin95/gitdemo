package com.branchapp.gitdemo.it.controller;

import com.branchapp.gitdemo.controller.UserController;
import com.branchapp.gitdemo.dto.UserAggregateResponse;
import com.branchapp.gitdemo.service.UserAggregateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerITTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CacheManager cacheManager;

    @MockitoBean
    private UserAggregateService service;

    @Test
    void getUser_whenUsernameInvalid_returns400_andDoesNotCallService() throws Exception {
        String invalidUsername = "invalid username";

        mockMvc.perform(get("/users/{username}", invalidUsername)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void getUser_whenPageIsZero_returns400_andDoesNotCallService() throws Exception {
        mockMvc.perform(get("/users/{username}", "octocat")
                        .queryParam("page", "0")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void getUser_whenPerPageIsZero_returns400_andDoesNotCallService() throws Exception {
        mockMvc.perform(get("/users/{username}", "octocat")
                        .queryParam("per_page", "0")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void getUser_whenPerPageIsOver100_returns400_andDoesNotCallService() throws Exception {
        mockMvc.perform(get("/users/{username}", "octocat")
                        .queryParam("per_page", "101")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void getUser_whenValidRequest_callsService_andReturns200() throws Exception {
        String username = "octocat";
        int page = 2;
        int perPage = 50;

        UserAggregateResponse response = new UserAggregateResponse(
                username,
                "The Octocat",
                "avatar-url",
                "San Francisco",
                "octocat@github.com",
                "https://github.com/octocat",
                "2020-01-01T00:00:00Z",
                List.of(new UserAggregateResponse.RepoItem("repo-1", "https://github.com/octocat/repo-1"))
        );

        when(service.getAggregatedUser(username, page, perPage)).thenReturn(response);

        mockMvc.perform(get("/users/{username}", username)
                        .queryParam("page", String.valueOf(page))
                        .queryParam("per_page", String.valueOf(perPage))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.user_name").value(username))
                .andExpect(jsonPath("$.repos[0].name").value("repo-1"));

        verify(service).getAggregatedUser(username, page, perPage);
        verifyNoMoreInteractions(service);
    }
}
