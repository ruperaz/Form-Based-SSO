package com.example.legacy.config;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.*;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.*;
import org.springframework.security.web.*;
@Configuration public class SecurityConfig{
@Bean SecurityFilterChain f(HttpSecurity h) throws Exception{h.csrf(c->c.disable()); h.authorizeHttpRequests(a->a.requestMatchers("/login","/style.css").permitAll().anyRequest().authenticated()); h.formLogin(f->f.loginPage("/login").loginProcessingUrl("/login").defaultSuccessUrl("/dashboard",true).failureUrl("/login?error")); h.logout(l->l.logoutUrl("/logout").logoutSuccessUrl("/login?logout")); return h.build();}
@Bean UserDetailsService uds(){var u=User.withUsername("alice").password("{noop}alice123").roles("USER").build(); return new InMemoryUserDetailsManager(u);} }
