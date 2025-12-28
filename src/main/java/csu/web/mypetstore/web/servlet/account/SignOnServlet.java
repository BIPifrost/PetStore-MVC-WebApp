package csu.web.mypetstore.web.servlet.account;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.domain.UserOperationLog;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.impl.CartDaoImpl;
import csu.web.mypetstore.persistance.impl.UserOperationLogDaoImpl;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

public class SignOnServlet extends HttpServlet {

    private static final String SIGN_ON_FORM = "/WEB-INF/jsp/account/signon.jsp";

    private String username, password;

    private String msg;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 【新增】1. 图形验证码校验开始
        String submittedCaptcha = req.getParameter("captchaInput"); // 获取用户输入的验证码
        HttpSession session = req.getSession(false); // 尝试获取已有的 Session

        if (session == null) {
            // 如果 Session 不存在，可能是会话过期
            req.setAttribute("signOnMsg", "会话已过期，请重新尝试。");
            req.getRequestDispatcher(SIGN_ON_FORM).forward(req, resp);
            return;
        }

        String storedCaptcha = (String) session.getAttribute("captcha_code"); // 获取 Session 中存储的正确验证码

        // 校验图形验证码
        if (submittedCaptcha == null || storedCaptcha == null || !submittedCaptcha.equalsIgnoreCase(storedCaptcha)) {

            // 验证失败后应清除 Session 中的验证码，防止重试攻击
            session.removeAttribute("captcha_code");

            req.setAttribute("signOnMsg", "图形验证码错误，请重新输入。");
            req.getRequestDispatcher(SIGN_ON_FORM).forward(req, resp);
            return; // 阻止后续登录逻辑
        }

        // 验证成功后，立即清除 Session 中的图形码，防止被二次使用
        session.removeAttribute("captcha_code");

        // 【图形验证码校验结束】

        this.username = req.getParameter("username");
        this.password = req.getParameter("password");

        //校验用户输入的正确性
        if(!validate()) {
            req.setAttribute("signOnMsg", msg);
            req.getRequestDispatcher(SIGN_ON_FORM).forward(req, resp);
        }else {
            AccountService accountService = new AccountService();
            Account loginAccount = accountService.getAccount(username, password);
            if(loginAccount == null) {
                this.msg = "用户名或密码错误";
                req.setAttribute("signOnMsg", msg);
                req.getRequestDispatcher(SIGN_ON_FORM).forward(req, resp);
            }else{
                loginAccount.setPassword(null);
                HttpSession TrueSession = req.getSession();
                TrueSession.setAttribute("loginAccount", loginAccount);

                CartDao cartDao = new CartDaoImpl();
                Cart userCart = cartDao.getCartByUserId(loginAccount.getUsername());
                if (userCart == null) {
                    userCart = new Cart();
                    userCart.setUserId(loginAccount.getUsername());
                    cartDao.saveCart(userCart); // 保存到数据库
                }
                TrueSession.setAttribute("cart", userCart); // 存入Session

                if(loginAccount.isListOption()) {
                    CatalogService catalogService = new CatalogService();
                    List<Product> myList = catalogService.getProductListByCategory(loginAccount.getFavouriteCategoryId());
                    TrueSession.setAttribute("myList", myList);
                }

                resp.sendRedirect("mainForm");
                // 假设登录成功后执行以下代码
                UserOperationLog log = new UserOperationLog();
                log.setUserId(loginAccount.getUsername());
                log.setOperationType("LOGIN");
                log.setDetails("用户登录系统");
                new UserOperationLogDaoImpl().insertLog(log);
            }
        }

    }

    private boolean validate() {
        if (this.username == null || this.username.trim().equals("")) {
            this.msg = "用户名不能为空";
            return false;
        }
        if (this.password == null || this.password.trim().equals("")) {
            this.msg = "密码不能为空";
            return false;
        }
        return true;
    }

}
