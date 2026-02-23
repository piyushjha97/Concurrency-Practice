package org.example.java;

import lombok.SneakyThrows;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class ReaderWriterSemaphore {

    private final Semaphore writer = new Semaphore(1);

    ReentrantLock lock = new ReentrantLock();

    private  int count = 0;
    private int readerCount = 0;


    @SneakyThrows
    public void run() {

        ExecutorService executorService = Executors.newFixedThreadPool(5);

        while(true) {
            executorService.submit(this::read);
            executorService.submit(this::write);
            Thread.sleep(1000);
        }
    }

    void read()  {
            lockIt();
                 System.out.println("Reader- " + Thread.currentThread().getName() + ": " + count);
                 try {
                     Thread.sleep(1000);
                 } catch (Exception e) {
                     System.out.println("Exception");
                 }
            releaseIt();
    }

    void write() {

        try {
            writer.acquire();
            System.out.println("Writer lock acquired by thread: "+ Thread.currentThread().getName());
            count = count+1;
            System.out.println("Writer- " + Thread.currentThread().getName() + ": " + count);
            try {
                Thread.sleep(1000);
            } catch (Exception e) {
                System.out.println("Exception");
            }
        } catch(InterruptedException e) {
            System.out.println("Exception");
        } finally {
            System.out.println("Writer lock released by thread: "+ Thread.currentThread().getName());
            writer.release();
        }
    }

    void lockIt() {
        try {
            lock.lock();
            if (readerCount == 0) {
                System.out.println("Leader " + Thread.currentThread().getName() + " is WAITING for Writer Gate...");
                writer.acquire();
                System.out.println("Leader " + Thread.currentThread().getName() + " has OPENED the Gate for Readers.");
            }
            readerCount++;
            System.out.println("Reader " + Thread.currentThread().getName() + " has entered the room. Total readers: " + readerCount);
        } catch (Exception e) {
            System.out.println("Exception");
        } finally {
            lock.unlock();
        }
    }

    void releaseIt() {
        try {
            lock.lock();
            readerCount--;
            if (readerCount == 0) {
                writer.release();
            }
        } catch (Exception e) {
            System.out.println("Exception");
        } finally {
            System.out.println("Reader lock released by thread: "+ Thread.currentThread().getName());
            lock.unlock();
        }
    }
}
