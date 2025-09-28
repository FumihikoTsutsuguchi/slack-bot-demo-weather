// com.example.slack_bolt_demo.config.SlackConfig
package com.example.slack_bolt_demo.config;

import com.example.slack_bolt_demo.weather.WeatherService;
import com.slack.api.bolt.App;
import com.slack.api.bolt.AppConfig;
import com.slack.api.methods.response.chat.ChatPostMessageResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SlackConfig {

  @Bean
  public App slackApp(
      @Value("${slack.bot-token}") String botToken,
      @Value("${slack.signing-secret}") String signingSecret,
      WeatherService weather
  ) {
    AppConfig config = new AppConfig();
    config.setSingleTeamBotToken(botToken);   // xoxb-...
    config.setSigningSecret(signingSecret);   // Signing Secret
    App app = new App(config);

    // Slash Command: /hello
    app.command("/hello", (req, ctx) -> ctx.ack("Hello!"));

    app.command("/weather", (req, ctx) -> {
      String text = req.getPayload().getText();
      // まず 3 秒以内に即時応答（エフェメラル）
      var res = ctx.ack(":mag: 検索中… `" + (text == null ? "" : text) + "`");

      // 非同期で取得 → チャンネルに投稿
      weather.fetchCurrentWeather(text).subscribe(message -> {
          try {
              ChatPostMessageResponse post = ctx.client().chatPostMessage(r -> r
                  .channel(req.getPayload().getChannelId())
                  .text(message));
              if (!post.isOk()) {
                  ctx.logger.error("chat.postMessage error: {}", post.getError());
              }
          } catch (Exception e) {
              ctx.logger.error("postMessage failed", e);
          }
      });

      return res;
    });


    return app;
  }
}