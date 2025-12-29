package csu.web.mypetstore.web.servlet.cart;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.impl.CartDaoImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class CartFormServlet extends HttpServlet {

    private static final String CART_FORM = "/WEB-INF/jsp/cart/cart.jsp";


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account loginAccount = (Account) session.getAttribute("loginAccount");

        // 未登录则跳转到登录页
        if (loginAccount == null) {
            resp.sendRedirect("signonForm");
            return;
        }

        // 【新增逻辑】从Session获取购物车，无则加载
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            CartDao cartDao = new CartDaoImpl();
            cart = cartDao.getCartByUserId(loginAccount.getUsername());
            // 初始化空购物车（避免页面空指针）
            if (cart == null) {
                cart = new Cart();
                cart.setUserId(loginAccount.getUsername());
            }
            session.setAttribute("cart", cart); // 更新Session
        }

        // 将购物车数据传递给页面
        req.setAttribute("cart", cart);
        req.getRequestDispatcher(CART_FORM).forward(req, resp);
    }
}