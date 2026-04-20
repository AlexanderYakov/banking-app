package sorokin.java.course.operations.commands;

import org.springframework.stereotype.Component;
import sorokin.java.course.util.TransactionManager;
import sorokin.java.course.operations.TransactionalCommand;
import sorokin.java.course.console.ConsoleInput;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.user.UserService;

@Component
public class CreateUserCommand extends TransactionalCommand {

    private final UserService userService;
    private final ConsoleInput consoleInput;

    public CreateUserCommand(TransactionManager txManager,
                             UserService userService,
                             ConsoleInput consoleInput) {
        super(txManager);
        this.userService = userService;
        this.consoleInput = consoleInput;
    }

    @Override
    public void executeInTransaction() {
        String login = consoleInput.readRequiredString("Enter login:", "login");
        var user = userService.createUser(login);
        System.out.println("User created: " + user);
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.USER_CREATE;
    }
}
