## slackのお天気ボット
## 画面イメージ
<img width="1197" height="637" alt="スクリーンショット 2025-09-30 17 58 18" src="https://github.com/user-attachments/assets/4dce4f01-f643-4095-b906-4a210b0f5ab8" />  
  
## 機能  
* /hello → Hello!と返信する。
* /weather (地名) で天気の詳細を返信する。
## 開発環境の立ち上げ
```
export SLACK_BOT_TOKEN='xoxb-...'
export SLACK_SIGNING_SECRET='...'
./gradlew clean bootRun
ngrok http 8080
```
