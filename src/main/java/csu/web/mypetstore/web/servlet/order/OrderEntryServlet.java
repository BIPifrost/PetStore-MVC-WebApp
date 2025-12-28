package csu.web.mypetstore.web.servlet.order;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.Order;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Date;

public class OrderEntryServlet extends HttpServlet {
    private static final String SIGNON_FORM = "/signonForm";
    private static final String ORDER_ENTRY_JSP = "/WEB-INF/jsp/order/orderEntry.jsp";
    private static final String ERROR_PAGE = "/WEB-INF/jsp/common/error.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();

        // 1. 验证登录状态
        Account account = (Account) session.getAttribute("loginAccount");
        if (account == null) {
            session.setAttribute("message", "Please login first!");
            resp.sendRedirect(req.getContextPath() + SIGNON_FORM);
            return;
        }

        // 2. 验证购物车
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.getCartItemList() == null || cart.getCartItemList().isEmpty()) {
            req.setAttribute("message", "Your cart is empty. Please add items to your cart before checkout.");
            req.getRequestDispatcher(ERROR_PAGE).forward(req, resp);
            return;
        }

        // 3. 初始化订单对象（如果不存在）
        Order order = (Order) session.getAttribute("order");
        if (order == null) {
            order = new Order();

            // 从账户信息初始化默认账单地址
            order.setBillToFirstName(account.getFirstName());
            order.setBillToLastName(account.getLastName());
            order.setBillAddress1(account.getAddress1());
            order.setBillAddress2(account.getAddress2());
            order.setBillCity(account.getCity());
            order.setBillState(account.getState());
            order.setBillZip(account.getZip());
            order.setBillCountry(account.getCountry());

            // 复制账单地址到收货地址（默认相同）
            order.setShipToFirstName(account.getFirstName());
            order.setShipToLastName(account.getLastName());
            order.setShipAddress1(account.getAddress1());
            order.setShipAddress2(account.getAddress2());
            order.setShipCity(account.getCity());
            order.setShipState(account.getState());
            order.setShipZip(account.getZip());
            order.setShipCountry(account.getCountry());

            session.setAttribute("order", order);
        }

        // 4. 传递当前日期
        req.setAttribute("currentDate", new Date());

        // 5. 转发到订单页面
        req.getRequestDispatcher(ORDER_ENTRY_JSP).forward(req, resp);
    }
}