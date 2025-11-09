package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.*;
import csu.web.mypetstore.persistance.*;
import csu.web.mypetstore.persistance.impl.ItemDaoImpl;
import csu.web.mypetstore.persistance.impl.LineItemDaoImpl;
import csu.web.mypetstore.persistance.impl.OrderDaoImpl;
import csu.web.mypetstore.persistance.impl.SequenceDaoImpl;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Iterator;

public class ViewOrderServlet extends HttpServlet {

    private static final String NEW_ORDER_FORM = "/WEB-INF/jsp/order/NewOrderForm.jsp";
    private static final String ERROR_PAGE = "/WEB-INF/jsp/common/error.jsp";
    private static final String VIEW_ORDER = "/WEB-INF/jsp/order/ViewOrder.jsp";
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

        Order order = (Order) session.getAttribute("order");

        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 获取订单ID（适配SequenceDao无getNextId方法）
            int orderId = getNextId("ordernum", conn);
            order.setOrderId(orderId);

//            // 更新库存
//            for (CartItem cartItem : cart.getCartItemList()) {
//                String itemId = cartItem.getItem().getItemId();
//                Integer quantity = cartItem.getQuantity();
//                Map<String, Object> param = new HashMap<>(2);
//                param.put("itemId", itemId);
//                param.put("increment", quantity);
//                itemDao.updateInventoryQuantity(param, conn);
//            }

            // 插入订单信息
            orderService.insertOrder(order);


            conn.commit();
            // 清空购物车（适配Cart无clear方法）
            clearCart(cart);
            session.setAttribute("order", order);
            session.setAttribute("message", "Thank you, your order has been submitted.");
            request.getRequestDispatcher(VIEW_ORDER).forward(request, response);

        } catch (SQLException e) {
            // 事务回滚（适配DBUtil无rollback方法）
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
