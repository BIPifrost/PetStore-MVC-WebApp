package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.CartItemDao;
import csu.web.mypetstore.persistance.impl.CartDaoImpl;
import csu.web.mypetstore.persistance.impl.CartItemDaoImpl;
import csu.web.mypetstore.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class AddItemToCartServlet extends HttpServlet {

    private static final String CART_FORM = "/WEB-INF/jsp/cart/cart.jsp";
    private static final String SIGNON_FORM = "/WEB-INF/jsp/account/signon.jsp";

    private final CartDao cartDao = new CartDaoImpl();
    private final CartItemDao cartItemDao = new CartItemDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Account account = (Account) session.getAttribute("loginAccount");

        // 验证登录状态
        if (account == null) {
            session.setAttribute("message", "请先登录");
            req.getRequestDispatcher(SIGNON_FORM).forward(req, resp);
            return;
        }

        String workingItemId = req.getParameter("workingItemId");
        Cart cart = cartDao.getCartByUserId(account.getUsername());

        // 购物车不存在则创建
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(account.getUsername());
            cartDao.saveCart(cart);
        }

        CatalogService catalogService = new CatalogService();
        Item item = catalogService.getItem(workingItemId);
        boolean isInStock = catalogService.isItemInStock(workingItemId);

        if (cart.containsItemId(workingItemId)) {
            // 已存在则更新数量
            CartItem cartItem = cart.getItemById(workingItemId);
            cartItem.incrementQuantity();
            cartItemDao.updateCartItem(cartItem);
        } else {
            // 新增购物项
            CartItem cartItem = new CartItem();
            cartItem.setCartId(cart.getCartId());
            cartItem.setItem(item);
            cartItem.setQuantity(1);
            cartItem.setInStock(isInStock);
            cart.addItem(cartItem);
            cartItemDao.saveCartItem(cartItem);
        }

        // 更新购物车时间
        cartDao.updateCart(cart);
        session.setAttribute("cart", cart);
        req.getRequestDispatcher(CART_FORM).forward(req, resp);
    }
}
