package com.portfolio.warranty;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity public class Warranty {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String productName;
 @Column(nullable=false,unique=true) public String serialNumber;
 public LocalDate purchaseDate;
 public LocalDate expiryDate;
 public String status(LocalDate today) { return today.isAfter(expiryDate) ? "EXPIRED" : !today.plusDays(30).isBefore(expiryDate) ? "EXPIRING_SOON" : "ACTIVE"; }
}
