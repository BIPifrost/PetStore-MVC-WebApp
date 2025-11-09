package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Order;
import csu.web.mypetstore.service.OrderService;


import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class ConfirmOrderServlet extends HttpServlet {

    private static final String CONFIRM_ORDER_PAGE = "/WEB-INF/jsp/order/ConfirmOrder.jsp";
    private static final String SIGNON_FORM = "/signonForm";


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
                req.getRequestDispatcher(CONFIRM_ORDER_PAGE).forward(req, resp);
                return;
            }

            session.setAttribute("order", order);
            req.getRequestDispatcher(CONFIRM_ORDER_PAGE).forward(req, resp);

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
}