package sorokin.java.course.operations.commands;

import org.springframework.stereotype.Component;
import sorokin.java.course.util.TransactionManager;
import sorokin.java.course.operations.TransactionalCommand;
import sorokin.java.course.operations.ConsoleOperationType;
import sorokin.java.course.user.UserService;

@Component
public class ShowAllUsersCommand extends TransactionalCommand {

    private final UserService userService;

    public ShowAllUsersCommand(TransactionManager txManager,
                               UserService userService) {
        super(txManager);
        this.userService = userService;
    }

    @Override
    public void executeInTransaction() {
        System.out.println("List of all users:");
        userService.findAll().forEach(System.out::println);
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.SHOW_ALL_USERS;
    }
}
