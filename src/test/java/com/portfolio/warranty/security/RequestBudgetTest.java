package com.portfolio.warranty.security;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RequestBudgetTest {
 @Test void separatesUsersAndEnforcesLimit(){var b=new RequestBudget(2,60);assertTrue(b.allow("one"));assertTrue(b.allow("one"));assertFalse(b.allow("one"));assertTrue(b.allow("two"));}
}
