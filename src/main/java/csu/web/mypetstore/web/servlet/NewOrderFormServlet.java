package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.domain.LineItem;
import csu.web.mypetstore.domain.Order;
import csu.web.mypetstore.domain.Sequence;
import csu.web.mypetstore.persistance.DBUtil;
import csu.web.mypetstore.persistance.ItemDao;
import csu.web.mypetstore.persistance.LineItemDao;
import csu.web.mypetstore.persistance.OrderDao;
import csu.web.mypetstore.persistance.SequenceDao;
import csu.web.mypetstore.persistance.impl.ItemDaoImpl;
import csu.web.mypetstore.persistance.impl.LineItemDaoImpl;
import csu.web.mypetstore.persistance.impl.OrderDaoImpl;
import csu.web.mypetstore.persistance.impl.SequenceDaoImpl;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;


public class NewOrderFormServlet extends HttpServlet {

    private static final String NEW_ORDER_FORM = "/WEB-INF/jsp/order/NewOrderForm.jsp";
    private static final String ERROR_PAGE = "/WEB-INF/jsp/common/error.jsp";
    private static final String VIEW_ORDER = "/WEB-INF/jsp/order/viewOrder.jsp";
    private static final String SIGNON_FORM = "/signonForm";
    private static final String CONFIRM_ORDER = "/WEB-INF/jsp/order/ConfirmOrder.jsp";
    private static final String SHIPPING_FORM = "/WEB-INF/jsp/order/ShippingForm.jsp";

    private OrderDao orderDao;
    private LineItemDao lineItemDao;
    private SequenceDao sequenceDao;
    private ItemDao itemDao;
    private AccountService accountService;
    private OrderService orderService;

    @Override
    public void init() {
        orderDao = new OrderDaoImpl();
        lineItemDao = new LineItemDaoImpl();
        sequenceDao = new SequenceDaoImpl();
        itemDao = new ItemDaoImpl();
        accountService = new AccountService();
        orderService=new OrderService(itemDao,orderDao,sequenceDao,lineItemDao);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account account = (Account) session.getAttribute("loginAccount");
        Cart cart = (Cart) session.getAttribute("cart");

        if (account == null) {
            session.setAttribute("message", "You must sign on before attempting to check out. Please sign on and try checking out again.");
            response.sendRedirect(request.getContextPath() + SIGNON_FORM);
            return;
        }


        Order order = new Order();
        order.initOrder(account, cart);
        session.setAttribute("order", order);
        session.setAttribute("shippingAddressRequired", false);
        session.setAttribute("confirmed", false);

        request.getRequestDispatcher(NEW_ORDER_FORM).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        Order order = (Order) session.getAttribute("order");
        Account account = (Account) session.getAttribute("loginAccount");
        Cart cart = (Cart) session.getAttribute("cart");

        if (order == null || account == null) {
            session.setAttribute("message", "You must sign on before attempting to check out. Please sign on and try checking out again.");
            response.sendRedirect(request.getContextPath() + SIGNON_FORM);
            return;
        }

        // 设置非配送信息（账单地址和支付信息）
        setNonShippingInfoFromRequest(order, request);

        boolean shippingAddressRequired = "true".equals(request.getParameter("shippingAddressRequired"))
                || "on".equals(request.getParameter("shippingAddressRequired"));

        if (shippingAddressRequired) {
            // 需要单独配送地址，跳转到配送地址填写页面
            request.getRequestDispatcher(SHIPPING_FORM).forward(request, response);
        } else {
            // 不需要单独配送地址，将账单地址复制为配送地址
            copyBillingToShipping(order);
            // 直接跳转到确认页面
            request.getRequestDispatcher(CONFIRM_ORDER).forward(request, response);
        }
    }

    /**
     * 从请求中设置非配送信息（账单地址和支付信息）
     */
    private void setNonShippingInfoFromRequest(Order order, HttpServletRequest request) {
        // 支付信息
        order.setCardType(getParameter(request, "order.cardType"));
        order.setCreditCard(getParameter(request, "order.creditCard"));
        order.setExpiryDate(getParameter(request, "order.expiryDate"));

        // 账单地址
        order.setBillToFirstName(getParameter(request, "order.billToFirstName"));
        order.setBillToLastName(getParameter(request, "order.billToLastName"));
        order.setBillAddress1(getParameter(request, "order.billAddress1"));
        order.setBillAddress2(getParameter(request, "order.billAddress2"));
        order.setBillCity(getParameter(request, "order.billCity"));
        order.setBillState(getParameter(request, "order.billState"));
        order.setBillZip(getParameter(request, "order.billZip"));
        order.setBillCountry(getParameter(request, "order.billCountry"));
    }

    /**
     * 将账单地址复制为配送地址
     */
    private void copyBillingToShipping(Order order) {
        order.setShipToFirstName(order.getBillToFirstName());
        order.setShipToLastName(order.getBillToLastName());
        order.setShipAddress1(order.getBillAddress1());
        order.setShipAddress2(order.getBillAddress2());
        order.setShipCity(order.getBillCity());
        order.setShipState(order.getBillState());
        order.setShipZip(order.getBillZip());
        order.setShipCountry(order.getBillCountry());
    }

    private String getParameter(HttpServletRequest req, String paramName) {
        String value = req.getParameter(paramName);
        return value != null ? value.trim() : "";
    }
}