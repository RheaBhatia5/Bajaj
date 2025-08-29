# BFH Java Spring Boot – Auto Submitter

## Prereqs
- Java 17+
- Maven 3.9+

## Configure
Edit `src/main/resources/application.yml`:
- `app.candidate.name`, `app.candidate.regNo`, `app.candidate.email`
- Put final SQL into `src/main/resources/solution.sql`

## Build
mvn -q -DskipTests package

## Run (local)
java -jar target/bfh-java-solution-1.0.0.jar

## What it does
1. POST to `/hiring/generateWebhook/JAVA` with your details (gets `webhook` + `accessToken`). :contentReference[oaicite:12]{index=12}  
2. Chooses question bucket (odd=Q1, even=Q2). :contentReference[oaicite:13]{index=13}  
3. Reads `solution.sql`, stores it in H2.  
4. POSTs `{ "finalQuery": "<SQL>" }` to `/hiring/testWebhook/JAVA` with `Authorization: <accessToken>`. :contentReference[oaicite:14]{index=14}  

> If the judge requires posting to the provided **webhook URL** instead of the fixed test path, set `useFixedSubmitPath=false` in `HiringRunner`.

## H2 console (optional)
Add to `application.yml` if you want:
