package org.example.service;

import org.example.config.AccountProperties;
import org.example.model.Account;
import org.example.model.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AccountService {

    private final UserService userService;
    private final AccountProperties accountProperties;
    private Map<Integer, Account> accounts = new HashMap<>();
    private int accountId = 1;

    public AccountService(UserService userService, AccountProperties accountProperties) {
        this.userService = userService;
        this.accountProperties = accountProperties;
    }

    public Account createAccount(int userId) {
        if (!userService.findById(userId)) {
            throw new IllegalArgumentException("Пользователя с таким id не нашлось");
        }
        User user = userService.getUserById(userId);
        Account account = new Account(accountId, userId, accountProperties.getDefaultAmount());
        accounts.put(account.getId(), account);
        user.getAccountList().add(account);
        accountId++;
        return account;
    }

    public Account depositAccount(int accountId, int amount) {
        Account account = validationAccountProperties(accountId, amount, "Возможно внести на счет только положительную сумму");
        int currentBalance = account.getMoneyAmount();
        account.setMoneyAmount(currentBalance + amount);
        return account;
    }

    public Account withdrawAccount(int accountId, int amount) {
        Account account = validationAccountProperties(accountId, amount, "Возможно снять с счета только положительную сумму");
        int currentBalance = account.getMoneyAmount();
        if (currentBalance < amount) {
            throw new IllegalArgumentException("У вас недостаточно средств на счете, чтобы вывести такую сумму");
        }
        account.setMoneyAmount(currentBalance - amount);
        return account;
    }

    public Account transferAccount(int fromAccountId, int toAccountId, int amount) {
        Account accountFrom = accounts.get(fromAccountId);
        Account accountTo = accounts.get(toAccountId);
        if (accountFrom == null) {
            throw new IllegalArgumentException("ID счета отправителя не существует");
        }
        if (accountTo == null) {
            throw new IllegalArgumentException("ID счета получателя не существует");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Возможно перевести с счета только положительную сумму");
        }
        int currentBalanceAccountFrom = accountFrom.getMoneyAmount();
        int currentBalanceAccountTo = accountTo.getMoneyAmount();
        if (currentBalanceAccountFrom < amount) {
            throw new IllegalArgumentException("У вас недостаточно средств на счете, чтобы вывести такую сумму");
        }
        accountFrom.setMoneyAmount(currentBalanceAccountFrom - amount);
        if (accountTo.getUserId() == accountFrom.getUserId()) {
            accountTo.setMoneyAmount(currentBalanceAccountTo + amount);
        } else {
            double finalAmount = currentBalanceAccountTo + (amount * (1 - accountProperties.getTransferCommission()));
            accountTo.setMoneyAmount((int) finalAmount);
        }
        return accountTo;
    }

    public String closeAccount(int accountId) {
        Account accountToClose = accounts.get(accountId);
        if (accountToClose == null) {
            throw new IllegalArgumentException("Счета с таким id не существует");
        }
        User user = userService.getUserById(accountToClose.getUserId());
        List<Account> accountList = user.getAccountList();
        if (accountList.size() == 1) {
            throw new IllegalArgumentException("У вас только один счет, его закрыть нельзя");
        }
        int amount = accountToClose.getMoneyAmount();
        accountList.remove(accountToClose);
        int remainderMoney = accountToClose.getMoneyAmount();
        Account remainderAccount = accountList.get(0);
        remainderAccount.setMoneyAmount(remainderAccount.getMoneyAmount() + remainderMoney);
        accounts.remove(accountId);
        return String.format("Счет %d закрыт. Остаток средств %d переведен на счет %d", accountId, amount, remainderAccount.getId());
    }

    public Account validationAccountProperties(int accountId, int amount, String messageException) {
        Account account = accounts.get(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Счета с таким id не существует");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException(messageException);
        }
        return account;
    }
}
