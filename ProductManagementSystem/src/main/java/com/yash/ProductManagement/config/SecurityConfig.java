package com.yash.ProductManagement.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(
				auth -> auth.requestMatchers("/", "/login", "/register", "/products/**", "/css/**", "/js/**")
						.permitAll().requestMatchers("/super-admin/**").hasRole("SUPER_ADMIN")
						.requestMatchers("/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN").requestMatchers("/user/**")
						.hasRole("USER").anyRequest().authenticated())
				.formLogin(form -> form.loginPage("/login").usernameParameter("email").passwordParameter("password")
						.successHandler((request, response, authentication) -> {
							for (GrantedAuthority authority : authentication.getAuthorities()) {
								String role = authority.getAuthority();
								if (role.equals("ROLE_SUPER_ADMIN")) {
									response.sendRedirect("/super-admin/dashboard");
									return;
								} else if (role.equals("ROLE_ADMIN")) {
									response.sendRedirect("/admin/dashboard");
									return;
								}
							}
							response.sendRedirect("/user/products");
						}).failureUrl("/login?error=true").permitAll())
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout=true").permitAll());

		return http.build();
	}
}
