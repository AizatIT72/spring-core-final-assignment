package org.example.console;

import org.example.enums.Operations;
import org.example.model.Account;
import org.example.model.User;
import org.springframework.stereotype.Component;
import org.example.service.AccountService;
import org.example.service.UserService;

import java.util.Scanner;

@Component
public class ConsoleListener {

    private final UserService userService;
    private final AccountService accountService;

    public ConsoleListener(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
    }

    public void startMiniBank() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Мини-Банк запустился. Напишите EXIT для выхода из программы.\n" +
                "Доступные команды: USER_CREATE, SHOW_ALL_USERS, ACCOUNT_CREATE,\n" +
                "ACCOUNT_DEPOSIT, ACCOUNT_WITHDRAW, ACCOUNT_TRANSFER, ACCOUNT_CLOSE, EXIT");
        while (true) {
            System.out.println("Введите команду: ");
            String userCommand = scanner.nextLine();
            try {
                Operations operations = Operations.valueOf(userCommand);
                switch (operations) {
                    case USER_CREATE -> {
                        System.out.println("Введите логин: ");
                        String login = scanner.nextLine();
                        User user = userService.createUser(login);
                        System.out.printf("Пользователь создан: %s.%n", user.toString());
                    }
                    case ACCOUNT_CREATE -> {
                        System.out.println("Введите ID пользователя: ");
                        int userId = Integer.parseInt(scanner.nextLine());
                        Account account = accountService.createAccount(userId);
                        System.out.printf("Счет создан: %s.%n", account.toString());
                    }
                    case ACCOUNT_DEPOSIT -> {
                        System.out.println("Введите ID счета: ");
                        int accountId = Integer.parseInt(scanner.nextLine());
                        System.out.println("Введите сумму пополнения: ");
                        int amount = Integer.parseInt(scanner.nextLine());
                        Account account = accountService.depositAccount(accountId, amount);
                        System.out.printf("Внесено %d на счет %d. Новый баланс: %d.%n", amount, accountId, account.getMoneyAmount());
                    }
                    case ACCOUNT_WITHDRAW -> {
                        System.out.println("Введите ID счета: ");
                        int accountId = Integer.parseInt(scanner.nextLine());
                        System.out.println("Введите сумму для снятия: ");
                        int amount = Integer.parseInt(scanner.nextLine());
                        Account account = accountService.withdrawAccount(accountId, amount);
                        System.out.printf("Выведено %d из счета %d. Новый баланс: %d.%n", amount, accountId, account.getMoneyAmount());
                    }
                    case ACCOUNT_TRANSFER -> {
                        System.out.println("Введите ID счета отправителя: ");
                        int senderId = Integer.parseInt(scanner.nextLine());
                        System.out.println("Введите ID счета получателя: ");
                        int recipientId = Integer.parseInt(scanner.nextLine());
                        System.out.println("Введите сумму: ");
                        int amount = Integer.parseInt(scanner.nextLine());
                        accountService.transferAccount(senderId, recipientId, amount);
                        System.out.printf("Перевод со счета %d на счет %d успешно завершен. Сумма: %d.%n", senderId, recipientId, amount);
                    }
                    case ACCOUNT_CLOSE -> {
                        System.out.println("Введите ID счета для закрытия");
                        int accountId = Integer.parseInt(scanner.nextLine());
                        System.out.println(accountService.closeAccount(accountId));
                    }
                    case SHOW_ALL_USERS -> userService.printAllUsers();
                    case EXIT -> {
                        return;
                    }
                    default -> System.out.println("Неизвестная команда");
                }
            } catch (IllegalArgumentException e) {
                System.err.println("Произошла ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Произошла системная ошибка: " + e.getMessage());
            }
        }
    }
}
