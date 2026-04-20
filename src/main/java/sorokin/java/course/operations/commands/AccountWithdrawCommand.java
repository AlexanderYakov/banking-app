package sorokin.java.course.operations.commands;

import org.springframework.stereotype.Component;
import sorokin.java.course.util.TransactionManager;
import sorokin.java.course.operations.TransactionalCommand;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;

@Component
public class AccountWithdrawCommand extends TransactionalCommand {

    private final AccountService accountService;
    private final ConsoleInput consoleInput;

    public AccountWithdrawCommand(TransactionManager txManager,
                                  AccountService accountService,
                                  ConsoleInput consoleInput) {
        super(txManager);
        this.accountService = accountService;
        this.consoleInput = consoleInput;
    }

    @Override
    public void executeInTransaction() {
        Long accountId = consoleInput.readPositiveLong("Enter account id:", "account id");
        int amount = consoleInput.readPositiveInt("Enter amount:", "amount");
        accountService.withdraw(accountId, amount);
        System.out.println("Withdrawn " + amount + " from account " + accountId + ".");
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_WITHDRAW;
    }
}
