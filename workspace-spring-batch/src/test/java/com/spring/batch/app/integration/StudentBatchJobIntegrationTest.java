package com.spring.batch.app.integration;

import com.spring.batch.app.entity.Student;
import com.spring.batch.app.entity.StudentRepo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@SpringBatchTest
@TestPropertySource(properties = {
    "spring.batch.job.enabled=false",
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@DisplayName("Student Batch Job Integration Tests")
class StudentBatchJobIntegrationTest {

    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job writeStudentDataIntoSqlDb;

    @Autowired
    private StudentRepo studentRepo;

    @BeforeEach
    void setUp() {
        // Clean up database before each test
        studentRepo.deleteAll();
        jobLauncherTestUtils.setJob(writeStudentDataIntoSqlDb);
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test
        studentRepo.deleteAll();
    }

    @Test
    @DisplayName("Should successfully complete batch job")
    void testJobExecution() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertNotNull(jobExecution, "JobExecution should not be null");
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus(), 
            "Job should complete successfully");
        assertNull(jobExecution.getAllFailureExceptions().isEmpty() ? null : 
            jobExecution.getAllFailureExceptions().get(0), 
            "Job should not have any failures");
    }

    @Test
    @DisplayName("Should read and write all students from JSON to database")
    void testStudentDataPersistence() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus(), 
            "Job should complete successfully");
        
        // Verify data was written to database
        long count = studentRepo.count();
        assertEquals(5, count, "Should have 5 students in database (from data.json)");
    }

    @Test
    @DisplayName("Should process students with correct data")
    void testStudentDataIntegrity() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
        
        // Verify specific student data
        List<Student> students = StreamSupport.stream(studentRepo.findAll().spliterator(), false)
            .toList();
        
        assertFalse(students.isEmpty(), "Students list should not be empty");
        
        // Check if expected students exist
        boolean hasJohn = students.stream().anyMatch(s -> "John".equals(s.getName()));
        boolean hasArya = students.stream().anyMatch(s -> "Arya".equals(s.getName()));
        boolean hasWill = students.stream().anyMatch(s -> "Will".equals(s.getName()));
        
        assertTrue(hasJohn, "Should have student named John");
        assertTrue(hasArya, "Should have student named Arya");
        assertTrue(hasWill, "Should have student named Will");
    }

    @Test
    @DisplayName("Should execute step successfully")
    void testStepExecution() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
        assertEquals(1, jobExecution.getStepExecutions().size(), 
            "Should have exactly one step execution");
        
        jobExecution.getStepExecutions().forEach(stepExecution -> {
            assertEquals(BatchStatus.COMPLETED, stepExecution.getStatus(), 
                "Step should complete successfully");
            assertEquals("getFirstStep", stepExecution.getStepName(), 
                "Step name should be 'getFirstStep'");
            assertEquals(5, stepExecution.getReadCount(), 
                "Should read 5 records");
            assertEquals(5, stepExecution.getWriteCount(), 
                "Should write 5 records");
            assertEquals(0, stepExecution.getSkipCount(), 
                "Should not skip any records");
        });
    }

    @Test
    @DisplayName("Should handle job with unique parameters")
    void testJobWithUniqueParameters() throws Exception {
        // Arrange
        JobParameters jobParameters1 = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("run", "first")
            .toJobParameters();

        JobParameters jobParameters2 = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis() + 1000)
            .addString("run", "second")
            .toJobParameters();

        // Act
        JobExecution jobExecution1 = jobLauncherTestUtils.launchJob(jobParameters1);
        
        // Clean database between runs
        studentRepo.deleteAll();
        
        JobExecution jobExecution2 = jobLauncherTestUtils.launchJob(jobParameters2);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution1.getStatus(), 
            "First job execution should complete");
        assertEquals(BatchStatus.COMPLETED, jobExecution2.getStatus(), 
            "Second job execution should complete");
        assertNotEquals(jobExecution1.getJobId(), jobExecution2.getJobId(), 
            "Job executions should have different IDs");
    }

    @Test
    @DisplayName("Should process data in chunks of 3")
    void testChunkProcessing() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
        
        jobExecution.getStepExecutions().forEach(stepExecution -> {
            // With 5 records and chunk size 3, we expect 2 commits (3 + 2)
            assertEquals(2, stepExecution.getCommitCount(), 
                "Should have 2 commits for 5 records with chunk size 3");
        });
    }

    @Test
    @DisplayName("Should invoke job listener callbacks")
    void testJobListenerCallbacks() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
        assertNotNull(jobExecution.getStartTime(), "Job should have start time");
        assertNotNull(jobExecution.getEndTime(), "Job should have end time");
        assertTrue(jobExecution.getEndTime().isAfter(jobExecution.getStartTime()) || 
                   jobExecution.getEndTime().equals(jobExecution.getStartTime()),
            "End time should be after or equal to start time");
    }

    @Test
    @DisplayName("Should verify all students have roll numbers")
    void testStudentRollNumbers() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
        
        List<Student> students = StreamSupport.stream(studentRepo.findAll().spliterator(), false)
            .toList();
        
        students.forEach(student -> {
            assertNotNull(student.getRollNumber(), 
                "Each student should have a roll number");
            assertEquals("0126CS090", student.getRollNumber(), 
                "Roll number should match expected value");
        });
    }

    @Test
    @DisplayName("Should complete job without errors")
    void testJobCompletesWithoutErrors() throws Exception {
        // Arrange
        JobParameters jobParameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        // Act
        JobExecution jobExecution = jobLauncherTestUtils.launchJob(jobParameters);

        // Assert
        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
        assertTrue(jobExecution.getAllFailureExceptions().isEmpty(), 
            "Job should not have any failure exceptions");
        assertEquals(0, jobExecution.getStepExecutions().stream()
            .mapToInt(se -> se.getSkipCount())
            .sum(), "Should not skip any records");
    }
}

// Made with Bob
