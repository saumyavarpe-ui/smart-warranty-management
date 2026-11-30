package com.portfolio.warranty.security;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class SecurityApiTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;
 @DynamicPropertySource static void credentials(DynamicPropertyRegistry r){
   String hash=new BCryptPasswordEncoder().encode("test-only-password");
   r.add("app.security.user-password-hash",()->hash);
   r.add("app.security.admin-password-hash",()->hash);
   r.add("app.security.ai-requests-per-minute",()->2);
 }
 String token(String username) throws Exception{
   String body=mapper.writeValueAsString(java.util.Map.of("username",username,"password","test-only-password"));
   return mapper.readTree(mvc.perform(post("/api/auth/token").contentType("application/json").content(body)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("accessToken").asText();
 }
 @Test void unauthenticatedAndInvalidToken() throws Exception{
   mvc.perform(get("/api/warranties")).andExpect(status().isUnauthorized());
   mvc.perform(get("/api/warranties").header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
 }
 @Test void roleAndRateLimit() throws Exception{
   String user="Bearer "+token("user");String admin="Bearer "+token("admin");
   mvc.perform(get("/api/warranties").header("Authorization",user)).andExpect(status().isOk());
   mvc.perform(get("/api/dashboard").header("Authorization",user)).andExpect(status().isForbidden());
   mvc.perform(get("/api/dashboard").header("Authorization",admin)).andExpect(status().isOk());
   for(int i=0;i<2;i++)mvc.perform(post("/api/ai/ask-policy").header("Authorization",user).contentType("application/json").content("{\"question\":\"liquid damage\"}")).andExpect(status().isServiceUnavailable());
   mvc.perform(post("/api/ai/ask-policy").header("Authorization",user).contentType("application/json").content("{\"question\":\"liquid damage\"}")).andExpect(status().isTooManyRequests());
 }
 @Test void invalidLogin() throws Exception{
   mvc.perform(post("/api/auth/token").contentType("application/json").content("{\"username\":\"user\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
 }
}
