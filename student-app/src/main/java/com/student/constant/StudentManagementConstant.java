package com.student.constant;

import com.student.model.ClassroomDTO;
import com.student.model.StudentDTO;

import java.util.ArrayList;

public final class StudentManagementConstant {

    // TODO (suy nghĩ sau): trên web nhiều request chạy song song trên nhiều thread,
    //   mà ArrayList không thread-safe. Hiện tại chấp nhận để học, nhưng hãy tìm hiểu vì sao.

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
