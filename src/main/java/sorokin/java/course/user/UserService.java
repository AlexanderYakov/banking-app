package sorokin.java.course.user;

import org.hibernate.Session;
import org.springframework.stereotype.Component;
import sorokin.java.course.util.TransactionManager;
import sorokin.java.course.account.AccountService;

import java.util.List;

@Component
public class UserService {

    private final TransactionManager txManager;
    private final AccountService accountService;

    public UserService(TransactionManager txManager, AccountService accountService) {
        this.txManager = txManager;
        this.accountService = accountService;
    }

    public User createUser(String login) {
        String normalizedLogin = validateLogin(login);

        Session session = txManager.getCurrentSession();

        Long count = session.createQuery(
                        "select count(u) from User u where u.login = :login", Long.class)
                .setParameter("login", normalizedLogin)
                .getSingleResult();

        if (count > 0) {
            throw new IllegalArgumentException("User already exists with login=%s"
                    .formatted(normalizedLogin));
        }

        var user = new User(normalizedLogin);
        session.persist(user);
        var defaultAccount = accountService.createAccount(user);
        user.addAccount(defaultAccount);

        return user;
    }

    public User findUserById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("user id must be > 0");
        }
        Session session = txManager.getCurrentSession();
        var user = session.find(User.class, id);
        if (user == null) {
            throw new IllegalArgumentException("No such user with id=%s".formatted(id));
        }
        return user;
    }

    public List<User> findAll() {
        Session session = txManager.getCurrentSession();

        return session.createQuery(
                "SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.accountList ORDER BY u.id",
                User.class
        ).getResultList();
    }

    private String validateLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("login must not be blank");
        }
        return login.trim();
    }
}
