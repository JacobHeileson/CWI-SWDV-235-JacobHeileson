
package edu.cwi;

import io.javalin.apibuilder.CrudHandler;
import io.javalin.http.Context;
import static j2html.TagCreator.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.math.BigDecimal;

public class TransactionsController implements CrudHandler {
    private final Map<String, String> transactions = new ConcurrentHashMap<>();
    private int nextId = 1;

    @Override
    public void getAll(Context ctx) {
        UserAccount account = new UserAccount(null, "Checking Account", null, 0.0, transactions);
        ctx.render("jte/accountPage.jte",
            Map.of("title", "Account Details", "account", account));
    }

    @Override
    public void getOne(Context ctx, String resourceId) {
        String transaction = transactions.get(resourceId);

        if (transaction != null) {
            ctx.html(
                html(
                    body(
                        h1("Transaction " + resourceId),
                        p("Amount: " + transaction)
                    )
                ).render()
            );
        } else {
            ctx.status(404).result("Transaction not found");
        }
    }

    @Override
    public void create(Context ctx) {
        String description = ctx.formParam("description");
        String amount = ctx.formParam("amount");
        String body = description + " - $" + amount;
        String id = String.valueOf(nextId++);

        transactions.put(id, body);
        ctx.redirect("/transactions");
    }

    @Override
    public void update(Context ctx, String resourceId) {
        if (transactions.containsKey(resourceId)) {
            String description = ctx.formParam("description");
            String amount = ctx.formParam("amount");
            String body = description + " - $" + amount;

            transactions.put(resourceId, body);
            ctx.redirect("/transactions");
        } else {
            ctx.status(404).result("Transaction not found");
        }
    }

    @Override
    public void delete(Context ctx, String resourceId) {
        if (transactions.remove(resourceId) != null) {
            ctx.redirect("/transactions");
        } else {
            ctx.status(404).result("Transaction not found");
        }
    }

    public void createForAccount(Context ctx) {
        Integer loggedInId = ctx.cookieStore().get("user-id");

        if (loggedInId == null) {
            ctx.redirect("/public/unauthorized.html");
            return;
        }

        int accountId;

        try {
            accountId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(400).result("Invalid account ID");
            return;
        }

        String type = ctx.formParam("transactionType");
        String amount = ctx.formParam("amount");
        String description = ctx.formParam("description");

        if (type == null || amount == null ||
            description == null || description.isBlank()) {
            ctx.status(400).result("Missing transaction information");
            return;
        }

        try (var session = MyBatisConfig.getSqlSessionFactory().openSession()) {
            AccountMapper accountMapper = session.getMapper(AccountMapper.class);
            TransactionMapper transactionMapper = session.getMapper(TransactionMapper.class);

            Account account = accountMapper.findByUserId(loggedInId);

            if (account == null || account.getId() != accountId) {
                ctx.status(404).result("Account not found");
                return;
            }

            BigDecimal transactionAmount = new BigDecimal(amount);
            TransactionType transactionType = TransactionType.valueOf(type);

            if (transactionAmount.compareTo(BigDecimal.ZERO) <= 0 ||
                (!transactionType.equals(TransactionType.DEPOSIT) &&
                 !transactionType.equals(TransactionType.WITHDRAWAL))) {
                ctx.status(400).result("Invalid transaction information");
                return;
            }

            Transaction transaction = new Transaction();
            transaction.setAccountId(accountId);
            transaction.setTransactionType(transactionType);
            transaction.setAmount(transactionAmount);
            transaction.setDescription(description);

            transactionMapper.insert(transaction);

            session.commit();

        } catch (IllegalArgumentException e) {
            ctx.status(400).result("Invalid transaction information");
            return;
        }

        ctx.redirect("/account/" + accountId);
    }
}
