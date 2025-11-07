package csu.web.mypetstore.web.servlet;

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

public class EditAccountServlet extends HttpServlet {
    private static final String EDIT_ACCOUNT_FORM = "/WEB-INF/jsp/account/editAccount.jsp";
    private static final String SIGN_ON_FORM = "/WEB-INF/jsp/account/signon.jsp";
    private static final String MAIN = "/WEB-INF/jsp/catalog/main.jsp";

    private static final List<String> LANGUAGE_LIST = Arrays.asList("english", "japanese");
    private static final List<String> CATEGORY_LIST = Arrays.asList("FISH", "DOGS", "REPTILES", "CATS", "BIRDS");

    private String password;
    private String repeatedPassword;
    private String msg;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account loginAccount = (Account) session.getAttribute("loginAccount");

        // 检查用户是否已登录
        if (loginAccount == null) {
            resp.sendRedirect("signon");
            return;
        }

        // 【新增/保留】设置一个属性，标记当前请求来自编辑页面
        req.setAttribute("isEditPage", true);

        // 设置语言和分类列表到request中，供JSP使用
        req.setAttribute("languages", LANGUAGE_LIST);
        req.setAttribute("categories", CATEGORY_LIST);

        // 显示编辑账户表单页面，预填充当前账户信息
        req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account loginAccount = (Account) session.getAttribute("loginAccount");

        // 检查用户是否已登录
        if (loginAccount == null) {
            resp.sendRedirect("signon");
            return;
        }

        String username = loginAccount.getUsername();

        // 获取表单数据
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

        // 获取偏好设置
        String languagePreference = req.getParameter("languagePreference");
        String favouriteCategoryId = req.getParameter("favouriteCategoryId");
        boolean listOption = "on".equals(req.getParameter("listOption"));
        boolean bannerOption = "on".equals(req.getParameter("bannerOption"));

        // 校验密码输入（如果提供了新密码）
        if (!validatePassword()) {
            // 重新设置语言和分类列表
            req.setAttribute("languages", LANGUAGE_LIST);
            req.setAttribute("categories", CATEGORY_LIST);
            req.setAttribute("editAccountMsg", msg);
            req.setAttribute("isEditPage", true);
            req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
            return;
        }

        try {
            AccountService accountService = new AccountService();

            // 获取当前账户的完整信息
            Account currentAccount = accountService.getAccount(username);
            if (currentAccount == null) {
                this.msg = "账户不存在";
                req.setAttribute("editAccountMsg", msg);
                req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
                return;
            }

            // 更新账户信息
            currentAccount.setFirstName(firstName);
            currentAccount.setLastName(lastName);
            currentAccount.setEmail(email);
            currentAccount.setPhone(phone);
            currentAccount.setAddress1(address1);
            currentAccount.setAddress2(address2);
            currentAccount.setCity(city);
            currentAccount.setState(state);
            currentAccount.setZip(zip);
            currentAccount.setCountry(country);
            currentAccount.setLanguagePreference(languagePreference);
            currentAccount.setFavouriteCategoryId(favouriteCategoryId);
            currentAccount.setListOption(listOption);
            currentAccount.setBannerOption(bannerOption);

            // 只有在提供了新密码时才更新密码
            if (password != null && !password.trim().isEmpty()) {
                currentAccount.setPassword(password);
            }

            // 更新账户信息到数据库
            accountService.updateAccount(currentAccount);

            // 重新获取更新后的账户信息（确保获取最新数据）
            Account updatedAccount = accountService.getAccount(username);
            updatedAccount.setPassword(null); // 清除密码

            // 更新session中的账户信息
            session.setAttribute("loginAccount", updatedAccount);

            // 更新收藏列表
            if (updatedAccount.isListOption() && updatedAccount.getFavouriteCategoryId() != null) {
                try {
                    CatalogService catalogService = new CatalogService();
                    List<Product> myList = catalogService.getProductListByCategory(updatedAccount.getFavouriteCategoryId());
                    session.setAttribute("myList", myList);
                } catch (Exception e) {
                    // 如果加载收藏列表失败，不影响主要功能
                    System.err.println("Failed to load favorite list: " + e.getMessage());
                }
            }

            // 更新成功，重定向到主页面
            resp.sendRedirect("mainForm");

        } catch (Exception e) {
            e.printStackTrace();
            this.msg = "系统错误，更新账户信息失败: " + e.getMessage();
            // 重新设置语言和分类列表
            req.setAttribute("languages", LANGUAGE_LIST);
            req.setAttribute("categories", CATEGORY_LIST);
            req.setAttribute("editAccountMsg", msg);
            req.setAttribute("isEditPage", true);
            req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
        }
    }

    private boolean validatePassword() {
        // 如果提供了新密码，则验证
        if ((password != null && !password.trim().isEmpty()) ||
                (repeatedPassword != null && !repeatedPassword.trim().isEmpty())) {
            if (password == null || password.trim().isEmpty()) {
                this.msg = "新密码不能为空";
                return false;
            }
            if (repeatedPassword == null || repeatedPassword.trim().isEmpty()) {
                this.msg = "重复密码不能为空";
                return false;
            }
            if (!password.equals(repeatedPassword)) {
                this.msg = "两次输入的密码不一致";
                return false;
            }
        }
        return true;
    }
}
