package com.amavye.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class CsrfCookieConfig {

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {

        CookieCsrfTokenRepository repository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        repository.setCookieName("XSRF-TOKEN");
        repository.setHeaderName("X-XSRF-TOKEN");

        repository.setCookieCustomizer(cookie -> cookie
                .path("/")
                .sameSite(cookieSecure ? "None" : "Lax")
                .secure(cookieSecure)
        );

        return repository;
    }
}



