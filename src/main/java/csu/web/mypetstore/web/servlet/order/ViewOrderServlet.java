package csu.web.mypetstore.web.servlet.order;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Order;
import csu.web.mypetstore.persistance.impl.ItemDaoImpl;
import csu.web.mypetstore.persistance.impl.LineItemDaoImpl;
import csu.web.mypetstore.persistance.impl.OrderDaoImpl;
import csu.web.mypetstore.persistance.impl.SequenceDaoImpl;
import csu.web.mypetstore.service.OrderService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class ViewOrderServlet extends HttpServlet {
    private static final String VIEW_ORDER = "/WEB-INF/jsp/order/viewOrder.jsp";
    private static final String ERROR_PAGE = "/WEB-INF/jsp/common/error.jsp";
    private static final String SIGNON_FORM = "/signonForm";

    private OrderService orderService;

    @Override
    public void init() {
        orderService = new OrderService(
                new ItemDaoImpl(),
                new OrderDaoImpl(),
                new SequenceDaoImpl(),
                new LineItemDaoImpl()
        );
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Account account = (Account) session.getAttribute("loginAccount");

        // 1. 验证用户登录状态
        if (account == null) {
            session.setAttribute("message", "请先登录再查看订单");
            response.sendRedirect(request.getContextPath() + SIGNON_FORM);
            return;
        }

        // 2. 获取订单ID参数
        String orderIdParam = request.getParameter("orderId");
        if (orderIdParam == null || orderIdParam.isEmpty()) {
            request.setAttribute("message", "订单ID参数缺失");
            request.getRequestDispatcher(ERROR_PAGE).forward(request, response);
            return;
        }

        try {
            int orderId = Integer.parseInt(orderIdParam);
            // 3. 从数据库查询订单详情
            Order order = orderService.getOrder(orderId);

            // 4. 验证订单归属（确保是当前用户的订单）
            if (!account.getUsername().equals(order.getUsername())) {
                request.setAttribute("message", "您只能查看自己的订单");
                request.getRequestDispatcher(ERROR_PAGE).forward(request, response);
                return;
            }

            // 5. 将订单对象传递给JSP
            request.setAttribute("order", order);
            request.getRequestDispatcher(VIEW_ORDER).forward(request, response);

        } catch (NumberFormatException e) {
            request.setAttribute("message", "订单ID格式错误: " + orderIdParam);
            request.getRequestDispatcher(ERROR_PAGE).forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("message", "查询订单失败: " + e.getMessage());
            request.getRequestDispatcher(ERROR_PAGE).forward(request, response);
        }
    }
}