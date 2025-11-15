package com.example.demo;

import com.example.demo.service.TaskExecutionService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
    TaskExecutionService taskExecutionService;

    @Autowired
    public DemoApplication(TaskExecutionService taskExecutionService) {
        this.taskExecutionService = taskExecutionService;
    }

    static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        System.out.println("ok");
    }

    @PostConstruct
    public void runTask() {
        taskExecutionService.runComparison();
    }

}
