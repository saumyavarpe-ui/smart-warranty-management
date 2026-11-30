package com.portfolio.warranty.ai;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class WarrantyAiController {
 private final WarrantyAiService service;
 public WarrantyAiController(WarrantyAiService service){this.service=service;}
 public record Question(@NotBlank @Size(max=2000) String question) {}
 public record WarrantyQuestion(@NotNull @Positive Long warrantyId,@NotBlank @Size(max=2000) String question) {}
 public record Analysis(@NotNull @Positive Long warrantyId,@NotBlank @Size(max=2000) String description) {}
 @PostMapping("/chat") public WarrantyAiService.Answer chat(@Valid @RequestBody WarrantyQuestion r){return service.chat(r.warrantyId(),r.question());}
 @PostMapping("/analyze-claim") public WarrantyAiService.Answer analyze(@Valid @RequestBody Analysis r){return service.analyze(r.warrantyId(),r.description());}
 @PostMapping("/ask-policy") public WarrantyAiService.Answer policy(@Valid @RequestBody Question r){return service.askPolicy(r.question());}
}
