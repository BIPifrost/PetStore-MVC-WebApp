package csu.web.mypetstore.web.servlet.account;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.OperationType;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.CatalogService;
import csu.web.mypetstore.persistance.LogUtils;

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

        // 检查用户是否已登录：未登录则重定向到登录页
        if (loginAccount == null) {
            resp.sendRedirect("signon");
            return;
        }

        // 传递语言/分类列表到JSP（用于下拉框渲染）
        // 【新增/保留】设置一个属性，标记当前请求来自编辑页面
        req.setAttribute("isEditPage", true);

        // 设置语言和分类列表到request中，供JSP使用
        req.setAttribute("languages", LANGUAGE_LIST);
        req.setAttribute("categories", CATEGORY_LIST);

        // 转发到编辑表单页（预填充当前登录用户信息）
        req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account loginAccount = (Account) session.getAttribute("loginAccount");

        // 1. 登录校验：未登录则跳转到登录页
        if (loginAccount == null) {
            resp.sendRedirect("signon");
            return;
        }

        String username = loginAccount.getUsername();

        // 2. 获取表单提交的所有数据
        this.password = req.getParameter("password"); // 新密码（可为空，空则不更新）
        this.repeatedPassword = req.getParameter("repeatedPassword"); // 重复新密码

        // 账户基本信息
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

        // 偏好设置（语言、收藏分类、列表显示、横幅显示）
        String languagePreference = req.getParameter("languagePreference");
        String favouriteCategoryId = req.getParameter("favouriteCategoryId");
        boolean listOption = "on".equals(req.getParameter("listOption")); // 复选框选中则为true
        boolean bannerOption = "on".equals(req.getParameter("bannerOption"));

        // 3. 密码校验：如果输入了新密码，校验一致性（空则跳过校验）
        if (!validatePassword()) {
            req.setAttribute("languages", LANGUAGE_LIST);
            req.setAttribute("categories", CATEGORY_LIST);
            req.setAttribute("editAccountMsg", msg);
            req.setAttribute("isEditPage", true);
            req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
            return;
        }

        try {
            AccountService accountService = new AccountService();

            // 4. 获取更新前的原始账户信息（关键：用于获取oldName）
            Account currentAccount = accountService.getAccount(username);
            if (currentAccount == null) {
                this.msg = "账户不存在";
                req.setAttribute("editAccountMsg", msg);
                req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
                return;
            }

            // 保存更新前的姓名（修复oldName未定义问题）
            String oldName = currentAccount.getFirstName() + currentAccount.getLastName();

            // 5. 更新账户信息（覆盖原始数据）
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

            // 6. 密码更新：仅当新密码不为空时才更新（避免覆盖为空）
            if (password != null && !password.trim().isEmpty()) {
                currentAccount.setPassword(password);
            }

            // 7. 提交更新到数据库（仅需调用一次，原代码重复调用了updateAccount）
            accountService.updateAccount(currentAccount);

            // 8. 构建更新后的账户信息（清除密码，避免Session中存储敏感数据）
            Account updatedAccount = currentAccount; // 无需重新查询，currentAccount已是最新
            updatedAccount.setPassword(null); // 清除密码（安全优化）

            // 9. 更新Session中的登录信息（保证后续请求使用最新数据）
            session.setAttribute("loginAccount", updatedAccount);

            // 10. 同步更新收藏商品列表（如果用户开启了“列表显示”偏好）
            if (updatedAccount.isListOption() && updatedAccount.getFavouriteCategoryId() != null) {
                try {
                    CatalogService catalogService = new CatalogService();
                    List<Product> myList = catalogService.getProductListByCategory(updatedAccount.getFavouriteCategoryId());
                    session.setAttribute("myList", myList); // 存入Session，供JSP展示
                } catch (Exception e) {
                    System.err.println("加载收藏商品列表失败：" + e.getMessage());
                    // 收藏列表加载失败不影响主流程，仅打印日志
                }
            }

            // 11. 记录操作日志（修复oldName后，正常记录）
            String newName = updatedAccount.getFirstName() + updatedAccount.getLastName();
            LogUtils.recordLog(
                    updatedAccount.getUsername(),
                    OperationType.UPDATE_ACCOUNT,
                    updatedAccount.getUsername(),
                    "更新用户信息：姓名从'" + oldName + "'改为'" + newName + "'"
            );

            // 12. 更新成功，重定向到主页面（重定向避免表单重复提交）
            resp.sendRedirect("mainForm");

        } catch (Exception e) {
            e.printStackTrace();
            this.msg = "系统错误，更新账户失败：" + e.getMessage();
            // 异常时返回编辑页，显示错误信息
            req.setAttribute("languages", LANGUAGE_LIST);
            req.setAttribute("categories", CATEGORY_LIST);
            req.setAttribute("editAccountMsg", msg);
            req.setAttribute("isEditPage", true);
            req.getRequestDispatcher(EDIT_ACCOUNT_FORM).forward(req, resp);
        }
    }

    /**
     * 密码校验逻辑：仅当输入新密码时才校验（空则跳过）
     */
    private boolean validatePassword() {
        // 只有当新密码或重复密码不为空时，才需要校验
        if ((password != null && !password.trim().isEmpty()) ||
                (repeatedPassword != null && !repeatedPassword.trim().isEmpty())) {
            // 新密码为空
            if (password == null || password.trim().isEmpty()) {
                this.msg = "新密码不能为空";
                return false;
            }
            // 重复密码为空
            if (repeatedPassword == null || repeatedPassword.trim().isEmpty()) {
                this.msg = "重复密码不能为空";
                return false;
            }
            // 两次密码不一致
            if (!password.equals(repeatedPassword)) {
                this.msg = "两次输入的密码不一致";
                return false;
            }
        }
        return true;
    }
}
