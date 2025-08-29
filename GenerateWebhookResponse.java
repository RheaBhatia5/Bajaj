package com.example.bfh.dto;

public class GenerateWebhookResponse {
  private String webhook;      // returned URL to submit answer :contentReference[oaicite:7]{index=7}
  private String accessToken;  // JWT for Authorization header :contentReference[oaicite:8]{index=8}

  public String getWebhook(){return webhook;}
  public void setWebhook(String v){webhook=v;}
  public String getAccessToken(){return accessToken;}
  public void setAccessToken(String v){accessToken=v;}
}
