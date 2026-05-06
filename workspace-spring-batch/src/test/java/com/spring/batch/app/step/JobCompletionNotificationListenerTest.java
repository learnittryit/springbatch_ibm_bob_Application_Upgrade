package com.spring.batch.app.step;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("JobCompletionNotificationListener Tests")
class JobCompletionNotificationListenerTest {

    private JobCompletionNotificationListener listener;
    
    @Mock
    private JobExecution jobExecution;

    private final ByteArrayOutputStream outputStreamCaptor = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    @BeforeEach
    void setUp() {
        listener = new JobCompletionNotificationListener();
        System.setOut(new PrintStream(outputStreamCaptor));
    }

    @Test
    @DisplayName("Should print 'Job Starts' when beforeJob is called")
    void testBeforeJob() {
        // Arrange
        when(jobExecution.getJobParameters()).thenReturn(new JobParameters());

        // Act
        listener.beforeJob(jobExecution);

        // Assert
        String output = outputStreamCaptor.toString().trim();
        assertEquals("Job Starts", output, "Should print 'Job Starts' message");
    }

    @Test
    @DisplayName("Should print 'Job Ends' when afterJob is called")
    void testAfterJob() {
        // Arrange
        when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);

        // Act
        listener.afterJob(jobExecution);

        // Assert
        String output = outputStreamCaptor.toString().trim();
        assertEquals("Job Ends", output, "Should print 'Job Ends' message");
    }

    @Test
    @DisplayName("Should handle beforeJob with null JobExecution gracefully")
    void testBeforeJobWithNull() {
        // Act & Assert
        assertDoesNotThrow(() -> listener.beforeJob(null),
            "Should not throw exception when JobExecution is null");
    }

    @Test
    @DisplayName("Should handle afterJob with null JobExecution gracefully")
    void testAfterJobWithNull() {
        // Act & Assert
        assertDoesNotThrow(() -> listener.afterJob(null),
            "Should not throw exception when JobExecution is null");
    }

    @Test
    @DisplayName("Should call beforeJob and afterJob in sequence")
    void testJobLifecycle() {
        // Arrange
        when(jobExecution.getJobParameters()).thenReturn(new JobParameters());
        when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);

        // Act
        listener.beforeJob(jobExecution);
        listener.afterJob(jobExecution);

        // Assert
        String output = outputStreamCaptor.toString();
        assertTrue(output.contains("Job Starts"), "Output should contain 'Job Starts'");
        assertTrue(output.contains("Job Ends"), "Output should contain 'Job Ends'");
        
        String[] lines = output.trim().split(System.lineSeparator());
        assertEquals(2, lines.length, "Should have exactly 2 output lines");
        assertEquals("Job Starts", lines[0], "First line should be 'Job Starts'");
        assertEquals("Job Ends", lines[1], "Second line should be 'Job Ends'");
    }

    @Test
    @DisplayName("Should handle afterJob with FAILED status")
    void testAfterJobWithFailedStatus() {
        // Arrange
        when(jobExecution.getStatus()).thenReturn(BatchStatus.FAILED);

        // Act
        listener.afterJob(jobExecution);

        // Assert
        String output = outputStreamCaptor.toString().trim();
        assertEquals("Job Ends", output, "Should print 'Job Ends' even when job fails");
    }

    @Test
    @DisplayName("Should handle afterJob with STOPPED status")
    void testAfterJobWithStoppedStatus() {
        // Arrange
        when(jobExecution.getStatus()).thenReturn(BatchStatus.STOPPED);

        // Act
        listener.afterJob(jobExecution);

        // Assert
        String output = outputStreamCaptor.toString().trim();
        assertEquals("Job Ends", output, "Should print 'Job Ends' even when job is stopped");
    }

    @Test
    @DisplayName("Should handle multiple beforeJob calls")
    void testMultipleBeforeJobCalls() {
        // Arrange
        when(jobExecution.getJobParameters()).thenReturn(new JobParameters());

        // Act
        listener.beforeJob(jobExecution);
        listener.beforeJob(jobExecution);
        listener.beforeJob(jobExecution);

        // Assert
        String output = outputStreamCaptor.toString();
        String[] lines = output.trim().split(System.lineSeparator());
        assertEquals(3, lines.length, "Should have 3 output lines");
        for (String line : lines) {
            assertEquals("Job Starts", line, "Each line should be 'Job Starts'");
        }
    }

    @Test
    @DisplayName("Should handle multiple afterJob calls")
    void testMultipleAfterJobCalls() {
        // Arrange
        when(jobExecution.getStatus()).thenReturn(BatchStatus.COMPLETED);

        // Act
        listener.afterJob(jobExecution);
        listener.afterJob(jobExecution);

        // Assert
        String output = outputStreamCaptor.toString();
        String[] lines = output.trim().split(System.lineSeparator());
        assertEquals(2, lines.length, "Should have 2 output lines");
        for (String line : lines) {
            assertEquals("Job Ends", line, "Each line should be 'Job Ends'");
        }
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }
}

// Made with Bob
