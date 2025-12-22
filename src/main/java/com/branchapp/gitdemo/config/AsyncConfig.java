package com.branchapp.gitdemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class AsyncConfig {

    @Bean
    public Executor githubExecutor(
            @Value("${github.executor.pool-size:10}") int poolSize
    ) {
        return Executors.newFixedThreadPool(poolSize);
    }
}
