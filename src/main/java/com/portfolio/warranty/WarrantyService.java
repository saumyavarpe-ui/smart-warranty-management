package com.portfolio.warranty;
import java.time.LocalDate;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service public class WarrantyService {
 private final WarrantyRepository warranties; private final ClaimRepository claims;
 public WarrantyService(WarrantyRepository warranties, ClaimRepository claims){this.warranties=warranties;this.claims=claims;}
 public Warranty get(long id){return warranties.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Warranty not found"));}
 public List<Warranty> list(){return warranties.findAll();}
 public Warranty register(String name,String serial,LocalDate purchase,int months){Warranty w=new Warranty();w.productName=name;w.serialNumber=serial;w.purchaseDate=purchase;w.expiryDate=purchase.plusMonths(months);return warranties.save(w);}
 @Transactional public Claim claim(long id,String description){Warranty w=get(id);if(w.status(LocalDate.now()).equals("EXPIRED"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Warranty expired");Claim c=new Claim();c.warranty=w;c.description=description;return claims.save(c);}
 public List<Claim> claims(){return claims.findAll();}
 @Transactional public Claim resolve(long id,Claim.Status status){Claim c=claims.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Claim not found"));if(c.status!=Claim.Status.OPEN || status==Claim.Status.OPEN)throw new ResponseStatusException(HttpStatus.CONFLICT,"Invalid status transition");c.status=status;return claims.save(c);}
 public Map<String,Long> dashboard(){Map<String,Long> result=new LinkedHashMap<>();for(String s:List.of("ACTIVE","EXPIRING_SOON","EXPIRED"))result.put(s,0L);LocalDate today=LocalDate.now();for(Warranty w:list())result.merge(w.status(today),1L,Long::sum);return result;}
}
