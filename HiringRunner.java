package com.example.bfh.service;

import com.example.bfh.config.AppProps;
import com.example.bfh.dto.GenerateWebhookRequest;
import com.example.bfh.dto.GenerateWebhookResponse;
import com.example.bfh.dto.SubmitRequest;
import com.example.bfh.model.Submission;
import com.example.bfh.repo.SubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;

@Component
public class HiringRunner implements ApplicationRunner {
  private static final Logger log = LoggerFactory.getLogger(HiringRunner.class);

  private final AppProps props;
  private final SubmissionRepository repo;
  private final WebClient webClient;

  public HiringRunner(AppProps props, SubmissionRepository repo) {
    this.props = props;
    this.repo = repo;
    this.webClient = WebClient.builder()
        .baseUrl(props.getBaseUrl())
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .build();
  }

  @Override
  public void run(ApplicationArguments args) {
    try {
      // 1) Generate webhook + token (Step 1/2) :contentReference[oaicite:9]{index=9}
      var req = new GenerateWebhookRequest(
          props.getCandidate().getName(),
          props.getCandidate().getRegNo(),
          props.getCandidate().getEmail()
      );

      GenerateWebhookResponse resp = webClient.post()
          .uri(props.getGenerateWebhookPath())
          .bodyValue(req)
          .retrieve()
          .bodyToMono(GenerateWebhookResponse.class)
          .block();

      if (resp == null || !StringUtils.hasText(resp.getWebhook()) || !StringUtils.hasText(resp.getAccessToken())) {
        throw new IllegalStateException("Failed to get webhook or accessToken from API");
      }
      log.info("Webhook received: {}", resp.getWebhook());

      // 2) Decide which question bucket (odd/even last two digits) (Step 3) :contentReference[oaicite:10]{index=10}
      String reg = props.getCandidate().getRegNo();
      String last2 = reg.replaceAll("\\D", "");
      last2 = last2.length() >= 2 ? last2.substring(last2.length()-2) : last2;
      int n = last2.isEmpty() ? 0 : Integer.parseInt(last2);
      boolean odd = (n % 2) == 1;
      String questionBucket = odd ? "ODD_Q1" : "EVEN_Q2";
      log.info("RegNo last2='{}' => {}", last2, questionBucket);

      // (Optional) Log the reference question links for your convenience only.
      if (odd) {
        log.info("Use Question 1 link (odd): https://drive.google.com/file/d/1IeSI6l6KoSQAFfRihIT9tEDICtoz-G_/view?usp=sharing");
      } else {
        log.info("Use Question 2 link (even): https://drive.google.com/file/d/143MR5cLFrlNEuHzzWJ5RHnEW_uijuM9X/view?usp=sharing");
      }

      // 3) "Solve" the SQL and persist. Here we load from resources/solution.sql
      String sql = loadSolutionSql(props.getSolutionFile());
      if (!StringUtils.hasText(sql)) {
        throw new IllegalStateException("solution.sql is empty. Put your final SQL query there.");
      }

      Submission s = new Submission();
      s.setRegNo(reg);
      s.setFinalQuery(sql);
      s.setWebhookUrl(resp.getWebhook());
      s.setAccessToken(resp.getAccessToken());
      s.setQuestionBucket(questionBucket);
      s.setSubmittedAt(OffsetDateTime.now());
      s.setSubmittedOk(false);
      s = repo.save(s);

      // 4) Submit to webhook using JWT in Authorization header (Step 4 + Requirement) :contentReference[oaicite:11]{index=11}
      String authValue = props.getAuth().getPrefix() + resp.getAccessToken();

      // The brief shows submission to a fixed test URL. We'll POST there (body has finalQuery),
      // but if you'd rather use the exact webhook URL returned, swap to 'resp.getWebhook()'.
      SubmitRequest submitBody = new SubmitRequest(sql);

      // If the brief’s Step 4 fixed path must be used:
      boolean useFixedSubmitPath = true;

      Mono<Void> submitMono = (useFixedSubmitPath
          ? webClient.post().uri(props.getSubmitPath())
          : WebClient.create().post().uri(resp.getWebhook()))
          .header(props.getAuth().getHeaderName(), authValue)
          .contentType(MediaType.APPLICATION_JSON)
          .bodyValue(submitBody)
          .retrieve()
          .bodyToMono(String.class)
          .doOnNext(body -> log.info("Submission response body: {}", body))
          .then();

      submitMono.block();
      s.setSubmittedOk(true);
      repo.save(s);
      log.info("Submission completed successfully.");

    } catch (Exception e) {
      log.error("Hiring flow failed: {}", e.getMessage(), e);
    }
  }

  private String loadSolutionSql(String resourceName) throws Exception {
    Path path = Path.of("src","main","resources", resourceName);
    if (Files.exists(path)) {
      return Files.readString(path, StandardCharsets.UTF_8).trim();
    }
    // fallback to classpath if running from jar
    try (var in = getClass().getClassLoader().getResourceAsStream(resourceName)) {
      if (in == null) return null;
      return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
    }
  }
}
