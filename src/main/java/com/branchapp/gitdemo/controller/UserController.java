package com.branchapp.gitdemo.controller;

import com.branchapp.gitdemo.dto.UserAggregateResponse;
import com.branchapp.gitdemo.service.UserAggregateService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users", description = "GitHub user aggregation endpoints")
@RestController
@RequestMapping("/users")
@Validated
@RequiredArgsConstructor
public class UserController {

    private final UserAggregateService service;

    @GetMapping("/{username}")
    public UserAggregateResponse getUser(
            @PathVariable
            @Pattern(regexp = "^[A-Za-z0-9-]{1,39}$", message = "Invalid GitHub username")
                    String username,

            @RequestParam(name = "page", defaultValue = "1")
            @Min(value = 1, message = "page must be >= 1")
                    int page,

            @RequestParam(name = "per_page", defaultValue = "30")
            @Min(value = 1, message = "per_page must be >= 1")
            @Max(value = 100, message = "per_page must be <= 100")
                    int perPage
    ) {
        return service.getAggregatedUser(username, page, perPage);
    }
}
