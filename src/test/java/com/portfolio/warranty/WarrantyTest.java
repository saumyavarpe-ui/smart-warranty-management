package com.portfolio.warranty;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class WarrantyTest {
 @Test void statusBoundaries(){Warranty w=new Warranty();w.expiryDate=LocalDate.of(2026,12,31);assertEquals("ACTIVE",w.status(w.expiryDate.minusDays(31)));assertEquals("EXPIRING_SOON",w.status(w.expiryDate.minusDays(30)));assertEquals("EXPIRING_SOON",w.status(w.expiryDate));assertEquals("EXPIRED",w.status(w.expiryDate.plusDays(1)));}
}
