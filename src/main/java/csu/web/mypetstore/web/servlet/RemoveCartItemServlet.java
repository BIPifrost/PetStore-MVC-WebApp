package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.CartItemDao;
import csu.web.mypetstore.persistance.impl.CartDaoImpl;
import csu.web.mypetstore.persistance.impl.CartItemDaoImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class RemoveCartItemServlet extends HttpServlet {

    private static final String ERROR_FORM = "/WEB-INF/jsp/common/error.jsp";
    private static final String CART_FORM = "/WEB-INF/jsp/cart/cart.jsp";
    private final CartItemDao cartItemDao = new CartItemDaoImpl();
    private final CartDao cartDao = new CartDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account account = (Account) session.getAttribute("loginAccount");
        if (account == null) {
            resp.sendRedirect("signonForm");
            return;
        }

        Cart cart = cartDao.getCartByUserId(account.getUsername());
        String workingItemId = req.getParameter("workingItemId");

        CartItem cartItem = cart.getItemById(workingItemId);
        if (cartItem == null) {
            session.setAttribute("errorMsg", "尝试删除不存在的购物项");
            req.getRequestDispatcher(ERROR_FORM).forward(req, resp);
        } else {
            // 从内存和数据库中删除
            cart.removeItemById(workingItemId);
            cartItemDao.deleteCartItem(cartItem.getCartItemId());
            cartDao.updateCart(cart);
            session.setAttribute("cart", cart);
            req.getRequestDispatcher(CART_FORM).forward(req, resp);
        }
    }
}
