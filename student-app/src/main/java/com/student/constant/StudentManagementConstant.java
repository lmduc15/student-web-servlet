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
        allClasses.add(new ClassroomDTO("C01", "Java Core", 30));
        allClasses.add(new ClassroomDTO("C02", "Java Web", 25));
        allClasses.add(new ClassroomDTO("C03", "Database", 20));
        allClasses.add(new ClassroomDTO("C04", "Spring Boot", 25));
    }
}
