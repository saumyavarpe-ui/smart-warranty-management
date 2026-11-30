package com.portfolio.warranty.ai;
import com.portfolio.warranty.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class WarrantyAiServiceTest {
 @SuppressWarnings("unchecked")
 private ObjectProvider<AiGateway> provider(AiGateway gateway) {
   ObjectProvider<AiGateway> p=mock(ObjectProvider.class); when(p.getIfAvailable()).thenReturn(gateway); return p;
 }
 @Test void retrievesExclusions(){assertEquals("P2",new PolicyRetriever().retrieve("liquid damage").get(0).id());}
 @Test void groundsAnswerInBackendAndPolicy(){
   WarrantyService warranties=mock(WarrantyService.class);
   Warranty w=new Warranty(); w.expiryDate=LocalDate.now().plusDays(90); when(warranties.get(1L)).thenReturn(w);
   AiGateway gateway=mock(AiGateway.class);
   when(gateway.answer(anyString(),contains("Backend warranty status: ACTIVE"))).thenReturn("Inspection required [P2]");
   var service=new WarrantyAiService(warranties,new PolicyRetriever(),provider(gateway));
   var result=service.analyze(1L,"liquid damage");
   assertEquals("ACTIVE",result.warrantyStatus());assertEquals("P2",result.sources().get(0).id());
   verify(gateway).answer(contains("Never approve"),contains("P2:"));
 }
 @Test void unknownPolicyDoesNotCallModel(){
   AiGateway gateway=mock(AiGateway.class);
   var service=new WarrantyAiService(mock(WarrantyService.class),new PolicyRetriever(),provider(gateway));
   assertTrue(service.askPolicy("xyzzy").sources().isEmpty());verifyNoInteractions(gateway);
 }
 @Test void disabledReturns503(){
   var service=new WarrantyAiService(mock(WarrantyService.class),new PolicyRetriever(),provider(null));
   assertEquals(503,assertThrows(ResponseStatusException.class,()->service.askPolicy("liquid damage")).getStatusCode().value());
 }
 @Test void providerFailureReturns502(){
   AiGateway gateway=mock(AiGateway.class);when(gateway.answer(anyString(),anyString())).thenThrow(new IllegalStateException());
   var service=new WarrantyAiService(mock(WarrantyService.class),new PolicyRetriever(),provider(gateway));
   assertEquals(502,assertThrows(ResponseStatusException.class,()->service.askPolicy("liquid damage")).getStatusCode().value());
 }
}
