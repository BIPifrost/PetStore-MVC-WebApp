package csu.web.mypetstore.persistance.impl;

import csu.web.mypetstore.domain.Order;
import csu.web.mypetstore.persistance.DBUtil;
import csu.web.mypetstore.persistance.OrderDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrderDaoImpl implements OrderDao {
    // SQL语句常量定义，避免硬编码
    private static final String SELECT_ORDER_BY_ID = "SELECT " +
            "BILLADDR1 AS billAddress1, BILLADDR2 AS billAddress2, BILLCITY, BILLCOUNTRY, " +
            "BILLSTATE, BILLTOFIRSTNAME, BILLTOLASTNAME, BILLZIP, " +
            "SHIPADDR1 AS shipAddress1, SHIPADDR2 AS shipAddress2, SHIPCITY, SHIPCOUNTRY, " +
            "SHIPSTATE, SHIPTOFIRSTNAME, SHIPTOLASTNAME, SHIPZIP, " +
            "CARDTYPE, COURIER, CREDITCARD, EXPRDATE AS expiryDate, LOCALE, " +
            "ORDERDATE, ORDERS.ORDERID, TOTALPRICE, USERID AS username, STATUS " +
            "FROM ORDERS, ORDERSTATUS " +
            "WHERE ORDERS.ORDERID = ? AND ORDERS.ORDERID = ORDERSTATUS.ORDERID";

    private static final String SELECT_ORDERS_BY_USERNAME = "SELECT " +
            "BILLADDR1 AS billAddress1, BILLADDR2 AS billAddress2, BILLCITY, BILLCOUNTRY, " +
            "BILLSTATE, BILLTOFIRSTNAME, BILLTOLASTNAME, BILLZIP, " +
            "SHIPADDR1 AS shipAddress1, SHIPADDR2 AS shipAddress2, SHIPCITY, SHIPCOUNTRY, " +
            "SHIPSTATE, SHIPTOFIRSTNAME, SHIPTOLASTNAME, SHIPZIP, " +
            "CARDTYPE, COURIER, CREDITCARD, EXPRDATE AS expiryDate, LOCALE, " +
            "ORDERDATE, ORDERS.ORDERID, TOTALPRICE, USERID AS username, STATUS " +
            "FROM ORDERS, ORDERSTATUS " +
            "WHERE ORDERS.USERID = ? AND ORDERS.ORDERID = ORDERSTATUS.ORDERID";

    private static final String INSERT_ORDER = "INSERT INTO ORDERS (" +
            "ORDERID, USERID, ORDERDATE, SHIPADDR1, SHIPADDR2, SHIPCITY, SHIPSTATE, " +
            "SHIPZIP, SHIPCOUNTRY, BILLADDR1, BILLADDR2, BILLCITY, BILLSTATE, BILLZIP, " +
            "BILLCOUNTRY, COURIER, TOTALPRICE, BILLTOFIRSTNAME, BILLTOLASTNAME, " +
            "SHIPTOFIRSTNAME, SHIPTOLASTNAME, CREDITCARD, EXPRDATE, CARDTYPE, LOCALE) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERT_ORDER_STATUS = "INSERT INTO ORDERSTATUS (ORDERID, LINENUM, TIMESTAMP, STATUS) " +
            "VALUES (?, ?, ?, ?)";

    @Override
    public Order getOrder(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Order order = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(SELECT_ORDER_BY_ID);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                order = new Order();
                // 直接在方法内进行结果集映射，不使用单独方法
                order.setOrderId(rs.getInt("ORDERID"));
                order.setUsername(rs.getString("username"));
                order.setOrderDate(rs.getDate("ORDERDATE"));
                order.setTotalPrice(rs.getBigDecimal("TOTALPRICE"));
                order.setStatus(rs.getString("STATUS"));
                order.setBillAddress1(rs.getString("billAddress1"));
                order.setBillAddress2(rs.getString("billAddress2"));
                order.setBillCity(rs.getString("BILLCITY"));
                order.setBillCountry(rs.getString("BILLCOUNTRY"));
                order.setBillState(rs.getString("BILLSTATE"));
                order.setBillToFirstName(rs.getString("BILLTOFIRSTNAME"));
                order.setBillToLastName(rs.getString("BILLTOLASTNAME"));
                order.setBillZip(rs.getString("BILLZIP"));
                order.setShipAddress1(rs.getString("shipAddress1"));
                order.setShipAddress2(rs.getString("shipAddress2"));
                order.setShipCity(rs.getString("SHIPCITY"));
                order.setShipCountry(rs.getString("SHIPCOUNTRY"));
                order.setShipState(rs.getString("SHIPSTATE"));
                order.setShipToFirstName(rs.getString("SHIPTOFIRSTNAME"));
                order.setShipToLastName(rs.getString("SHIPTOLASTNAME"));
                order.setShipZip(rs.getString("SHIPZIP"));
                order.setCardType(rs.getString("CARDTYPE"));
                order.setCourier(rs.getString("COURIER"));
                order.setCreditCard(rs.getString("CREDITCARD"));
                order.setExpiryDate(rs.getString("expiryDate"));
                order.setLocale(rs.getString("LOCALE"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
        return order;
    }

    @Override
    public List<Order> getOrdersByUsername(String username) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(SELECT_ORDERS_BY_USERNAME);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Order order = new Order();
                // 直接在方法内进行结果集映射，不使用单独方法
                order.setOrderId(rs.getInt("ORDERID"));
                order.setUsername(rs.getString("username"));
                order.setOrderDate(rs.getDate("ORDERDATE"));
                order.setTotalPrice(rs.getBigDecimal("TOTALPRICE"));
                order.setStatus(rs.getString("STATUS"));
                order.setBillAddress1(rs.getString("billAddress1"));
                order.setBillAddress2(rs.getString("billAddress2"));
                order.setBillCity(rs.getString("BILLCITY"));
                order.setBillCountry(rs.getString("BILLCOUNTRY"));
                order.setBillState(rs.getString("BILLSTATE"));
                order.setBillToFirstName(rs.getString("BILLTOFIRSTNAME"));
                order.setBillToLastName(rs.getString("BILLTOLASTNAME"));
                order.setBillZip(rs.getString("BILLZIP"));
                order.setShipAddress1(rs.getString("shipAddress1"));
                order.setShipAddress2(rs.getString("shipAddress2"));
                order.setShipCity(rs.getString("SHIPCITY"));
                order.setShipCountry(rs.getString("SHIPCOUNTRY"));
                order.setShipState(rs.getString("SHIPSTATE"));
                order.setShipToFirstName(rs.getString("SHIPTOFIRSTNAME"));
                order.setShipToLastName(rs.getString("SHIPTOLASTNAME"));
                order.setShipZip(rs.getString("SHIPZIP"));
                order.setCardType(rs.getString("CARDTYPE"));
                order.setCourier(rs.getString("COURIER"));
                order.setCreditCard(rs.getString("CREDITCARD"));
                order.setExpiryDate(rs.getString("expiryDate"));
                order.setLocale(rs.getString("LOCALE"));
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
        return orders;
    }

    @Override
    public void insertOrder(Order order) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            // 插入订单主表，直接在方法内设置参数，不使用单独方法
            pstmt = conn.prepareStatement(INSERT_ORDER);
            pstmt.setInt(1, order.getOrderId());
            pstmt.setString(2, order.getUsername());
            pstmt.setDate(3, new java.sql.Date(order.getOrderDate().getTime()));
            pstmt.setString(4, order.getShipAddress1());
            pstmt.setString(5, order.getShipAddress2());
            pstmt.setString(6, order.getShipCity());
            pstmt.setString(7, order.getShipState());
            pstmt.setString(8, order.getShipZip());
            pstmt.setString(9, order.getShipCountry());
            pstmt.setString(10, order.getBillAddress1());
            pstmt.setString(11, order.getBillAddress2());
            pstmt.setString(12, order.getBillCity());
            pstmt.setString(13, order.getBillState());
            pstmt.setString(14, order.getBillZip());
            pstmt.setString(15, order.getBillCountry());
            pstmt.setString(16, order.getCourier());
            pstmt.setBigDecimal(17, order.getTotalPrice());
            pstmt.setString(18, order.getBillToFirstName());
            pstmt.setString(19, order.getBillToLastName());
            pstmt.setString(20, order.getShipToFirstName());
            pstmt.setString(21, order.getShipToLastName());
            pstmt.setString(22, order.getCreditCard());
            pstmt.setString(23, order.getExpiryDate());
            pstmt.setString(24, order.getCardType());
            pstmt.setString(25, order.getLocale());
            pstmt.executeUpdate();
            DBUtil.closePreparedStatement(pstmt);

            // 插入订单状态表
            pstmt = conn.prepareStatement(INSERT_ORDER_STATUS);
            pstmt.setInt(1, order.getOrderId());
            pstmt.setInt(2, 1); // 默认行号为1
            pstmt.setTimestamp(3, new java.sql.Timestamp(System.currentTimeMillis()));
            pstmt.setString(4, order.getStatus());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
    }

    @Override
    public void insertOrderStatus(Order order) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(INSERT_ORDER_STATUS);
            pstmt.setInt(1, order.getOrderId());
            pstmt.setInt(2, 1); // 行号默认1
            pstmt.setTimestamp(3, new java.sql.Timestamp(System.currentTimeMillis()));
            pstmt.setString(4, order.getStatus());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
    }
}