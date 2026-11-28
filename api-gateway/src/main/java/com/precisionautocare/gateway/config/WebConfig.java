package com.precisionautocare.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.config.ResourceHandlerRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;

@Configuration
public class WebConfig implements WebFluxConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");
    }

    @Bean
    public RouterFunction<ServerResponse> htmlRouter() {
        return RouterFunctions
                .route(GET("/"), request -> ServerResponse.ok().contentType(MediaType.TEXT_HTML).bodyValue(new ClassPathResource("static/index.html")))
                .andRoute(GET("/index.html"), request -> ServerResponse.ok().contentType(MediaType.TEXT_HTML).bodyValue(new ClassPathResource("static/index.html")))
                .andRoute(GET("/services.html"), request -> ServerResponse.ok().contentType(MediaType.TEXT_HTML).bodyValue(new ClassPathResource("static/services.html")))
                .andRoute(GET("/service-detail.html"), request -> ServerResponse.ok().contentType(MediaType.TEXT_HTML).bodyValue(new ClassPathResource("static/service-detail.html")));
    }
}
