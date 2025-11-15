package com.example.demo.service;

import com.example.demo.task.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.TimeoutException;


@Service
public class TaskExecutionService {
    private static final Logger log = LoggerFactory.getLogger(TaskExecutionService.class);
    private static final int NUM_TASKS = 10000;

    public long executeWithVirtualThreads() {
        log.info("--- Запуск задач с использованием виртуальных потоков ---");
        List<Task> tasks = createTasks(NUM_TASKS);

        long startTime = System.nanoTime();

        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            for (Task task : tasks) {
                scope.fork(() -> {
                    task.run();
                    return null;
                });
            }
            scope.joinUntil(Instant.now().plusMillis(50000)); // Ожидаем завершения всех задач
            scope.throwIfFailed(); // Если была ошибка, выбрасываем исключение
        } catch (ExecutionException e) {
            log.error("Произошла ошибка при выполнении виртуальных потоков: {}", e.getCause());
        } catch (InterruptedException e) {
            log.error("Выполнение виртуальных потоков было прервано: {}", e.getMessage());
            Thread.currentThread().interrupt();
        } catch (TimeoutException e) {
            throw new RuntimeException(e);
        }

        long endTime = System.nanoTime();
        log.info("--- Виртуальные потоки завершены ---");
        return endTime - startTime;
    }


    public long executeWithPlatformThreads() {
        log.info("--- Запуск задач с использованием платформенных потоков ---");
        List<Task> tasks = createTasks(NUM_TASKS);

        long startTime = System.nanoTime();

        List<Thread> threads = new ArrayList<>();

        for (Task task : tasks) {
            Thread thread = new Thread(task);
            threads.add(thread);
            thread.start();
        }

        // Ожидаем завершения всех платформенных потоков
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                log.error("Прерывание ожидания платформенного потока: {}", e.getMessage());
                Thread.currentThread().interrupt();
            }
        }

        long endTime = System.nanoTime();
        log.info("--- Платформенные потоки завершены ---");
        return endTime - startTime;
    }

    private List<Task> createTasks(int count) {
        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            tasks.add(new Task("Task-" + (i + 1)));
        }
        return tasks;
    }

    public void runComparison() {
        log.info("\n=====================================================");
        log.info("       Сравнение производительности потоков           ");
        log.info("=====================================================\n");

        // Тестирование с виртуальными потоками
        long virtualThreadTime = executeWithVirtualThreads();
        log.info("Время выполнения с виртуальными потоками: {} секунд", virtualThreadTime / 1_000_000_000.0);

        // Тестирование с платформенными потоками
        long platformThreadTime = executeWithPlatformThreads();
        log.info("Время выполнения с платформенными потоками: {} секунд", platformThreadTime / 1_000_000_000.0);

        log.info("\n=====================================================");
        log.info("             Результаты сравнения                   ");
        log.info("=====================================================");
        log.info("Виртуальные потоки быстрее платформенных в {} раз.", (double) platformThreadTime / virtualThreadTime);
        log.info("Это ожидаемо, так как виртуальные потоки более легковесны и эффективно управляют ресурсами при I/O-связанных задачах.");
    }
}