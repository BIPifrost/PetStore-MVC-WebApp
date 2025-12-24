package csu.web.mypetstore.web.servlet.account;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class NewAccountServlet extends HttpServlet {
    private static final String NEW_ACCOUNT_FORM = "/WEB-INF/jsp/account/newAccount.jsp";
    private static final String MAIN_FORM = "/WEB-INF/jsp/catalog/Main.jsp";

    // 【新增】验证码有效时间：5 分钟（毫秒）
    private static final long EXPIRATION_TIME = 5 * 60 * 1000;

    private String username;
    private String password;
    private String repeatedPassword;
    private String msg;

    private static final List<String> LANGUAGE_LIST = Arrays.asList("english", "japanese");
    private static final List<String> CATEGORY_LIST = Arrays.asList("FISH", "DOGS", "REPTILES", "CATS", "BIRDS");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 设置语言和分类列表到request中，供JSP使用
        req.setAttribute("languages", LANGUAGE_LIST);
        req.setAttribute("categories", CATEGORY_LIST);

        System.out.println(111);
        // 显示注册表单页面
        req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 获取用户基本信息
        this.username = req.getParameter("username");
        this.password = req.getParameter("password");
        this.repeatedPassword = req.getParameter("repeatedPassword");

        // 获取账户详细信息
        String firstName = req.getParameter("firstName");
        String lastName = req.getParameter("lastName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String address1 = req.getParameter("address1");
        String address2 = req.getParameter("address2");
        String city = req.getParameter("city");
        String state = req.getParameter("state");
        String zip = req.getParameter("zip");
        String country = req.getParameter("country");
        String submittedCode = req.getParameter("verificationCode");

        // 不自动创建新Session，只检查已存在的 Session
        HttpSession session = req.getSession(false);

        if (session == null) {
            req.setAttribute("newAccountMsg", "会话已过期，请重新填写。");
            req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
            return; // 阻止注册
        }

        // 从 Session 中取出存储的信息
        String storedCode = (String) session.getAttribute("verification_code");
        String storedEmail = (String) session.getAttribute("email_to_verify");
        Long timestamp = (Long) session.getAttribute("code_timestamp");

        // 检查是否已发送验证码或用户是否输入
        if (storedCode == null || timestamp == null || submittedCode == null || submittedCode.trim().isEmpty()) {
            req.setAttribute("newAccountMsg", "请先输入验证码并点击发送验证码。");
            req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
            return; // 阻止注册
        }

        // 1. 检查验证码是否过期
        if (System.currentTimeMillis() - timestamp > EXPIRATION_TIME) {
            // 清除过期的验证码
            session.removeAttribute("verification_code");
            session.removeAttribute("code_timestamp");
            session.removeAttribute("email_to_verify");

            req.setAttribute("newAccountMsg", "验证码已过期，请重新获取。");
            req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
            return; // 阻止注册
        }

        // 2. 检查验证码和邮箱是否匹配
        // 验证码不匹配 或 注册邮箱与发送验证码的邮箱不一致
        if (!submittedCode.equals(storedCode) || !email.equals(storedEmail)) {
            req.setAttribute("newAccountMsg", "验证码不正确或邮箱不匹配，请检查。");
            req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
            return; // 阻止注册
        }

        // 验证成功：清除 Session 中的验证信息，防止被二次使用
        session.removeAttribute("verification_code");
        session.removeAttribute("code_timestamp");
        session.removeAttribute("email_to_verify");

        // 获取偏好设置
        String languagePreference = req.getParameter("languagePreference");
        String favouriteCategoryId = req.getParameter("favouriteCategoryId");
        boolean listOption = "on".equals(req.getParameter("listOption"));
        boolean bannerOption = "on".equals(req.getParameter("bannerOption"));

        // 校验用户输入
        if (!validate()) {
            req.setAttribute("newAccountMsg", msg);
            req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
            return;
        }

        // 检查用户名是否已存在
        AccountService accountService = new AccountService();
        if (accountService.isUsernameExist(username)) {
            this.msg = "用户名已存在，请选择其他用户名";
            req.setAttribute("newAccountMsg", msg);
            req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
            return;
        }

        try {
            // 创建新账户对象
            Account newAccount = new Account();
            newAccount.setUsername(username);
            newAccount.setPassword(password);
            newAccount.setFirstName(firstName);
            newAccount.setLastName(lastName);
            newAccount.setEmail(email);
            newAccount.setPhone(phone);
            newAccount.setAddress1(address1);
            newAccount.setAddress2(address2);
            newAccount.setCity(city);
            newAccount.setState(state);
            newAccount.setZip(zip);
            newAccount.setCountry(country);
            newAccount.setLanguagePreference(languagePreference);
            newAccount.setFavouriteCategoryId(favouriteCategoryId);
            newAccount.setListOption(listOption);
            newAccount.setBannerOption(bannerOption);
            newAccount.setStatus("OK"); // 默认状态

            // 保存账户到数据库
            boolean success = accountService.insertAccount(newAccount);

            if (success) {

                // 注册成功，自动登录
                newAccount.setPassword(null);

                HttpSession newsession = req.getSession();
                session.setAttribute("loginAccount", newAccount);

                // 如果用户启用了收藏列表，则加载
                if (newAccount.isListOption()) {
                    CatalogService catalogService = new CatalogService();
                    List<Product> myList = catalogService.getProductListByCategory(newAccount.getFavouriteCategoryId());
                    newsession.setAttribute("myList", myList);
                }

                resp.sendRedirect("mainForm");
            } else {
                this.msg = "系统错误，注册失败";
                req.setAttribute("newAccountMsg", msg);
                req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
            }

        } catch (Exception e) {
            e.printStackTrace();
            this.msg = "系统错误，注册失败: " + e.getMessage();
            req.setAttribute("newAccountMsg", msg);
            req.getRequestDispatcher(NEW_ACCOUNT_FORM).forward(req, resp);
        }
    }

    private boolean validate() {
        if (username == null || username.trim().isEmpty()) {
            this.msg = "用户名不能为空";
            return false;
        }
        if (password == null || password.trim().isEmpty()) {
            this.msg = "密码不能为空";
            return false;
        }
        if(!password.equals(repeatedPassword)) {
            this.msg = "密码输入不一致";
            return false;
        }
        return true;
    }
}
