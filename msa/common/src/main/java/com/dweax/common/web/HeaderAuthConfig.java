package com.dweax.common.web;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Registers the header-based authentication glue on a downstream servlet service: the
 * {@link HeaderAuthenticationFilter} and the {@link CurrentUserArgumentResolver} for
 * {@code @CurrentUser} parameters. Imported explicitly by each service that sits behind the
 * gateway (never by the gateway itself).
 */
@Configuration
public class HeaderAuthConfig implements WebMvcConfigurer {

    @Bean
    public FilterRegistrationBean<HeaderAuthenticationFilter> headerAuthenticationFilter() {
        FilterRegistrationBean<HeaderAuthenticationFilter> registration =
                new FilterRegistrationBean<>(new HeaderAuthenticationFilter());
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        registration.addUrlPatterns("/*");
        return registration;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new CurrentUserArgumentResolver());
    }
}
