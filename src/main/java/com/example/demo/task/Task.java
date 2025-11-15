package com.example.demo.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public record Task(String name) implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(Task.class);

    @Override
    public void run() {
        log.info("{}: Задача {} запущена в потоке", Thread.currentThread().getName(), name);

        try {
            System.out.println("Имя запущенного потока: " + Thread.currentThread().getName());
            Thread.sleep(3000); // Имитация задержки в 1 секунда
        } catch (InterruptedException e) {
            log.error("{}: Задача {} была прервана: {}", Thread.currentThread().getName(), name, e.getMessage());
            Thread.currentThread().interrupt();
            return;
        }

        log.info("{} Задача {} завершена в потоке", Thread.currentThread().getName(), name);
    }
}