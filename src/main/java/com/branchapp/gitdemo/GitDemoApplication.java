package com.branchapp.gitdemo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@OpenAPIDefinition(
    info =
        @Info(
            title = "GitDemo API",
            version = "v1",
            description = "Aggregates GitHub user + repos"))
@SpringBootApplication
@EnableCaching
public class GitDemoApplication {

  public static void main(String[] args) {
    SpringApplication.run(GitDemoApplication.class, args);
  }
}
