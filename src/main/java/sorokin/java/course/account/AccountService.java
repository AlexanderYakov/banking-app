package sorokin.java.course.account;

import org.hibernate.Session;
import org.springframework.stereotype.Component;
import sorokin.java.course.util.TransactionManager;
import sorokin.java.course.user.User;

import java.util.List;
import java.util.Optional;

@Component
public class AccountService {

    private final TransactionManager txManager;
    private final AccountProperties accountProperties;

    public AccountService(AccountProperties accountProperties,
                          TransactionManager txManager) {
        this.txManager = txManager;
        this.accountProperties = accountProperties;
    }

    public Account createAccount(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }
        Session session = txManager.getCurrentSession();
        Account newAccount = new Account(user, accountProperties.getDefaultAmount());
        session.persist(newAccount);
        return newAccount;
    }

    public Optional<Account> findAccountById(Long id) {
        validatePositiveId(id, "account id");
        Session session = txManager.getCurrentSession();
        return Optional.ofNullable(session.find(Account.class, id));
    }

    public List<Account> getUserAccounts(Long userId) {
        Session session = txManager.getCurrentSession();
        return session.createQuery(
                        "SELECT a from Account a WHERE a.user.id = :userId ORDER BY a.id",
                        Account.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    public void withdraw(Long fromAccountId, Integer amount) {
        validatePositiveId(fromAccountId, "account id");
        validatePositiveAmount(amount);

        Session session = txManager.getCurrentSession();
        Account account = findAccountById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(fromAccountId)));

        if (amount > account.getMoneyAmount()) {
            throw new IllegalArgumentException(
                    "insufficient funds on account id=%s, moneyAmount=%s, attempted withdraw=%s"
                            .formatted(account.getId(), account.getMoneyAmount(), amount)
            );
        }
        account.setMoneyAmount(account.getMoneyAmount() - amount);
    }


    public void deposit(Long toAccountId, Integer amount) {
        validatePositiveId(toAccountId, "account id");
        validatePositiveAmount(amount);
        Session session = txManager.getCurrentSession();
        Account account = findAccountById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(toAccountId)));

        account.setMoneyAmount(account.getMoneyAmount() + amount);
    }

    public Account closeAccount(Long accountId) {
        validatePositiveId(accountId, "account id");

        Session session = txManager.getCurrentSession();
        Account accountToClose = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(accountId)));
        var userId = accountToClose.getUser().getId();
        var userAccounts = getUserAccounts(userId);
        if (userAccounts.size() == 1) {
            throw new IllegalStateException("Can't close the only one account");
        }

        var accountToTransferMoney = userAccounts.stream()
                .filter(it -> !it.getId().equals(accountId))
                .findFirst()
                .orElseThrow();

        var newAmount = accountToTransferMoney.getMoneyAmount() + accountToClose.getMoneyAmount();
        accountToTransferMoney.setMoneyAmount(newAmount);

        session.merge(accountToTransferMoney);
        session.remove(accountToClose);

        return accountToClose;
    }

    public void transfer(Long fromAccountId, Long toAccountId, int amount) {
        validatePositiveId(fromAccountId, "source account id");
        validatePositiveId(toAccountId, "target account id");
        validatePositiveAmount(amount);

        Session session = txManager.getCurrentSession();
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("source and target account id must be different");
        }
        Account accountFrom = findAccountById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(fromAccountId)));
        Account accountTo = findAccountById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException("No such account: id=%s".formatted(toAccountId)));

        if (amount > accountFrom.getMoneyAmount()) {
            throw new IllegalArgumentException(
                    "insufficient funds on account id=%s, moneyAmount=%s, attempted transfer=%s"
                            .formatted(accountFrom.getId(), accountFrom.getMoneyAmount(), amount)
            );
        }
        accountFrom.setMoneyAmount(accountFrom.getMoneyAmount() - amount);

        int amountToTransfer = accountTo.getUser().getId().equals(accountFrom.getUser().getId())
                ? amount
                : (int) Math.round(amount * (1 - accountProperties.getTransferCommission()));
        accountTo.setMoneyAmount(accountTo.getMoneyAmount() + amountToTransfer);

        session.merge(accountFrom);
        session.merge(accountTo);
    }

    private void validatePositiveId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(fieldName + " must be > 0");
        }
    }

    private void validatePositiveAmount(Integer amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("amount must be > 0");
        }
    }
}
