package com.student;

import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

/**
 * Điểm khởi động ứng dụng: tạo Embedded Tomcat và deploy thư mục webapp.
 * File này là hạ tầng (infrastructure), không chứa business logic.
 */
public class Main {

    private static final int PORT = 8080;

    // Trỏ thẳng vào src/main/webapp để sửa JSP xong chỉ cần F5, không phải build lại.
    // Đường dẫn tương đối => phải chạy app từ thư mục gốc của project.
    private static final String WEBAPP_DIR = "student-app/src/main/webapp";

    // Thư mục làm việc của Tomcat (JSP đã compile...), để trong target/ cho dễ dọn.
    private static final String TOMCAT_BASE_DIR = "target/tomcat";

    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(new File(TOMCAT_BASE_DIR).getAbsolutePath());
        tomcat.setPort(PORT);
        tomcat.getConnector(); // tạo HTTP connector mặc định

        // Context path "" => app chạy ở http://localhost:8080/
        tomcat.addWebapp("", new File(WEBAPP_DIR).getAbsolutePath());

        tomcat.start();
        System.out.println("Server started at http://localhost:" + PORT);
        tomcat.getServer().await();
    }
}
