package com.explorelanka.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ExploreLankaApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExploreLankaApplication.class, args);

        System.out.println(" Explore Lanka System Started Successfully");
        System.out.println(" Backend API : http://localhost:8080");
        System.out.println(" Swagger     : http://localhost:8080/swagger-ui.html");
        System.out.println(" Frontend    : http://localhost:5173");
    }



}



