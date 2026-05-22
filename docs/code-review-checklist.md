# Code Review Checklist

This checklist should be run before final deployment to ensure code quality.

## Automated Analysis

### SonarQube Analysis (Recommended)

```bash
# Run SonarQube with Docker
docker run -d --name sonarqube -p 9000:9000 sonarqube:community

# Wait for SonarQube to start (about 2 minutes)
# Access at http://localhost:9000 (admin/admin)

# Run analysis
cd backend
mvn sonar:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=your_token

# For Android
cd android
./gradlew sonarqube \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.login=your_token
```

### Alternative: Manual Analysis Tools

```bash
# Backend: SpotBugs
cd backend
mvn spotbugs:check

# Backend: Checkstyle
mvn checkstyle:check

# Backend: PMD
mvn pmd:check

# Android: Android Lint
cd android
./gradlew lint
```

## Manual Code Review Checklist

### 1. Code Organization

- [ ] Package structure is logical and consistent
- [ ] Classes are in appropriate packages
- [ ] No circular dependencies between packages
- [ ] Separation of concerns maintained (Controller -> Service -> Repository)

### 2. Unused Code

- [ ] No unused imports
  ```bash
  # Check with IDE or
  cd backend && mvn checkstyle:check
  ```

- [ ] No commented-out code blocks
- [ ] No unused methods or classes
- [ ] No unused variables or constants

### 3. Magic Numbers

- [ ] Extract all magic numbers to constants
  ```java
  // BAD
  Thread.sleep(30000);
  
  // GOOD
  private static final long CACHE_EXPIRY_MS = 30_000;
  Thread.sleep(CACHE_EXPIRY_MS);
  ```

- [ ] Extract magic strings to constants
  ```java
  // BAD
  @GetMapping("/api/videos")
  
  // GOOD
  private static final String API_VIDEOS = "/api/videos";
  @GetMapping(API_VIDEOS)
  ```

### 4. File Size Review

- [ ] Check files exceeding 300 lines
  ```bash
  # Backend
  find backend/src/main/java -name "*.java" -exec wc -l {} \; | sort -rn | head -10
  
  # Android
  find android/app/src/main -name "*.kt" -exec wc -l {} \; | sort -rn | head -10
  ```

- [ ] Refactor large files into smaller classes
- [ ] Extract reusable logic to utility classes

### 5. Logging

- [ ] Remove all debug logs in production code
  ```java
  // REMOVE these
  log.debug("Entering method xyz");
  log.debug("Variable value: {}", value);
  ```

- [ ] Use appropriate log levels:
  - `ERROR`: Exceptions, critical failures
  - `WARN`: Recoverable issues, deprecations
  - `INFO`: Important business events
  - `DEBUG`: Detailed info (dev only)

- [ ] No sensitive data in logs (passwords, API keys, PII)

### 6. Documentation

- [ ] All public classes have Javadoc/KDoc
  ```java
  /**
   * Service for managing video resources.
   *
   * @author Drama Platform Team
   */
  public class VideoService { }
  ```

- [ ] All public methods have documentation
- [ ] Complex logic has inline comments
- [ ] API endpoints documented with request/response examples

### 7. Error Handling

- [ ] All exceptions are handled appropriately
- [ ] No swallowed exceptions
  ```java
  // BAD
  try {
      // something
  } catch (Exception e) {
      // nothing
  }
  
  // GOOD
  try {
      // something
  } catch (Exception e) {
      log.error("Failed to process request", e);
      throw new BusinessException("Operation failed", e);
  }
  ```

- [ ] User-friendly error messages
- [ ] Proper HTTP status codes returned

### 8. Security

- [ ] No hardcoded credentials
- [ ] SQL injection not possible (use parameterized queries)
- [ ] XSS prevention in place
- [ ] CSRF protection enabled
- [ ] Rate limiting configured
- [ ] Input validation on all endpoints

### 9. Performance

- [ ] N+1 query issues addressed
- [ ] Database indexes on frequently queried columns
- [ ] Caching implemented where appropriate
- [ ] No blocking operations in reactive code
- [ ] Connection pooling configured

### 10. Testing

- [ ] All tests pass
  ```bash
  # Backend
  cd backend && mvn test
  
  # Android
  cd android && ./gradlew test
  ```

- [ ] Code coverage above 70%
  ```bash
  cd backend && mvn test jacoco:report
  ```

- [ ] Edge cases covered
- [ ] Error paths tested

## Findings Log

Document issues found and how they were fixed:

| Issue | File | Description | Resolution |
|-------|------|-------------|------------|
| Example | VideoService.java | Magic number for timeout | Extracted to constant TIMEOUT_MS = 30000 |
| | | | |
| | | | |
| | | | |

## Pre-Deployment Checklist

Before deploying, verify:

- [ ] All automated checks pass (SonarQube/Lint)
- [ ] All manual review items checked
- [ ] All tests pass
- [ ] No security vulnerabilities
- [ ] Documentation complete
- [ ] Performance tested under load
- [ ] Error handling verified

## Final Sign-Off

- Code Review Date: _______________
- Reviewer: _______________
- Backend Status: [ ] Pass [ ] Fail
- Android Status: [ ] Pass [ ] Fail
- Notes:
  ```
  ___________________________________________________________________
  ___________________________________________________________________
  ___________________________________________________________________
  ```
