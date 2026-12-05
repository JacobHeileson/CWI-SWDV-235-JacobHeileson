
package edu.cwi;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.SqlSession;
import io.javalin.http.Context;

public class AccountController {

    public static void renderAccount(Context ctx) {
        Integer loggedInId = ctx.cookieStore().get("user-id");

        if (loggedInId == null) {
            ctx.redirect("/public/unauthorized.html");
            return;
        }

        try (SqlSession session = MyBatisConfig.getSqlSessionFactory().openSession()) {
            AccountMapper accountMapper = session.getMapper(AccountMapper.class);

            Account account = accountMapper.findByUserId(loggedInId);

            if (account == null) {
                ctx.redirect("/public/unauthorized.html");
                return;
            }

            ctx.redirect("/account/" + account.getId());
        }
    }

    public static void renderAccountById(Context ctx) {
        Integer loggedInId = ctx.cookieStore().get("user-id");

        if (loggedInId == null) {
            ctx.redirect("/public/unauthorized.html");
            return;
        }

        int requestedAccountId;

        try {
            requestedAccountId = Integer.parseInt(ctx.pathParam("id"));
        } catch (NumberFormatException e) {
            ctx.status(400).result("Invalid account ID");
            return;
        }

        try (SqlSession session = MyBatisConfig.getSqlSessionFactory().openSession()) {
            AccountMapper accountMapper = session.getMapper(AccountMapper.class);
            TransactionMapper transactionMapper = session.getMapper(TransactionMapper.class);

            Account account = accountMapper.findByUserId(loggedInId);

            if (account == null || account.getId() != requestedAccountId) {
                ctx.status(404).result("Account not found");
                return;
            }

            List<Transaction> transactions =
                transactionMapper.findByAccountId(account.getId());

            ctx.render("jte/accountPage.jte", Map.of(
                "title", "Account Details",
                "account", account,
                "transactions", transactions
            ));
        }
    }
}

