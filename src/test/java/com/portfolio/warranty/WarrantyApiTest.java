package com.portfolio.warranty;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
@org.springframework.security.test.context.support.WithMockUser(roles="ADMIN")
class WarrantyApiTest {
 @Autowired MockMvc mvc;
 @Autowired ObjectMapper mapper;
 @Test void lifecycle() throws Exception {
 String body=mapper.writeValueAsString(new WarrantyController.Registration("Laptop","TEST-001",LocalDate.now(),12));
 String response=mvc.perform(post("/api/warranties").contentType("application/json").content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("ACTIVE")).andReturn().getResponse().getContentAsString();
 long id=mapper.readTree(response).get("id").asLong();
 mvc.perform(get("/api/warranties/"+id)).andExpect(status().isOk());
 mvc.perform(post("/api/warranties").contentType("application/json").content(body)).andExpect(status().isConflict());
 String claim=mvc.perform(post("/api/warranties/"+id+"/claims").contentType("application/json").content("{\"description\":\"Screen issue\"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
 long claimId=mapper.readTree(claim).get("id").asLong();
 mvc.perform(patch("/api/claims/"+claimId).contentType("application/json").content("{\"status\":\"APPROVED\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
 mvc.perform(get("/api/dashboard")).andExpect(status().isOk()).andExpect(jsonPath("$.ACTIVE").value(1));
 mvc.perform(post("/api/warranties").contentType("application/json").content("{}")).andExpect(status().isBadRequest());
 }
}
