package com.portfolio.warranty.ai;

import java.util.*;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/** Small, deterministic lexical retriever for the fictional demo policy. */
@Component
public class PolicyRetriever {
 public record Passage(String id, String text) {}
 private static final List<Passage> POLICY = List.of(
   new Passage("P1", "Coverage: manufacturing defects and hardware failures during the registered warranty period may qualify after inspection."),
   new Passage("P2", "Exclusions: accidental drops, liquid damage, misuse, unauthorized repair and normal wear are excluded."),
   new Passage("P3", "Claims: submit an issue description, purchase invoice and product serial number. Inspection is required before approval."),
   new Passage("P4", "Expiry: the purchase date plus registered warranty months determines expiry. The expiry date is inclusive; expired warranties cannot receive new claims."),
   new Passage("P5", "Software issues: software configuration and third-party applications are not covered by this sample hardware policy.")
 );
 private static final Set<String> STOP = Set.of("the","a","an","is","my","can","i","of","to","and","what","how","do","for","in","it","be","are","with","does","on","me","please","will");
 private Set<String> tokens(String text) {
   Set<String> result = new HashSet<>();
   for(String token: Pattern.compile("[^a-z0-9]+").split(text.toLowerCase(Locale.ROOT))) {
     if(token.length()>1 && !STOP.contains(token)) result.add(token);
   }
   return result;
 }
 private int score(Set<String> query, Passage p) {
   Set<String> words=tokens(p.text()); words.retainAll(query); return words.size();
 }
 public List<Passage> retrieve(String question) {
   Set<String> query=tokens(question);
   return POLICY.stream().filter(p->score(query,p)>0)
     .sorted(Comparator.comparingInt((Passage p)->score(query,p)).reversed().thenComparing(Passage::id))
     .limit(3).toList();
 }
}
