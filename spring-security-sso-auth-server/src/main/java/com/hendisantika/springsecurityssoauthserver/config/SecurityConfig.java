package com.hendisantika.springsecurityssoauthserver.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

import javax.sql.DataSource;

/**
 * Created by IntelliJ IDEA.
 * Project : spring-security-sso-auth-server
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 07/05/20
 * Time: 05.14
 * <p>
 * The OAuth2 / OIDC authorization server endpoints and the form login are auto-configured by
 * Spring Boot (see {@code spring.security.oauth2.authorizationserver.*} in application.yml).
 * This class only supplies the JDBC backed users and the password encoder.
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    /**
     * Users are loaded from the {@code users} and {@code authorities} tables
     * (default Spring Security JDBC schema).
     */
    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    /**
     * Delegating encoder so client secrets may use an {@code {id}} prefix (e.g. {@code {noop}}),
     * while raw BCrypt hashes stored in the {@code users} table keep working.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        DelegatingPasswordEncoder encoder =
                (DelegatingPasswordEncoder) PasswordEncoderFactories.createDelegatingPasswordEncoder();
        encoder.setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder());
        return encoder;
    }
}
