package com.portfolio.warranty;
import java.time.LocalDate;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api") public class WarrantyController {
 private final WarrantyService service; public WarrantyController(WarrantyService service){this.service=service;}
 public record Registration(@NotBlank @Size(max=255) String productName,@NotBlank @Size(max=255) String serialNumber,@NotNull @PastOrPresent LocalDate purchaseDate,@Min(1) @Max(120) int warrantyMonths){}
 public record ClaimRequest(@NotBlank @Size(max=1000) String description){}
 public record Resolution(@NotNull Claim.Status status){}
 public record WarrantyView(Long id,String productName,String serialNumber,LocalDate purchaseDate,LocalDate expiryDate,String status){static WarrantyView of(Warranty w){return new WarrantyView(w.id,w.productName,w.serialNumber,w.purchaseDate,w.expiryDate,w.status(LocalDate.now()));}}
 @PostMapping("/warranties") @ResponseStatus(HttpStatus.CREATED) public WarrantyView register(@Valid @RequestBody Registration r){return WarrantyView.of(service.register(r.productName(),r.serialNumber(),r.purchaseDate(),r.warrantyMonths()));}
 @GetMapping("/warranties") public List<WarrantyView> list(){return service.list().stream().map(WarrantyView::of).toList();}
 @GetMapping("/warranties/{id}") public WarrantyView get(@PathVariable long id){return WarrantyView.of(service.get(id));}
 @PostMapping("/warranties/{id}/claims") @ResponseStatus(HttpStatus.CREATED) public Claim claim(@PathVariable long id,@Valid @RequestBody ClaimRequest r){return service.claim(id,r.description());}
 @GetMapping("/claims") public List<Claim> claims(){return service.claims();}
 @PatchMapping("/claims/{id}") public Claim resolve(@PathVariable long id,@Valid @RequestBody Resolution r){return service.resolve(id,r.status());}
 @GetMapping("/dashboard") public Map<String,Long> dashboard(){return service.dashboard();}
}
