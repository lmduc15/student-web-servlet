package com.student.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DatabaseContextListener implements ServletContextListener{
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        //Tomcat khởi động ứng dụng thif tạo pool
        DatabaseConnection.initialize();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DatabaseConnection.close();
    }
}
