package sorokin.java.course.util;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionManager {
    private final SessionFactory sessionFactory;
    private final ThreadLocal<Transaction> currentTransaction = new ThreadLocal<>();

    public TransactionManager(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    public void beginTransaction() {
        Session session = getCurrentSession();
        if (!session.getTransaction().isActive()) {
            currentTransaction.set(session.beginTransaction());
        }
    }

    public void commit() {
        Transaction tx = currentTransaction.get();
        if (tx != null && tx.isActive()) {
            tx.commit();
            currentTransaction.remove();
        }
    }

    public void rollback() {
        Transaction tx = currentTransaction.get();
        if (tx != null && tx.isActive()) {
            tx.rollback();
            currentTransaction.remove();
        }
    }

    public boolean isActive() {
        Transaction tx = currentTransaction.get();
        return tx != null && tx.isActive();
    }
}
