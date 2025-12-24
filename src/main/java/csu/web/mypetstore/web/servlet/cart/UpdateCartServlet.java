package csu.web.mypetstore.web.servlet.cart;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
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
import java.util.Iterator;

public class UpdateCartServlet extends HttpServlet {

    private static final String CART_FORM = "/WEB-INF/jsp/cart/cart.jsp";
    private final CartItemDao cartItemDao = new CartItemDaoImpl();
    private final CartDao cartDao = new CartDaoImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account account = (Account) session.getAttribute("loginAccount");
        if (account == null) {
            resp.sendRedirect("signonForm");
            return;
        }

        Cart cart = cartDao.getCartByUserId(account.getUsername());
        if (cart == null) {
            req.getRequestDispatcher(CART_FORM).forward(req, resp);
            return;
        }

        Iterator<CartItem> cartItems = cart.getAllCartItems();
        while (cartItems.hasNext()) {
            CartItem cartItem = cartItems.next();
            String itemId = cartItem.getItem().getItemId();
            try {
                String quantityString = req.getParameter(itemId);
                int quantity = Integer.parseInt(quantityString);

                if (quantity < 1) {
                    // 数量小于1则删除
                    cartItems.remove();
                    cartItemDao.deleteCartItem(cartItem.getCartItemId());
                } else {
                    // 更新数量
                    cartItem.setQuantity(quantity);
                    cartItemDao.updateCartItem(cartItem);
                }
            } catch (Exception e) {
                // 忽略解析异常
            }
        }

        cartDao.updateCart(cart);
        session.setAttribute("cart", cart);
        req.getRequestDispatcher(CART_FORM).forward(req, resp);
    }
}