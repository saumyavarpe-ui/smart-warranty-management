package com.portfolio.warranty.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("ai")
public class OpenAiGateway implements AiGateway {
 private final ChatClient client;
 public OpenAiGateway(ChatClient.Builder builder) { this.client=builder.build(); }
 @Override public String answer(String system, String user) {
   return client.prompt().system(system).user(user).call().content();
 }
}
