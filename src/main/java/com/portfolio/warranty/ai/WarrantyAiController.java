package com.portfolio.warranty.ai;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class WarrantyAiController {
 private final WarrantyAiService service;
 private final com.portfolio.warranty.security.AiBudget budget;
 public WarrantyAiController(WarrantyAiService service,com.portfolio.warranty.security.AiBudget budget){this.service=service;this.budget=budget;}
 public record Question(@NotBlank @Size(max=2000) String question) {}
 public record WarrantyQuestion(@NotNull @Positive Long warrantyId,@NotBlank @Size(max=2000) String question) {}
 public record Analysis(@NotNull @Positive Long warrantyId,@NotBlank @Size(max=2000) String description) {}
 @PostMapping("/chat") public WarrantyAiService.Answer chat(@Valid @RequestBody WarrantyQuestion r,java.security.Principal principal){budget.check(principal.getName());return service.chat(r.warrantyId(),r.question());}
 @PostMapping("/analyze-claim") public WarrantyAiService.Answer analyze(@Valid @RequestBody Analysis r,java.security.Principal principal){budget.check(principal.getName());return service.analyze(r.warrantyId(),r.description());}
 @PostMapping("/ask-policy") public WarrantyAiService.Answer policy(@Valid @RequestBody Question r,java.security.Principal principal){budget.check(principal.getName());return service.askPolicy(r.question());}
}
