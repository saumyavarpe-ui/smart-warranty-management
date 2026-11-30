package com.portfolio.warranty.security;

import java.time.Instant;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class TokenController {
 private final JwtEncoder encoder;
 private final String userHash,adminHash;
 private final BCryptPasswordEncoder passwords=new BCryptPasswordEncoder();
 private final RequestBudget budget=new RequestBudget(10,60);
 public TokenController(JwtEncoder encoder,@Value("${app.security.user-password-hash:}") String userHash,@Value("${app.security.admin-password-hash:}") String adminHash){
   this.encoder=encoder;this.userHash=userHash;this.adminHash=adminHash;
 }
 public record Login(@NotBlank @Size(max=32) String username,@NotBlank @Size(max=72) String password){}
 public record Token(String accessToken,String tokenType,long expiresIn){}
 @PostMapping("/token") public Token token(@Valid @RequestBody Login login,jakarta.servlet.http.HttpServletRequest request){
   if(!budget.allow(request.getRemoteAddr())) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Too many login attempts");
   String role=switch(login.username()){case "user"->"USER";case "admin"->"ADMIN";default->"";};
   String hash=role.equals("ADMIN")?adminHash:role.equals("USER")?userHash:"";
   if(hash.isBlank()||!passwords.matches(login.password(),hash))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
   Instant now=Instant.now();
   JwtClaimsSet claims=JwtClaimsSet.builder().issuer("smart-warranty").subject(login.username()).issuedAt(now).expiresAt(now.plusSeconds(900)).claim("roles",List.of(role)).build();
   String jwt=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
   return new Token(jwt,"Bearer",900);
 }
}
