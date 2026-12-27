package com.roleflow.common;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
// Adds the "Authorize" button in Swagger, where a token can be pasted
@OpenAPIDefinition(info = @Info(title = "Role Flow API", version = "1.0"),
        security = @SecurityRequirement(name = "token"))
@SecurityScheme(name = "token", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class AppConfig {

    /** "Today" must be the office's today, not the server's. Tests put a fixed clock here. */
    @Bean
    public Clock clock(@Value("${app.time-zone}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    /** Ten login attempts a minute from one address. */
    @Bean
    public RateLimiter loginLimiter() {
        return new RateLimiter(10, System::currentTimeMillis);
    }
}
