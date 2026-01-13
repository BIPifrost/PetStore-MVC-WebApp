package csu.web.mypetstore.web.servlet.cart;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.OperationType;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.CartItemDao;
import csu.web.mypetstore.persistance.impl.CartDaoImpl;
import csu.web.mypetstore.persistance.impl.CartItemDaoImpl;
import csu.web.mypetstore.persistance.LogUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class RemoveCartItemServlet extends HttpServlet {

    private static final String ERROR_FORM = "/WEB-INF/jsp/common/error.jsp";
    private static final String CART_FORM = "/WEB-INF/jsp/cart/cart.jsp"; // 购物车页面
    // DAO实例（无状态，线程安全，可保留成员变量）
    private final CartItemDao cartItemDao = new CartItemDaoImpl();
    private final CartDao cartDao = new CartDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account account = (Account) session.getAttribute("loginAccount");
        String errorMsg = null;

        try {
            // 1. 登录校验：未登录重定向到登录表单页
            if (account == null) {
                resp.sendRedirect("signonForm");
                return;
            }
            String username = account.getUsername();

            // 2. 校验请求参数：workingItemId不能为空
            String workingItemId = req.getParameter("workingItemId");
            if (workingItemId == null || workingItemId.trim().isEmpty()) {
                errorMsg = "删除失败：商品ID不能为空";
                session.setAttribute("errorMsg", errorMsg);
                req.getRequestDispatcher(ERROR_FORM).forward(req, resp);
                return;
            }

            // 3. 查询用户购物车（校验购物车是否存在）
            Cart cart = cartDao.getCartByUserId(username);
            if (cart == null) {
                errorMsg = "删除失败：用户未创建购物车";
                session.setAttribute("errorMsg", errorMsg);
                req.getRequestDispatcher(ERROR_FORM).forward(req, resp);
                return;
            }

            // 4. 查找要删除的购物项（校验购物项是否存在）
            CartItem cartItem = cart.getItemById(workingItemId);
            if (cartItem == null) {
                errorMsg = "删除失败：购物车中不存在该商品（ID：" + workingItemId + "）";
                session.setAttribute("errorMsg", errorMsg);
                req.getRequestDispatcher(ERROR_FORM).forward(req, resp);
                return;
            }

            // 5. 核心操作：删除购物项（内存+数据库，保证事务一致性）
            // 步骤1：从内存购物车中移除商品（更新购物车总金额、数量等属性）
            cart.removeItemById(workingItemId);
            // 步骤2：删除数据库中的CartItem记录
            cartItemDao.deleteCartItem(cartItem.getCartItemId());
            // 步骤3：更新数据库中的Cart记录（同步总金额、商品数量等）
            cartDao.updateCart(cart);

            // 6. 同步Session中的购物车（保证页面展示最新数据）
            session.setAttribute("cart", cart);

            // 7. 操作成功：记录日志（仅在所有操作成功后记录）
            LogUtils.recordLog(
                    username,
                    OperationType.REMOVE_FROM_CART,
                    workingItemId,
                    "从购物车移除商品：商品ID=" + workingItemId + "，购物项ID=" + cartItem.getCartItemId()
            );

            // 8. 重定向到购物车页面（避免表单重复提交，刷新页面无副作用）
            resp.sendRedirect("cartForm"); // 假设cartForm对应购物车列表Servlet

        } catch (Exception e) {
            // 9. 异常处理：捕获所有异常，友好提示用户
            e.printStackTrace(); // 生产环境建议用日志框架（如Logback）记录堆栈，而非println
            errorMsg = "删除商品失败：系统异常（" + e.getMessage() + "）";
            session.setAttribute("errorMsg", errorMsg);
            req.getRequestDispatcher(ERROR_FORM).forward(req, resp);
        }
    }
}