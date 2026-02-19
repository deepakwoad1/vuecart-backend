package com.vuecart.order_service.config;

import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignRetryConfig {

    @Bean
    public Retryer feignRetryer() {
        return new Retryer.Default(
                1000,   // initial retry interval (1s)
                3000,   // max retry interval (3s)
                2       // max attempts (1 original + 2 retries)
        );
    }
}
