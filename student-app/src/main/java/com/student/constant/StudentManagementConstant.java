package com.student.constant;

import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;

import java.util.ArrayList;

public final class StudentManagementConstant {
    public static ArrayList<StudentDTO> allStudents = new ArrayList<>();
    public static ArrayList<ClassroomDTO> allClasses = new ArrayList<>();

    private StudentManagementConstant() {
    }

    static {
        allClasses.add(new ClassroomDTO(1, "Java Core", 30));
        allClasses.add(new ClassroomDTO(2, "Java Web", 25));
        allClasses.add(new ClassroomDTO(3, "Database", 20));
        allClasses.add(new ClassroomDTO(4, "Spring Boot", 25));
    }
}
