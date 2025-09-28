// com.example.slack_bolt_demo.config.SlackConfig
package com.example.slack_bolt_demo.config;

import com.slack.api.bolt.App;
import com.slack.api.bolt.AppConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SlackConfig {

  @Bean
  public App slackApp(
      @Value("${slack.bot-token}") String botToken,
      @Value("${slack.signing-secret}") String signingSecret
  ) {
    AppConfig config = new AppConfig();
    config.setSingleTeamBotToken(botToken);   // xoxb-...
    config.setSigningSecret(signingSecret);   // Signing Secret
    App app = new App(config);

    // Slash Command: /hello
    app.command("/hello", (req, ctx) -> ctx.ack("What's up?"));

    return app;
  }
}