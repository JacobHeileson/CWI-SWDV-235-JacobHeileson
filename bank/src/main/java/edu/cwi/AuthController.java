
package edu.cwi;

import io.javalin.http.Context;
import org.apache.ibatis.session.SqlSession;

public class AuthController {

    public static void authenticate(Context ctx) {

        UsersController usersController = new UsersController();

        String username = ctx.formParam("username");
        String password = ctx.formParam("password");

        User user = usersController.authenticateUser(ctx, username, password);

        if (user != null) {
            ctx.cookieStore().set("user-id", user.getId());
            ctx.cookieStore().set("user-role", user.getRole());

            try (SqlSession session = MyBatisConfig.getSqlSessionFactory().openSession()) {

                AccountMapper accountMapper = session.getMapper(AccountMapper.class);
                Account account = accountMapper.findByUserId(user.getId());

                if (account != null) {
                    ctx.redirect("/account/" + account.getId());
                } else {
                    ctx.redirect("/public/unauthorized.html");
                }
            }

        } else {
            ctx.cookieStore().clear();
            ctx.redirect("/unauthorized.html");
        }
    }

    public static void logout(Context ctx) {
        ctx.cookieStore().clear();
        ctx.redirect("/");
    }
}
