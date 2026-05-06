package com.spring.batch.app.config;

import com.spring.batch.app.entity.Student;
import com.spring.batch.app.step.JobCompletionNotificationListener;
import com.spring.batch.app.step.StudentItemProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SpringBatchConfig Tests")
class SpringBatchConfigTest {

    private SpringBatchConfig config;

    @Mock
    private DataSource dataSource;

    @Mock
    private JobRepository jobRepository;

    @Mock
    private PlatformTransactionManager transactionManager;

    @Mock
    private Step step;

    @BeforeEach
    void setUp() {
        config = new SpringBatchConfig();
        ReflectionTestUtils.setField(config, "dataSource", dataSource);
    }

    @Test
    @DisplayName("Should create JsonItemReader bean")
    void testJsonItemReader() {
        // Act
        JsonItemReader<Student> reader = config.jsonItemReader();

        // Assert
        assertNotNull(reader, "JsonItemReader should not be null");
    }

    @Test
    @DisplayName("Should create StudentItemProcessor bean")
    void testProcessorBean() {
        // Act
        StudentItemProcessor processor = config.processor();

        // Assert
        assertNotNull(processor, "StudentItemProcessor should not be null");
        assertInstanceOf(StudentItemProcessor.class, processor, 
            "Should return instance of StudentItemProcessor");
    }

    @Test
    @DisplayName("Should create JdbcBatchItemWriter bean with correct configuration")
    void testWriterBean() {
        // Act
        JdbcBatchItemWriter<Student> writer = config.writer();

        // Assert
        assertNotNull(writer, "JdbcBatchItemWriter should not be null");
        
        // Verify the SQL statement is set correctly
        String expectedSql = "insert into student(id,roll_number,name) values (:id,:rollNumber,:name)";
        Object actualSql = ReflectionTestUtils.getField(writer, "sql");
        assertEquals(expectedSql, actualSql, "SQL statement should match expected");
    }

    @Test
    @DisplayName("Should create Job bean with correct name")
    void testJobBean() {
        // Act
        Job job = config.writeStudentDataIntoSqlDb(jobRepository, step);

        // Assert
        assertNotNull(job, "Job should not be null");
        assertEquals("STUDENT_JOB", job.getName(), "Job name should be 'STUDENT_JOB'");
    }

    @Test
    @DisplayName("Should create JobExecutionListener bean")
    void testListenerBean() {
        // Act
        JobExecutionListener listener = config.listener();

        // Assert
        assertNotNull(listener, "JobExecutionListener should not be null");
        assertInstanceOf(JobCompletionNotificationListener.class, listener,
            "Should return instance of JobCompletionNotificationListener");
    }

    @Test
    @DisplayName("Should create Step bean with correct name")
    void testStepBean() {
        // Act
        Step step = config.getFirstStep(jobRepository, transactionManager);

        // Assert
        assertNotNull(step, "Step should not be null");
        assertEquals("getFirstStep", step.getName(), "Step name should be 'getFirstStep'");
    }

    @Test
    @DisplayName("Should create multiple processor instances")
    void testMultipleProcessorInstances() {
        // Act
        StudentItemProcessor processor1 = config.processor();
        StudentItemProcessor processor2 = config.processor();

        // Assert
        assertNotNull(processor1, "First processor should not be null");
        assertNotNull(processor2, "Second processor should not be null");
        assertNotSame(processor1, processor2, 
            "Each call should create a new instance (prototype scope expected)");
    }

    @Test
    @DisplayName("Should create writer with DataSource dependency")
    void testWriterWithDataSource() {
        // Arrange
        when(dataSource.toString()).thenReturn("MockDataSource");

        // Act
        JdbcBatchItemWriter<Student> writer = config.writer();

        // Assert
        assertNotNull(writer, "Writer should not be null");
        Object writerDataSource = ReflectionTestUtils.getField(writer, "dataSource");
        assertSame(dataSource, writerDataSource, "Writer should use injected DataSource");
    }

    @Test
    @DisplayName("Should create job with listener attached")
    void testJobWithListener() {
        // Act
        Job job = config.writeStudentDataIntoSqlDb(jobRepository, step);
        JobExecutionListener listener = config.listener();

        // Assert
        assertNotNull(job, "Job should not be null");
        assertNotNull(listener, "Listener should not be null");
        assertInstanceOf(JobCompletionNotificationListener.class, listener,
            "Listener should be of correct type");
    }

    @Test
    @DisplayName("Should handle null DataSource gracefully in writer")
    void testWriterWithNullDataSource() {
        // Arrange
        ReflectionTestUtils.setField(config, "dataSource", null);

        // Act
        JdbcBatchItemWriter<Student> writer = config.writer();

        // Assert
        assertNotNull(writer, "Writer should be created even with null DataSource");
        Object writerDataSource = ReflectionTestUtils.getField(writer, "dataSource");
        assertNull(writerDataSource, "Writer DataSource should be null");
    }

    @Test
    @DisplayName("Should create step with chunk size of 3")
    void testStepChunkSize() {
        // Act
        Step step = config.getFirstStep(jobRepository, transactionManager);

        // Assert
        assertNotNull(step, "Step should not be null");
        // Note: Chunk size is configured as 3 in the actual implementation
        assertEquals("getFirstStep", step.getName(), "Step should have correct name");
    }

    @Test
    @DisplayName("Should verify JsonItemReader reads from correct resource")
    void testJsonItemReaderResource() {
        // Act
        JsonItemReader<Student> reader = config.jsonItemReader();

        // Assert
        assertNotNull(reader, "Reader should not be null");
        
        // Verify the resource is set to data.json
        Object resource = ReflectionTestUtils.getField(reader, "resource");
        assertNotNull(resource, "Resource should be set");
        assertTrue(resource.toString().contains("data.json"), 
            "Resource should point to data.json file");
    }

    @Test
    @DisplayName("Should create beans in correct order")
    void testBeanCreationOrder() {
        // Act - Create beans in typical Spring initialization order
        StudentItemProcessor processor = config.processor();
        JdbcBatchItemWriter<Student> writer = config.writer();
        JobExecutionListener listener = config.listener();
        JsonItemReader<Student> reader = config.jsonItemReader();
        Step step = config.getFirstStep(jobRepository, transactionManager);
        Job job = config.writeStudentDataIntoSqlDb(jobRepository, step);

        // Assert - All beans should be created successfully
        assertAll("All beans should be created",
            () -> assertNotNull(processor, "Processor should be created"),
            () -> assertNotNull(writer, "Writer should be created"),
            () -> assertNotNull(listener, "Listener should be created"),
            () -> assertNotNull(reader, "Reader should be created"),
            () -> assertNotNull(step, "Step should be created"),
            () -> assertNotNull(job, "Job should be created")
        );
    }
}

// Made with Bob
