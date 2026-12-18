package ru.vrtourney.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ContentRulesTest {
 @Test void screensUntrustedText(){
   assertTrue(ContentRules.safe("VR tournament championship"));
   assertFalse(ContentRules.safe("<script>alert(1)</script>"));
   assertFalse(ContentRules.safe("javascript:alert(1)"));
   assertFalse(ContentRules.safe("https://evil.example"));
   assertTrue(ContentRules.tournament("VR tournament"));
   assertFalse(ContentRules.tournament("VR headset review"));
   assertTrue(ImportService.allowedLink("https://www.uploadvr.com/example"));
   assertFalse(ImportService.allowedLink("https://www.uploadvr.com.evil.example/example"));
   assertFalse(ImportService.allowedLink("http://www.uploadvr.com/example"));
 }
}
