package com.portfolio.warranty.ai;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
@org.springframework.security.test.context.support.WithMockUser(roles="ADMIN")
class WarrantyAiApiTest {
 @Autowired MockMvc mvc;
 @Test void disabledWithoutCredentials() throws Exception {
   mvc.perform(post("/api/ai/ask-policy").contentType("application/json").content("{\"question\":\"liquid damage\"}")).andExpect(status().isServiceUnavailable());
 }
 @Test void validatesInput() throws Exception {
   mvc.perform(post("/api/ai/chat").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
 }
}
