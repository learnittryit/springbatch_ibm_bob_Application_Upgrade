package com.spring.batch.app.step;

import com.spring.batch.app.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StudentItemProcessor Tests")
class StudentItemProcessorTest {

    private StudentItemProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new StudentItemProcessor();
    }

    @Test
    @DisplayName("Should process student successfully")
    void testProcessStudent() throws Exception {
        // Arrange
        Student student = new Student(1L, "John Doe", "CS001");

        // Act
        Student result = processor.process(student);

        // Assert
        assertNotNull(result, "Processed student should not be null");
        assertEquals(1L, result.getId(), "Student ID should match");
        assertEquals("John Doe", result.getName(), "Student name should match");
        assertEquals("CS001", result.getRollNumber(), "Student roll number should match");
    }

    @Test
    @DisplayName("Should process student with null name")
    void testProcessStudentWithNullName() throws Exception {
        // Arrange
        Student student = new Student(2L, null, "CS002");

        // Act
        Student result = processor.process(student);

        // Assert
        assertNotNull(result, "Processed student should not be null");
        assertNull(result.getName(), "Student name should be null");
        assertEquals("CS002", result.getRollNumber(), "Student roll number should match");
    }

    @Test
    @DisplayName("Should process student with null roll number")
    void testProcessStudentWithNullRollNumber() throws Exception {
        // Arrange
        Student student = new Student(3L, "Jane Doe", null);

        // Act
        Student result = processor.process(student);

        // Assert
        assertNotNull(result, "Processed student should not be null");
        assertEquals("Jane Doe", result.getName(), "Student name should match");
        assertNull(result.getRollNumber(), "Student roll number should be null");
    }

    @Test
    @DisplayName("Should process student with all null fields except ID")
    void testProcessStudentWithNullFields() throws Exception {
        // Arrange
        Student student = new Student(4L, null, null);

        // Act
        Student result = processor.process(student);

        // Assert
        assertNotNull(result, "Processed student should not be null");
        assertEquals(4L, result.getId(), "Student ID should match");
        assertNull(result.getName(), "Student name should be null");
        assertNull(result.getRollNumber(), "Student roll number should be null");
    }

    @Test
    @DisplayName("Should return same student object reference")
    void testProcessReturnsSameObject() throws Exception {
        // Arrange
        Student student = new Student(5L, "Test Student", "TEST001");

        // Act
        Student result = processor.process(student);

        // Assert
        assertSame(student, result, "Processor should return the same student object");
    }

    @Test
    @DisplayName("Should process multiple students sequentially")
    void testProcessMultipleStudents() throws Exception {
        // Arrange
        Student student1 = new Student(1L, "Student One", "S001");
        Student student2 = new Student(2L, "Student Two", "S002");
        Student student3 = new Student(3L, "Student Three", "S003");

        // Act
        Student result1 = processor.process(student1);
        Student result2 = processor.process(student2);
        Student result3 = processor.process(student3);

        // Assert
        assertAll("All students should be processed correctly",
            () -> assertEquals("Student One", result1.getName()),
            () -> assertEquals("Student Two", result2.getName()),
            () -> assertEquals("Student Three", result3.getName())
        );
    }
}

// Made with Bob
