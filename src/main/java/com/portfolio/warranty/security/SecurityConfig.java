package com.portfolio.warranty.security;

import java.time.Instant;
import java.util.*;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Configuration
public class SecurityConfig {
 @Bean SecretKey jwtKey(@Value("${app.security.jwt-secret:}") String encoded, org.springframework.core.env.Environment environment) {
   byte[] key;
   if(encoded.isBlank()) { if(environment.matchesProfiles("aws","security")) throw new IllegalArgumentException("JWT secret required for secured profile"); key=new byte[32]; new java.security.SecureRandom().nextBytes(key); }
   else { key=Base64.getDecoder().decode(encoded); if(key.length<32) throw new IllegalArgumentException("JWT key must contain at least 32 random bytes"); }
   return new SecretKeySpec(key,"HmacSHA256");
 }
 @Bean JwtEncoder jwtEncoder(SecretKey key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
 @Bean JwtDecoder jwtDecoder(SecretKey key){
   NimbusJwtDecoder decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
   decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("smart-warranty"));
   return decoder;
 }
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
   JwtGrantedAuthoritiesConverter roles=new JwtGrantedAuthoritiesConverter();
   roles.setAuthoritiesClaimName("roles"); roles.setAuthorityPrefix("ROLE_");
   JwtAuthenticationConverter converter=new JwtAuthenticationConverter(); converter.setJwtGrantedAuthoritiesConverter(roles);
   return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
     .authorizeHttpRequests(a->a
       .requestMatchers(HttpMethod.POST,"/api/auth/token").permitAll()
       .requestMatchers("/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll()
       .requestMatchers(HttpMethod.PATCH,"/api/claims/**").hasRole("ADMIN")
       .requestMatchers("/api/dashboard","/api/claims","/api/ai/analyze-claim").hasRole("ADMIN")
       .requestMatchers("/api/**").hasAnyRole("USER","ADMIN")
       .anyRequest().denyAll())
     .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(converter))).build();
 }
}
