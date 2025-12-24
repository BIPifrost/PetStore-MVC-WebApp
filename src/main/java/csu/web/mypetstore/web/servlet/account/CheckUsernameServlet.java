package csu.web.mypetstore.web.servlet.account;

import csu.web.mypetstore.service.AccountService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class CheckUsernameServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        resp.setContentType("text/plain;charset=utf-8");

        // TODO: 检查用户名是否已存在
        if (username == null || username.trim().isEmpty()) {
            resp.getWriter().write(""); // 用户名为空时不提示
            return;
        }
        AccountService service = new AccountService();
        boolean exists = service.isUsernameExist(username);

        if (exists) {
            // 返回给前端的消息
            resp.getWriter().write("Exit");
        } else {
            resp.getWriter().write("Not Exit");
        }
    }
}
