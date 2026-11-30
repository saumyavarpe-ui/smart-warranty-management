package com.portfolio.warranty.security;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Component
public class AiBudget {
 private final RequestBudget perUser;
 private final RequestBudget global;
 public AiBudget(@Value("${app.security.ai-requests-per-minute:10}") int limit,@Value("${app.security.ai-global-per-minute:30}") int total){perUser=new RequestBudget(limit,60);global=new RequestBudget(total,60);}
 public void check(String subject){if(!perUser.allow(subject)||!global.allow("all"))throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"AI request budget exceeded; retry in up to 60 seconds");}
}
