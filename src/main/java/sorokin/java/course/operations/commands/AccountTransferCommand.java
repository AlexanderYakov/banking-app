package sorokin.java.course.operations.commands;

import org.springframework.stereotype.Component;
import sorokin.java.course.util.TransactionManager;
import sorokin.java.course.operations.TransactionalCommand;
import sorokin.java.course.account.AccountService;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;

@Component
public class AccountTransferCommand extends TransactionalCommand {

    private final AccountService accountService;
    private final ConsoleInput consoleInput;

    public AccountTransferCommand(TransactionManager txManager,
                                  AccountService accountService,
                                  ConsoleInput consoleInput) {
        super(txManager);
        this.accountService = accountService;
        this.consoleInput = consoleInput;
    }

    @Override
    public void executeInTransaction() {
        Long fromAccountId = consoleInput.readPositiveLong("Enter source account id:", "source account id");
        Long toAccountId = consoleInput.readPositiveLong("Enter target account id:", "target account id");
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("source and target account id must be different");
        }
        int amount = consoleInput.readPositiveInt("Enter amount:", "amount");
        accountService.transfer(fromAccountId, toAccountId, amount);
        System.out.println("Transfer completed from account " + fromAccountId + " to account " + toAccountId + ".");
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_TRANSFER;
    }
}
