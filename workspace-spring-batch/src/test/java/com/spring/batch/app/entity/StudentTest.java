package com.spring.batch.app.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Student Entity Tests")
class StudentTest {

    private Student student;

    @BeforeEach
    void setUp() {
        student = new Student();
    }

    @Test
    @DisplayName("Should create student with no-args constructor")
    void testNoArgsConstructor() {
        // Act
        Student newStudent = new Student();

        // Assert
        assertNotNull(newStudent, "Student should not be null");
        assertNull(newStudent.getId(), "ID should be null");
        assertNull(newStudent.getName(), "Name should be null");
        assertNull(newStudent.getRollNumber(), "Roll number should be null");
    }

    @Test
    @DisplayName("Should create student with all-args constructor")
    void testAllArgsConstructor() {
        // Act
        Student newStudent = new Student(1L, "John Doe", "CS001");

        // Assert
        assertNotNull(newStudent, "Student should not be null");
        assertEquals(1L, newStudent.getId(), "ID should match");
        assertEquals("John Doe", newStudent.getName(), "Name should match");
        assertEquals("CS001", newStudent.getRollNumber(), "Roll number should match");
    }

    @Test
    @DisplayName("Should set and get ID")
    void testSetAndGetId() {
        // Act
        student.setId(100L);

        // Assert
        assertEquals(100L, student.getId(), "ID should be set correctly");
    }

    @Test
    @DisplayName("Should set and get name")
    void testSetAndGetName() {
        // Act
        student.setName("Jane Smith");

        // Assert
        assertEquals("Jane Smith", student.getName(), "Name should be set correctly");
    }

    @Test
    @DisplayName("Should set and get roll number")
    void testSetAndGetRollNumber() {
        // Act
        student.setRollNumber("CS12345");

        // Assert
        assertEquals("CS12345", student.getRollNumber(), "Roll number should be set correctly");
    }

    @Test
    @DisplayName("Should handle null ID")
    void testNullId() {
        // Act
        student.setId(null);

        // Assert
        assertNull(student.getId(), "ID should be null");
    }

    @Test
    @DisplayName("Should handle null name")
    void testNullName() {
        // Act
        student.setName(null);

        // Assert
        assertNull(student.getName(), "Name should be null");
    }

    @Test
    @DisplayName("Should handle null roll number")
    void testNullRollNumber() {
        // Act
        student.setRollNumber(null);

        // Assert
        assertNull(student.getRollNumber(), "Roll number should be null");
    }

    @Test
    @DisplayName("Should handle empty name")
    void testEmptyName() {
        // Act
        student.setName("");

        // Assert
        assertEquals("", student.getName(), "Name should be empty string");
    }

    @Test
    @DisplayName("Should handle empty roll number")
    void testEmptyRollNumber() {
        // Act
        student.setRollNumber("");

        // Assert
        assertEquals("", student.getRollNumber(), "Roll number should be empty string");
    }

    @Test
    @DisplayName("Should test equals method with same object")
    void testEqualsSameObject() {
        // Arrange
        student.setId(1L);
        student.setName("Test");
        student.setRollNumber("R001");

        // Assert
        assertEquals(student, student, "Student should equal itself");
    }

    @Test
    @DisplayName("Should test equals method with equal objects")
    void testEqualsEqualObjects() {
        // Arrange
        Student student1 = new Student(1L, "John", "R001");
        Student student2 = new Student(1L, "John", "R001");

        // Assert
        assertEquals(student1, student2, "Students with same values should be equal");
    }

    @Test
    @DisplayName("Should test equals method with different objects")
    void testEqualsDifferentObjects() {
        // Arrange
        Student student1 = new Student(1L, "John", "R001");
        Student student2 = new Student(2L, "Jane", "R002");

        // Assert
        assertNotEquals(student1, student2, "Students with different values should not be equal");
    }

    @Test
    @DisplayName("Should test equals method with null")
    void testEqualsWithNull() {
        // Arrange
        student.setId(1L);

        // Assert
        assertNotEquals(null, student, "Student should not equal null");
    }

    @Test
    @DisplayName("Should test hashCode consistency")
    void testHashCodeConsistency() {
        // Arrange
        student.setId(1L);
        student.setName("Test");
        student.setRollNumber("R001");

        // Act
        int hashCode1 = student.hashCode();
        int hashCode2 = student.hashCode();

        // Assert
        assertEquals(hashCode1, hashCode2, "HashCode should be consistent");
    }

    @Test
    @DisplayName("Should test hashCode for equal objects")
    void testHashCodeForEqualObjects() {
        // Arrange
        Student student1 = new Student(1L, "John", "R001");
        Student student2 = new Student(1L, "John", "R001");

        // Assert
        assertEquals(student1.hashCode(), student2.hashCode(), 
            "Equal objects should have same hashCode");
    }

    @Test
    @DisplayName("Should test toString method")
    void testToString() {
        // Arrange
        student.setId(1L);
        student.setName("John Doe");
        student.setRollNumber("CS001");

        // Act
        String toString = student.toString();

        // Assert
        assertNotNull(toString, "toString should not be null");
        assertTrue(toString.contains("1"), "toString should contain ID");
        assertTrue(toString.contains("John Doe"), "toString should contain name");
        assertTrue(toString.contains("CS001"), "toString should contain roll number");
    }

    @Test
    @DisplayName("Should handle long names")
    void testLongName() {
        // Arrange
        String longName = "A".repeat(1000);

        // Act
        student.setName(longName);

        // Assert
        assertEquals(longName, student.getName(), "Should handle long names");
        assertEquals(1000, student.getName().length(), "Name length should be 1000");
    }

    @Test
    @DisplayName("Should handle special characters in name")
    void testSpecialCharactersInName() {
        // Arrange
        String specialName = "John O'Brien-Smith";

        // Act
        student.setName(specialName);

        // Assert
        assertEquals(specialName, student.getName(), "Should handle special characters");
    }

    @Test
    @DisplayName("Should handle unicode characters in name")
    void testUnicodeCharactersInName() {
        // Arrange
        String unicodeName = "José García 李明";

        // Act
        student.setName(unicodeName);

        // Assert
        assertEquals(unicodeName, student.getName(), "Should handle unicode characters");
    }

    @Test
    @DisplayName("Should handle alphanumeric roll numbers")
    void testAlphanumericRollNumber() {
        // Arrange
        String rollNumber = "CS2024-001";

        // Act
        student.setRollNumber(rollNumber);

        // Assert
        assertEquals(rollNumber, student.getRollNumber(), 
            "Should handle alphanumeric roll numbers");
    }

    @Test
    @DisplayName("Should update student properties")
    void testUpdateProperties() {
        // Arrange
        student.setId(1L);
        student.setName("Original Name");
        student.setRollNumber("R001");

        // Act
        student.setId(2L);
        student.setName("Updated Name");
        student.setRollNumber("R002");

        // Assert
        assertAll("All properties should be updated",
            () -> assertEquals(2L, student.getId()),
            () -> assertEquals("Updated Name", student.getName()),
            () -> assertEquals("R002", student.getRollNumber())
        );
    }

    @Test
    @DisplayName("Should create multiple independent student instances")
    void testMultipleInstances() {
        // Arrange & Act
        Student student1 = new Student(1L, "Student 1", "R001");
        Student student2 = new Student(2L, "Student 2", "R002");
        Student student3 = new Student(3L, "Student 3", "R003");

        // Assert
        assertAll("All students should be independent",
            () -> assertNotSame(student1, student2),
            () -> assertNotSame(student2, student3),
            () -> assertNotSame(student1, student3),
            () -> assertEquals("Student 1", student1.getName()),
            () -> assertEquals("Student 2", student2.getName()),
            () -> assertEquals("Student 3", student3.getName())
        );
    }
}

// Made with Bob
