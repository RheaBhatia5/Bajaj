package com.example.bfh.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
public class Submission {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String regNo;
  @Column(length = 4000)
  private String finalQuery;
  private String webhookUrl;
  private String accessToken;
  private OffsetDateTime submittedAt;
  private boolean submittedOk;
  private String questionBucket; // "ODD_Q1" or "EVEN_Q2"

  // getters/setters
  public Long getId(){return id;}
  public void setId(Long v){id=v;}
  public String getRegNo(){return regNo;}
  public void setRegNo(String v){regNo=v;}
  public String getFinalQuery(){return finalQuery;}
  public void setFinalQuery(String v){finalQuery=v;}
  public String getWebhookUrl(){return webhookUrl;}
  public void setWebhookUrl(String v){webhookUrl=v;}
  public String getAccessToken(){return accessToken;}
  public void setAccessToken(String v){accessToken=v;}
  public OffsetDateTime getSubmittedAt(){return submittedAt;}
  public void setSubmittedAt(OffsetDateTime v){submittedAt=v;}
  public boolean isSubmittedOk(){return submittedOk;}
  public void setSubmittedOk(boolean v){submittedOk=v;}
  public String getQuestionBucket(){return questionBucket;}
  public void setQuestionBucket(String v){questionBucket=v;}
}
