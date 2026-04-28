package org.example;

import org.example.console.ConsoleListener;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext("org.example");

        ConsoleListener listener = context.getBean(ConsoleListener.class);

        listener.startMiniBank();
    }
}