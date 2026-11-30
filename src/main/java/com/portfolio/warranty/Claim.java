package com.portfolio.warranty;
import jakarta.persistence.*;
@Entity public class Claim {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Warranty warranty;
 @Column(length=1000,nullable=false) public String description;
 @Enumerated(EnumType.STRING) public Status status=Status.OPEN;
 public enum Status { OPEN, APPROVED, REJECTED }
}
