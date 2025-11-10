package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.*;
import csu.web.mypetstore.persistance.*;
import csu.web.mypetstore.persistance.impl.*;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.OrderService;
import csu.web.mypetstore.util.LogUtils;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.Iterator;

public class ConfirmOrderServlet extends HttpServlet {

    private static final String NEW_ORDER_FORM = "/WEB-INF/jsp/order/newOrderForm.jsp";
    private static final String ERROR_PAGE = "/WEB-INF/jsp/common/error.jsp";
    private static final String VIEW_ORDER = "/WEB-INF/jsp/order/viewOrder.jsp";
    private static final String SIGNON_FORM = "/signonForm";
    private static final String CONFIRM_ORDER = "/WEB-INF/jsp/order/confirmOrder.jsp";
    private static final String SHIPPING_FORM = "/WEB-INF/jsp/order/shippingForm.jsp";

    private OrderDao orderDao;
    private LineItemDao lineItemDao;
    private SequenceDao sequenceDao;
    private ItemDao itemDao;
    private AccountService accountService;
    private OrderService orderService;
    private CartItemDao cartItemDao=new CartItemDaoImpl();
    private  CartDao cartDao=new CartDaoImpl();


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
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();

        Account account = (Account) session.getAttribute("loginAccount");
        if (account == null) {
            resp.sendRedirect(req.getContextPath() + SIGNON_FORM);
            return;
        }

        try {
            Order order = (Order) session.getAttribute("order");
            if (order == null) {
                req.setAttribute("error", "订单信息丢失，请重新下单");
                req.getRequestDispatcher("/WEB-INF/jsp/common/error.jsp").forward(req, resp);
                return;
            }

            // 设置配送信息
            setShippingInfoFromRequest(order, req);

            // 设置订单基础信息
            order.setUsername(account.getUsername());
            order.setOrderDate(new java.util.Date());

            // 验证订单
            if (!validateOrder(order)) {
                req.setAttribute("error", "必要信息填写不完整，请检查后重新提交");
                req.getRequestDispatcher(CONFIRM_ORDER).forward(req, resp);
                return;
            }

            session.setAttribute("order", order);
            req.getRequestDispatcher(CONFIRM_ORDER).forward(req, resp);

        } catch (Exception e) {
            e.printStackTrace();
            req.setAttribute("error", "订单处理失败: " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/common/error.jsp").forward(req, resp);
        }
    }

    /**
     * 从请求中设置配送信息
     */
    private void setShippingInfoFromRequest(Order order, HttpServletRequest req) {
        order.setShipToFirstName(getParameter(req, "order.shipToFirstName"));
        order.setShipToLastName(getParameter(req, "order.shipToLastName"));
        order.setShipAddress1(getParameter(req, "order.shipAddress1"));
        order.setShipAddress2(getParameter(req, "order.shipAddress2"));
        order.setShipCity(getParameter(req, "order.shipCity"));
        order.setShipState(getParameter(req, "order.shipState"));
        order.setShipZip(getParameter(req, "order.shipZip"));
        order.setShipCountry(getParameter(req, "order.shipCountry"));
    }

    private String getParameter(HttpServletRequest req, String paramName) {
        String value = req.getParameter(paramName);
        return value != null ? value.trim() : "";
    }

    // 订单验证方法保持不变
    private boolean validateOrder(Order order) {
        if (order.getCardType() == null || order.getCardType().isEmpty()) {
            return false;
        }
        if (order.getCreditCard() == null || order.getCreditCard().isEmpty()) {
            return false;
        }
        if (order.getBillToFirstName() == null || order.getBillToFirstName().isEmpty()) {
            return false;
        }
        if (order.getBillAddress1() == null || order.getBillAddress1().isEmpty()) {
            return false;
        }
        return true;
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account account = (Account) session.getAttribute("loginAccount");

        if (account == null) {
            session.setAttribute("message", "You must sign on before attempting to check out. Please sign on and try checking out again.");
            response.sendRedirect(request.getContextPath() + SIGNON_FORM);
            return;
        }

        Order order = (Order) session.getAttribute("order");
        Connection conn = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 获取订单ID
            int orderId = getNextId("ordernum", conn);
            order.setOrderId(orderId);

            // 插入订单信息
            orderService.insertOrder(order);

            // 订单创建成功后
            LogUtils.recordLog(
                    account.getUsername(),
                    OperationType.CREATE_ORDER,
                    String.valueOf(orderId),
                    "创建订单：ID=" + orderId + "，总金额=" + order.getTotalPrice()
            );

            // 清空整个购物车
            String username = account.getUsername();
            Cart cart = cartDao.getCartByUserId(username);
            if (cart != null) {
                // 删除购物车中的所有商品项
                for (CartItem cartItem : cart.getCartItemList()) {
                    cartItemDao.deleteCartItem(cartItem.getCartItemId());
                }

                // 清空购物车对象（不需要设置subTotal和numberOfItems）
                // 因为它们是计算属性，清空itemList后会自动更新
                cart.getCartItemList().clear();

                // 更新购物车（如果需要记录更新时间等）
                cart.setUpdatedTime(new Date()); // 设置更新时间
                cartDao.updateCart(cart);

                // 更新session中的购物车
                session.setAttribute("cart", cart);
            }

            conn.commit();

            // 设置成功信息并跳转到订单查看页面
            session.setAttribute("order", order);
            session.setAttribute("message", "Thank you, your order has been submitted.");
            request.getRequestDispatcher(VIEW_ORDER).forward(request, response);

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            request.setAttribute("message", "Order creation failed: " + e.getMessage());
            request.getRequestDispatcher(ERROR_PAGE).forward(request, response);
        } finally {
            DBUtil.closeConnection(conn);
        }
    }
    private int getNextId(String name, Connection conn) throws SQLException {
        Sequence sequence = new Sequence();
        sequence.setName(name);
        Sequence result = sequenceDao.getSequence(sequence);

        if (result == null) {
            throw new SQLException("Error: No sequence found for " + name);
        }

        int nextId = result.getNextId();
        Sequence newSequence = new Sequence(name, nextId + 1);
        sequenceDao.updateSequence(newSequence);

        return nextId;
    }

    // 新增：清空购物车（替代cart.clear()）
    private void clearCart(Cart cart) {
        Iterator<CartItem> iterator = cart.getCartItemList().iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            iterator.remove(); // 使用迭代器的remove方法，而不是集合的remove
        }
    }
}