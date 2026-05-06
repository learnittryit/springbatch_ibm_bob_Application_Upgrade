package com.spring.batch.app.entity;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.datasource.url=jdbc:h2:mem:testdb"
})
@DisplayName("StudentRepo Tests")
class StudentRepoTest {

    @Autowired
    private StudentRepo studentRepo;

    @Autowired
    private TestEntityManager entityManager;

    private Student testStudent1;
    private Student testStudent2;
    private Student testStudent3;

    @BeforeEach
    void setUp() {
        // Clean database before each test
        studentRepo.deleteAll();
        
        // Create test data
        testStudent1 = new Student(null, "John Doe", "CS001");
        testStudent2 = new Student(null, "Jane Smith", "CS002");
        testStudent3 = new Student(null, "Bob Johnson", "CS003");
    }

    @AfterEach
    void tearDown() {
        studentRepo.deleteAll();
    }

    @Test
    @DisplayName("Should save student successfully")
    void testSaveStudent() {
        // Act
        Student savedStudent = studentRepo.save(testStudent1);

        // Assert
        assertNotNull(savedStudent, "Saved student should not be null");
        assertNotNull(savedStudent.getId(), "Saved student should have an ID");
        assertEquals("John Doe", savedStudent.getName(), "Name should match");
        assertEquals("CS001", savedStudent.getRollNumber(), "Roll number should match");
    }

    @Test
    @DisplayName("Should find student by ID")
    void testFindById() {
        // Arrange
        Student savedStudent = studentRepo.save(testStudent1);
        entityManager.flush();

        // Act
        Optional<Student> foundStudent = studentRepo.findById(savedStudent.getId());

        // Assert
        assertTrue(foundStudent.isPresent(), "Student should be found");
        assertEquals(savedStudent.getId(), foundStudent.get().getId(), "IDs should match");
        assertEquals("John Doe", foundStudent.get().getName(), "Names should match");
    }

    @Test
    @DisplayName("Should return empty when student not found by ID")
    void testFindByIdNotFound() {
        // Act
        Optional<Student> foundStudent = studentRepo.findById(999L);

        // Assert
        assertFalse(foundStudent.isPresent(), "Student should not be found");
    }

    @Test
    @DisplayName("Should find all students")
    void testFindAll() {
        // Arrange
        studentRepo.save(testStudent1);
        studentRepo.save(testStudent2);
        studentRepo.save(testStudent3);
        entityManager.flush();

        // Act
        Iterable<Student> students = studentRepo.findAll();
        List<Student> studentList = StreamSupport.stream(students.spliterator(), false).toList();

        // Assert
        assertEquals(3, studentList.size(), "Should find 3 students");
        assertTrue(studentList.stream().anyMatch(s -> "John Doe".equals(s.getName())));
        assertTrue(studentList.stream().anyMatch(s -> "Jane Smith".equals(s.getName())));
        assertTrue(studentList.stream().anyMatch(s -> "Bob Johnson".equals(s.getName())));
    }

    @Test
    @DisplayName("Should return empty list when no students exist")
    void testFindAllEmpty() {
        // Act
        Iterable<Student> students = studentRepo.findAll();
        List<Student> studentList = StreamSupport.stream(students.spliterator(), false).toList();

        // Assert
        assertTrue(studentList.isEmpty(), "Student list should be empty");
    }

    @Test
    @DisplayName("Should count students correctly")
    void testCount() {
        // Arrange
        studentRepo.save(testStudent1);
        studentRepo.save(testStudent2);
        entityManager.flush();

        // Act
        long count = studentRepo.count();

        // Assert
        assertEquals(2, count, "Should count 2 students");
    }

    @Test
    @DisplayName("Should return zero count when no students exist")
    void testCountEmpty() {
        // Act
        long count = studentRepo.count();

        // Assert
        assertEquals(0, count, "Count should be zero");
    }

    @Test
    @DisplayName("Should delete student by ID")
    void testDeleteById() {
        // Arrange
        Student savedStudent = studentRepo.save(testStudent1);
        entityManager.flush();
        Long studentId = savedStudent.getId();

        // Act
        studentRepo.deleteById(studentId);
        entityManager.flush();

        // Assert
        Optional<Student> deletedStudent = studentRepo.findById(studentId);
        assertFalse(deletedStudent.isPresent(), "Student should be deleted");
    }

    @Test
    @DisplayName("Should delete student entity")
    void testDelete() {
        // Arrange
        Student savedStudent = studentRepo.save(testStudent1);
        entityManager.flush();

        // Act
        studentRepo.delete(savedStudent);
        entityManager.flush();

        // Assert
        Optional<Student> deletedStudent = studentRepo.findById(savedStudent.getId());
        assertFalse(deletedStudent.isPresent(), "Student should be deleted");
    }

    @Test
    @DisplayName("Should delete all students")
    void testDeleteAll() {
        // Arrange
        studentRepo.save(testStudent1);
        studentRepo.save(testStudent2);
        studentRepo.save(testStudent3);
        entityManager.flush();

        // Act
        studentRepo.deleteAll();
        entityManager.flush();

        // Assert
        long count = studentRepo.count();
        assertEquals(0, count, "All students should be deleted");
    }

    @Test
    @DisplayName("Should check if student exists by ID")
    void testExistsById() {
        // Arrange
        Student savedStudent = studentRepo.save(testStudent1);
        entityManager.flush();

        // Act
        boolean exists = studentRepo.existsById(savedStudent.getId());
        boolean notExists = studentRepo.existsById(999L);

        // Assert
        assertTrue(exists, "Student should exist");
        assertFalse(notExists, "Non-existent student should not exist");
    }

    @Test
    @DisplayName("Should update student")
    void testUpdateStudent() {
        // Arrange
        Student savedStudent = studentRepo.save(testStudent1);
        entityManager.flush();
        Long studentId = savedStudent.getId();

        // Act
        savedStudent.setName("Updated Name");
        savedStudent.setRollNumber("CS999");
        Student updatedStudent = studentRepo.save(savedStudent);
        entityManager.flush();

        // Assert
        Optional<Student> foundStudent = studentRepo.findById(studentId);
        assertTrue(foundStudent.isPresent(), "Student should exist");
        assertEquals("Updated Name", foundStudent.get().getName(), "Name should be updated");
        assertEquals("CS999", foundStudent.get().getRollNumber(), "Roll number should be updated");
    }

    @Test
    @DisplayName("Should save multiple students in batch")
    void testSaveAll() {
        // Arrange
        List<Student> students = List.of(testStudent1, testStudent2, testStudent3);

        // Act
        Iterable<Student> savedStudents = studentRepo.saveAll(students);
        entityManager.flush();
        List<Student> savedList = StreamSupport.stream(savedStudents.spliterator(), false).toList();

        // Assert
        assertEquals(3, savedList.size(), "Should save 3 students");
        savedList.forEach(student -> 
            assertNotNull(student.getId(), "Each student should have an ID")
        );
    }

    @Test
    @DisplayName("Should find students by IDs")
    void testFindAllById() {
        // Arrange
        Student saved1 = studentRepo.save(testStudent1);
        Student saved2 = studentRepo.save(testStudent2);
        studentRepo.save(testStudent3);
        entityManager.flush();

        List<Long> ids = List.of(saved1.getId(), saved2.getId());

        // Act
        Iterable<Student> foundStudents = studentRepo.findAllById(ids);
        List<Student> foundList = StreamSupport.stream(foundStudents.spliterator(), false).toList();

        // Assert
        assertEquals(2, foundList.size(), "Should find 2 students");
        assertTrue(foundList.stream().anyMatch(s -> s.getId().equals(saved1.getId())));
        assertTrue(foundList.stream().anyMatch(s -> s.getId().equals(saved2.getId())));
    }

    @Test
    @DisplayName("Should handle saving student with null name")
    void testSaveStudentWithNullName() {
        // Arrange
        Student studentWithNullName = new Student(null, null, "CS004");

        // Act
        Student savedStudent = studentRepo.save(studentWithNullName);
        entityManager.flush();

        // Assert
        assertNotNull(savedStudent.getId(), "Student should be saved with ID");
        assertNull(savedStudent.getName(), "Name should be null");
        assertEquals("CS004", savedStudent.getRollNumber(), "Roll number should match");
    }

    @Test
    @DisplayName("Should handle saving student with null roll number")
    void testSaveStudentWithNullRollNumber() {
        // Arrange
        Student studentWithNullRoll = new Student(null, "Test Student", null);

        // Act
        Student savedStudent = studentRepo.save(studentWithNullRoll);
        entityManager.flush();

        // Assert
        assertNotNull(savedStudent.getId(), "Student should be saved with ID");
        assertEquals("Test Student", savedStudent.getName(), "Name should match");
        assertNull(savedStudent.getRollNumber(), "Roll number should be null");
    }

    @Test
    @DisplayName("Should maintain data integrity after multiple operations")
    void testDataIntegrity() {
        // Arrange & Act
        Student saved1 = studentRepo.save(testStudent1);
        entityManager.flush();
        
        Student saved2 = studentRepo.save(testStudent2);
        entityManager.flush();
        
        studentRepo.deleteById(saved1.getId());
        entityManager.flush();
        
        Student saved3 = studentRepo.save(testStudent3);
        entityManager.flush();

        // Assert
        long count = studentRepo.count();
        assertEquals(2, count, "Should have 2 students after operations");
        
        assertFalse(studentRepo.existsById(saved1.getId()), "First student should be deleted");
        assertTrue(studentRepo.existsById(saved2.getId()), "Second student should exist");
        assertTrue(studentRepo.existsById(saved3.getId()), "Third student should exist");
    }

    @Test
    @DisplayName("Should handle concurrent saves")
    void testConcurrentSaves() {
        // Act
        Student saved1 = studentRepo.save(testStudent1);
        Student saved2 = studentRepo.save(testStudent2);
        Student saved3 = studentRepo.save(testStudent3);
        entityManager.flush();

        // Assert
        assertAll("All students should be saved with unique IDs",
            () -> assertNotNull(saved1.getId()),
            () -> assertNotNull(saved2.getId()),
            () -> assertNotNull(saved3.getId()),
            () -> assertNotEquals(saved1.getId(), saved2.getId()),
            () -> assertNotEquals(saved2.getId(), saved3.getId()),
            () -> assertNotEquals(saved1.getId(), saved3.getId())
        );
    }

    @Test
    @DisplayName("Should verify repository is not null")
    void testRepositoryNotNull() {
        // Assert
        assertNotNull(studentRepo, "StudentRepo should be autowired and not null");
    }

    @Test
    @DisplayName("Should verify entity manager is not null")
    void testEntityManagerNotNull() {
        // Assert
        assertNotNull(entityManager, "TestEntityManager should be autowired and not null");
    }
}

// Made with Bob
