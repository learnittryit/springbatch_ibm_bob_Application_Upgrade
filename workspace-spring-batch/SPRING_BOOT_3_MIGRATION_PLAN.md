# Spring Boot 3 Migration Plan - Detailed Guide

## Overview
Migrating from Spring Boot 2.7.5 to Spring Boot 3.2.x (latest stable version)

---

## 1. POM.XML Changes

### Current Configuration:
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>2.7.5</version>
</parent>
<properties>
    <java.version>11</java.version>
</properties>
```

### New Configuration:
```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>
<properties>
    <java.version>17</java.version>
</properties>
```

**Changes:**
- Spring Boot version: `2.7.5` → `3.2.5` (latest stable 3.2.x)
- Java version: `11` → `17` (minimum requirement)
- All dependencies will be automatically updated via parent POM

**Dependencies Status:**
- ✅ `spring-boot-starter-batch` - Compatible
- ✅ `spring-boot-starter-data-jpa` - Compatible
- ✅ `spring-boot-devtools` - Compatible
- ✅ `h2` - Compatible (auto-updated to 2.x)
- ✅ `lombok` - Compatible
- ✅ `spring-boot-starter-test` - Compatible
- ✅ `spring-batch-test` - Compatible

---

## 2. Entity Class Changes (Jakarta EE Migration)

### File: `src/main/java/com/spring/batch/app/entity/Student.java`

**Current Imports:**
```java
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
```

**New Imports:**
```java
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
```

**Change:** Replace all `javax.persistence.*` with `jakarta.persistence.*`

---

## 3. Spring Batch Configuration Changes (MAJOR)

### File: `src/main/java/com/spring/batch/app/config/SpringBatchConfig.java`

#### 3.1 Deprecated APIs to Remove:
- ❌ `JobBuilderFactory` (deprecated in Spring Batch 5)
- ❌ `StepBuilderFactory` (deprecated in Spring Batch 5)

#### 3.2 New APIs to Use:
- ✅ `JobRepository` (injected directly)
- ✅ `PlatformTransactionManager` (injected directly)
- ✅ `JobBuilder` (new constructor-based approach)
- ✅ `StepBuilder` (new constructor-based approach)

### Current Code Structure:
```java
@Autowired
private JobBuilderFactory jobBuilderFactory;

@Autowired
private StepBuilderFactory stepBuilderFactory;

@Bean
public Job writeStudentDataIntoSqlDb() {
    JobBuilder jobBuilder = jobBuilderFactory.get("STUDENT_JOB");
    // ...
}

@Bean
public Step getFirstStep() {
    StepBuilder stepBuilder = stepBuilderFactory.get("getFirstStep");
    // ...
}
```

### New Code Structure:
```java
@Autowired
private JobRepository jobRepository;

@Autowired
private PlatformTransactionManager transactionManager;

@Bean
public Job writeStudentDataIntoSqlDb(JobRepository jobRepository) {
    return new JobBuilder("STUDENT_JOB", jobRepository)
            .incrementer(new RunIdIncrementer())
            .listener(listener())
            .flow(getFirstStep(jobRepository, transactionManager))
            .end()
            .build();
}

@Bean
public Step getFirstStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
    return new StepBuilder("getFirstStep", jobRepository)
            .<Student, Student>chunk(3, transactionManager)
            .reader(jsonItemReader())
            .processor(processor())
            .writer(writer())
            .build();
}
```

**Key Changes:**
1. Remove `@Autowired` fields for deprecated factories
2. Add `JobRepository` and `PlatformTransactionManager` as method parameters
3. Use `new JobBuilder(name, jobRepository)` instead of `jobBuilderFactory.get(name)`
4. Use `new StepBuilder(name, jobRepository)` instead of `stepBuilderFactory.get(name)`
5. Update chunk method: `.chunk(3)` → `.<Student, Student>chunk(3, transactionManager)`
6. Simplify job building: remove intermediate variables

---

## 4. Application Properties Changes

### File: `src/main/resources/application.properties`

**Current:**
```properties
spring.jpa.defer-datasource-initialization = true
spring.h2.console.enabled=true
spring.sql.init.platform=h2
spring.datasource.url=jdbc:h2:mem:todo
spring.datasource.username=sa
spring.datasource.password=
```

**Recommended Updates:**
```properties
# JPA Configuration
spring.jpa.defer-datasource-initialization=true
spring.jpa.hibernate.ddl-auto=create-drop

# H2 Console
spring.h2.console.enabled=true

# Datasource
spring.datasource.url=jdbc:h2:mem:todo
spring.datasource.username=sa
spring.datasource.password=
spring.datasource.driver-class-name=org.h2.Driver

# SQL Initialization (Spring Boot 3 compatible)
spring.sql.init.mode=always
```

**Changes:**
- Remove `spring.sql.init.platform` (deprecated)
- Add `spring.sql.init.mode=always` (new property)
- Add explicit driver class name
- Add hibernate ddl-auto for clarity

---

## 5. Files That DON'T Need Changes

### ✅ No Changes Required:
1. **`WorkspaceSpringBatchApplication.java`**
   - Standard Spring Boot entry point
   - No deprecated APIs used

2. **`StudentItemProcessor.java`**
   - Implements `ItemProcessor<Student, Student>`
   - No javax/jakarta imports
   - No deprecated APIs

3. **`JobCompletionNotificationListener.java`**
   - Implements `JobExecutionListener`
   - No javax/jakarta imports
   - No deprecated APIs

4. **`StudentRepo.java`**
   - Extends `CrudRepository`
   - No changes needed (Spring Data JPA handles migration)

5. **`data.json`**
   - Static data file
   - No changes needed

---

## 6. Migration Steps Summary

### Step-by-Step Execution Order:

1. **Update pom.xml**
   - Change Spring Boot version to 3.3.0
   - Change Java version to 17
   - Maven will auto-update all dependencies

2. **Update Student.java**
   - Replace `javax.persistence.*` with `jakarta.persistence.*`

3. **Update SpringBatchConfig.java**
   - Remove `JobBuilderFactory` and `StepBuilderFactory` autowired fields
   - Add `JobRepository` and `PlatformTransactionManager` autowired fields
   - Refactor `writeStudentDataIntoSqlDb()` method with new JobBuilder API
   - Refactor `getFirstStep()` method with new StepBuilder API
   - Update chunk configuration with transaction manager

4. **Update application.properties**
   - Replace deprecated properties
   - Add new Spring Boot 3 compatible properties

5. **Test the application**
   - Run `mvn clean install`
   - Start the application
   - Verify batch job executes successfully

---

## 7. Potential Issues & Solutions

### Issue 1: Java Version Mismatch
**Problem:** System has Java 11 installed
**Solution:** Install Java 17 or higher (OpenJDK 17 recommended)

### Issue 2: IDE Not Recognizing Jakarta Imports
**Problem:** IDE shows red underlines for jakarta.* imports
**Solution:** 
- Reload Maven project
- Invalidate caches and restart IDE
- Ensure IDE is using Java 17

### Issue 3: H2 Console Not Accessible
**Problem:** H2 console returns 404
**Solution:** 
- Verify `spring.h2.console.enabled=true`
- Access via: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:todo`

### Issue 4: Batch Job Not Starting
**Problem:** Job doesn't execute on startup
**Solution:**
- Spring Batch 5 requires explicit job launching
- Add `spring.batch.job.enabled=true` to properties
- Or implement `CommandLineRunner` to trigger job

---

## 8. Testing Checklist

After migration, verify:

- [ ] Application starts without errors
- [ ] H2 database initializes correctly
- [ ] Batch job `STUDENT_JOB` executes
- [ ] JSON file is read successfully (5 student records)
- [ ] StudentItemProcessor logs appear in console
- [ ] Data is written to H2 database
- [ ] Job completion listener callbacks execute
- [ ] H2 console is accessible
- [ ] Student table contains 5 records
- [ ] No deprecation warnings in logs

---

## 9. Rollback Plan

If migration fails:

1. Revert `pom.xml` to Spring Boot 2.7.5
2. Revert `Student.java` to javax.persistence imports
3. Revert `SpringBatchConfig.java` to use JobBuilderFactory/StepBuilderFactory
4. Revert `application.properties` changes
5. Run `mvn clean install` to restore dependencies

---

## 10. Benefits of Spring Boot 3 Migration

1. **Performance Improvements**
   - Native compilation support with GraalVM
   - Faster startup times
   - Reduced memory footprint

2. **Modern Java Features**
   - Java 17+ features (records, pattern matching, etc.)
   - Virtual threads support (Java 21+)

3. **Jakarta EE 9+ Support**
   - Industry standard namespace
   - Better long-term support

4. **Spring Batch 5 Improvements**
   - Simplified configuration API
   - Better job parameter handling
   - Improved observability

5. **Security Updates**
   - Latest security patches
   - Extended support lifecycle

---

## 11. Estimated Migration Time

- **Code Changes:** 30-45 minutes
- **Testing:** 15-30 minutes
- **Total:** ~1 hour

**Complexity:** Medium (due to Spring Batch API changes)

---

## 12. Next Steps

Once you approve this plan, I will:

1. Switch to Code mode
2. Implement all changes sequentially
3. Verify each change before proceeding
4. Provide testing instructions
5. Document any issues encountered

Would you like me to proceed with the implementation?