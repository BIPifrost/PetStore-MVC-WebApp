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
import java.util.List;

public class ListOrderServlet extends HttpServlet {
    private static final String LIST_ORDERS = "/WEB-INF/jsp/order/listOrder.jsp";
    private static final String SIGNON_FORM = "/signonForm";
    private static final String ERROR_PAGE = "/WEB-INF/jsp/common/error.jsp";

    private OrderService orderService;

    @Override
    public void init() {
        // 初始化OrderService，与项目中其他Servlet保持一致的依赖注入方式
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
        // 验证用户是否登录
        if (account == null) {
            session.setAttribute("message", "You must sign on before viewing your orders. Please sign on and try again.");
            response.sendRedirect(request.getContextPath() + SIGNON_FORM);
            return;
        }

        try {
            // 获取当前用户的订单列表
            List<Order> orderList = orderService.getOrdersByUsername(account.getUsername());
            request.setAttribute("orderList", orderList);
            request.getRequestDispatcher(LIST_ORDERS).forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("message", "Failed to retrieve your orders: " + e.getMessage());
            request.getRequestDispatcher(ERROR_PAGE).forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 复用doGet逻辑处理POST请求
        doGet(request, response);
    }
}