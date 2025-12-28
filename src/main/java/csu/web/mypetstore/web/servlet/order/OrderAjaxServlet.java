package csu.web.mypetstore.web.servlet.order;

import com.fasterxml.jackson.databind.ObjectMapper;
import csu.web.mypetstore.domain.*;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.CartItemDao;
import csu.web.mypetstore.persistance.impl.CartDaoImpl;
import csu.web.mypetstore.persistance.impl.CartItemDaoImpl;
import csu.web.mypetstore.persistance.impl.ItemDaoImpl;
import csu.web.mypetstore.persistance.impl.LineItemDaoImpl;
import csu.web.mypetstore.persistance.impl.OrderDaoImpl;
import csu.web.mypetstore.persistance.impl.SequenceDaoImpl;
import csu.web.mypetstore.service.OrderService;
import csu.web.mypetstore.persistance.DBUtil ;
import csu.web.mypetstore.util.LogUtils;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;

// 对应前端AJAX提交路径：/order/ajaxSubmit
//@WebServlet("/order/ajaxSubmit")
public class OrderAjaxServlet extends HttpServlet {
    private OrderService orderService;
    private ObjectMapper objectMapper; // JSON解析工具
    private CartDao cartDao;
    private CartItemDao cartItemDao;

    @Override
    public void init() {
        // 1. 初始化Service（复用原有Dao实现）
        orderService = new OrderService(
                new ItemDaoImpl(),
                new OrderDaoImpl(),
                new SequenceDaoImpl(),
                new LineItemDaoImpl()
        );
        // 2. 初始化JSON工具
        objectMapper = new ObjectMapper();
        // 3. 初始化购物车Dao（复用原有清空逻辑）
        cartDao = new CartDaoImpl();
        cartItemDao = new CartItemDaoImpl();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 1. 设置请求/响应编码和JSON格式
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");

        // 2. 定义返回结果格式（前端接收的JSON结构）
        class Result {
            private boolean success;
            private String msg;
            private Integer orderId;
            // Getter和Setter（必须实现，否则JSON序列化失败）
            public boolean isSuccess() { return success; }
            public void setSuccess(boolean success) { this.success = success; }
            public String getMsg() { return msg; }
            public void setMsg(String msg) { this.msg = msg; }
            public Integer getOrderId() { return orderId; }
            public void setOrderId(Integer orderId) { this.orderId = orderId; }
        }
        Result result = new Result();

        try {
            HttpSession session = req.getSession();
            Account account = (Account) session.getAttribute("loginAccount");
            Cart cart = (Cart) session.getAttribute("cart");

            // 3. 验证登录和购物车（与OrderEntryServlet一致）
            if (account == null) {
                result.setSuccess(false);
                result.setMsg("You must sign on before submitting order!");
                objectMapper.writeValue(resp.getWriter(), result);
                return;
            }
            if (cart == null || cart.getCartItemList().isEmpty()) {
                result.setSuccess(false);
                result.setMsg("Cart is empty, cannot submit order!");
                objectMapper.writeValue(resp.getWriter(), result);
                return;
            }

            // 4. 解析前端提交的JSON数据（字段名与前端表单name一致）
            InputStream is = req.getInputStream();
            OrderFormData formData = objectMapper.readValue(is, OrderFormData.class);

            // 5. 构建Order对象（复用原有Order.initOrder逻辑）
            Order order = new Order();
            order.initOrder(account, cart); // 从购物车初始化商品项、总金额等
            // 填充支付信息
            order.setCardType(formData.getCardType());
            order.setCreditCard(formData.getCreditCard());
            order.setExpiryDate(formData.getExpiryDate());
            // 填充账单地址
            order.setBillToFirstName(formData.getBillToFirstName());
            order.setBillToLastName(formData.getBillToLastName());
            order.setBillAddress1(formData.getBillAddress1());
            order.setBillAddress2(formData.getBillAddress2());
            order.setBillCity(formData.getBillCity());
            order.setBillState(formData.getBillState());
            order.setBillZip(formData.getBillZip());
            order.setBillCountry(formData.getBillCountry());
            // 填充收货地址
            order.setShipToFirstName(formData.getShipToFirstName());
            order.setShipToLastName(formData.getShipToLastName());
            order.setShipAddress1(formData.getShipAddress1());
            order.setShipAddress2(formData.getShipAddress2());
            order.setShipCity(formData.getShipCity());
            order.setShipState(formData.getShipState());
            order.setShipZip(formData.getShipZip());
            order.setShipCountry(formData.getShipCountry());
            // 填充基础信息
            order.setUsername(account.getUsername());
            order.setOrderDate(new Date());

            // 6. 调用Service创建订单（复用原有事务和业务逻辑）
            Connection conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // 手动控制事务（与原有ConfirmOrderServlet一致）
            try {
                // 插入订单（生成订单ID、更新库存、插入订单状态和商品项）
                orderService.insertOrder(order);

                // 记录订单日志（复用原有LogUtils）
                LogUtils.recordLog(
                        account.getUsername(),
                        OperationType.CREATE_ORDER,
                        String.valueOf(order.getOrderId()),
                        "创建订单：ID=" + order.getOrderId() + "，总金额=" + order.getTotalPrice()
                );

                // 清空购物车（复用原有ConfirmOrderServlet逻辑）
                for (CartItem cartItem : cart.getCartItemList()) {
                    cartItemDao.deleteCartItem(cartItem.getCartItemId());
                }
                cart.getCartItemList().clear();
                cart.setUpdatedTime(new Date());
                cartDao.updateCart(cart);
                session.setAttribute("cart", cart); // 更新Session中的购物车

                conn.commit();
                // 7. 返回成功结果
                result.setSuccess(true);
                result.setMsg("Order submitted successfully!");
                result.setOrderId(order.getOrderId());
                objectMapper.writeValue(resp.getWriter(), result);

            } catch (SQLException e) {
                conn.rollback(); // 事务回滚
                throw e;
            } finally {
                DBUtil.closeConnection(conn);
            }

        } catch (Exception e) {
            // 8. 异常处理（返回错误信息）
            e.printStackTrace();
            result.setSuccess(false);
            result.setMsg("Order submission failed: " + e.getMessage());
            objectMapper.writeValue(resp.getWriter(), result);
        }
    }

    // 辅助类：对应前端提交的JSON字段（与表单name一致）
    static class OrderFormData {
        // 支付信息
        private String cardType;
        private String creditCard;
        private String expiryDate;
        // 账单地址
        private String billToFirstName;
        private String billToLastName;
        private String billAddress1;
        private String billAddress2;
        private String billCity;
        private String billState;
        private String billZip;
        private String billCountry;
        // 收货地址
        private String shipToFirstName;
        private String shipToLastName;
        private String shipAddress1;
        private String shipAddress2;
        private String shipCity;
        private String shipState;
        private String shipZip;
        private String shipCountry;
        private String courier; // 新增字段

        public String getCourier() { return courier; }
        public void setCourier(String courier) { this.courier = courier; }
        // 所有字段的Getter和Setter（必须实现，否则JSON解析失败）
        public String getCardType() { return cardType; }
        public void setCardType(String cardType) { this.cardType = cardType; }
        public String getCreditCard() { return creditCard; }
        public void setCreditCard(String creditCard) { this.creditCard = creditCard; }
        public String getExpiryDate() { return expiryDate; }
        public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
        public String getBillToFirstName() { return billToFirstName; }
        public void setBillToFirstName(String billToFirstName) { this.billToFirstName = billToFirstName; }
        public String getBillToLastName() { return billToLastName; }
        public void setBillToLastName(String billToLastName) { this.billToLastName = billToLastName; }
        public String getBillAddress1() { return billAddress1; }
        public void setBillAddress1(String billAddress1) { this.billAddress1 = billAddress1; }
        public String getBillAddress2() { return billAddress2; }
        public void setBillAddress2(String billAddress2) { this.billAddress2 = billAddress2; }
        public String getBillCity() { return billCity; }
        public void setBillCity(String billCity) { this.billCity = billCity; }
        public String getBillState() { return billState; }
        public void setBillState(String billState) { this.billState = billState; }
        public String getBillZip() { return billZip; }
        public void setBillZip(String billZip) { this.billZip = billZip; }
        public String getBillCountry() { return billCountry; }
        public void setBillCountry(String billCountry) { this.billCountry = billCountry; }
        public String getShipToFirstName() { return shipToFirstName; }
        public void setShipToFirstName(String shipToFirstName) { this.shipToFirstName = shipToFirstName; }
        public String getShipToLastName() { return shipToLastName; }
        public void setShipToLastName(String shipToLastName) { this.shipToLastName = shipToLastName; }
        public String getShipAddress1() { return shipAddress1; }
        public void setShipAddress1(String shipAddress1) { this.shipAddress1 = shipAddress1; }
        public String getShipAddress2() { return shipAddress2; }
        public void setShipAddress2(String shipAddress2) { this.shipAddress2 = shipAddress2; }
        public String getShipCity() { return shipCity; }
        public void setShipCity(String shipCity) { this.shipCity = shipCity; }
        public String getShipState() { return shipState; }
        public void setShipState(String shipState) { this.shipState = shipState; }
        public String getShipZip() { return shipZip; }
        public void setShipZip(String shipZip) { this.shipZip = shipZip; }
        public String getShipCountry() { return shipCountry; }
        public void setShipCountry(String shipCountry) { this.shipCountry = shipCountry; }
    }
}