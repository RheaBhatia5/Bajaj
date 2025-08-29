package com.example.bfh.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProps {
  private String baseUrl;
  private String generateWebhookPath;
  private String submitPath;
  private Candidate candidate = new Candidate();
  private Auth auth = new Auth();
  private String solutionFile;

  public static class Candidate {
    @NotBlank private String name;
    @NotBlank private String regNo;
    @NotBlank private String email;
    // getters/setters
    public String getName(){return name;}
    public void setName(String v){name=v;}
    public String getRegNo(){return regNo;}
    public void setRegNo(String v){regNo=v;}
    public String getEmail(){return email;}
    public void setEmail(String v){email=v;}
  }
  public static class Auth {
    private String headerName = "Authorization";
    private String prefix = "";
    // getters/setters
    public String getHeaderName(){return headerName;}
    public void setHeaderName(String v){headerName=v;}
    public String getPrefix(){return prefix;}
    public void setPrefix(String v){prefix=v;}
  }

  // getters/setters
  public String getBaseUrl(){return baseUrl;}
  public void setBaseUrl(String v){baseUrl=v;}
  public String getGenerateWebhookPath(){return generateWebhookPath;}
  public void setGenerateWebhookPath(String v){generateWebhookPath=v;}
  public String getSubmitPath(){return submitPath;}
  public void setSubmitPath(String v){submitPath=v;}
  public Candidate getCandidate(){return candidate;}
  public void setCandidate(Candidate c){candidate=c;}
  public Auth getAuth(){return auth;}
  public void setAuth(Auth a){auth=a;}
  public String getSolutionFile(){return solutionFile;}
  public void setSolutionFile(String v){solutionFile=v;}
}
