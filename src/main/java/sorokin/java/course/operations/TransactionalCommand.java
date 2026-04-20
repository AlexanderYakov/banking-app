package sorokin.java.course.operations;

import sorokin.java.course.util.TransactionManager;

public abstract class TransactionalCommand implements OperationCommand {
    protected final TransactionManager txManager;

    protected TransactionalCommand(TransactionManager txManager) {
        this.txManager = txManager;
    }

    @Override
    public void execute() {
        try {
            txManager.beginTransaction();

            executeInTransaction();

            txManager.commit();

        } catch (Exception e) {
            txManager.rollback();
            handleError(e);
        }
    }

    protected abstract void executeInTransaction();

    protected void handleError(Exception e) {
        System.out.println("Error: " + e.getMessage());
    }
}
