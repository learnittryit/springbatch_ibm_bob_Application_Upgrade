package com.spring.batch.app.step;

import com.spring.batch.app.entity.Student;
import org.springframework.batch.item.ItemProcessor;

public class StudentItemProcessor implements ItemProcessor<Student, Student> {

    @Override
    public Student process(Student student) throws Exception {
        System.out.println("Processing Student........................"+student.getId()+"-"+student.getName()+"-"+student.getRollNumber());
        return student;
    }
}
