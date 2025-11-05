package csu.web.mypetstore.persistance.impl;

import csu.web.mypetstore.domain.LineItem;
import csu.web.mypetstore.persistance.DBUtil;
import csu.web.mypetstore.persistance.LineItemDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LineItemDaoImpl implements LineItemDao {
    // SQL语句常量定义
    private static final String SELECT_LINE_ITEMS_BY_ORDER_ID = "SELECT " +
            "ORDERID, LINENUM AS lineNumber, ITEMID, QUANTITY, UNITPRICE " +
            "FROM LINEITEM " +
            "WHERE ORDERID = ?";

    private static final String INSERT_LINE_ITEM = "INSERT INTO LINEITEM (" +
            "ORDERID, LINENUM, ITEMID, QUANTITY, UNITPRICE) " +
            "VALUES (?, ?, ?, ?, ?)";

    @Override
    public List<LineItem> getLineItemsByOrderId(int orderId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<LineItem> lineItems = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(SELECT_LINE_ITEMS_BY_ORDER_ID);
            pstmt.setInt(1, orderId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                LineItem lineItem = new LineItem();
                // 直接在方法内进行结果集映射
                lineItem.setOrderId(rs.getInt("ORDERID"));
                lineItem.setLineNumber(rs.getInt("lineNumber"));
                lineItem.setItemId(rs.getString("ITEMID"));
                lineItem.setQuantity(rs.getInt("QUANTITY"));
                lineItem.setUnitPrice(rs.getBigDecimal("UNITPRICE"));
                lineItems.add(lineItem);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
        return lineItems;
    }

    @Override
    public void insertLineItem(LineItem lineItem) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(INSERT_LINE_ITEM);
            // 直接在方法内设置参数
            pstmt.setInt(1, lineItem.getOrderId());
            pstmt.setInt(2, lineItem.getLineNumber());
            pstmt.setString(3, lineItem.getItemId());
            pstmt.setInt(4, lineItem.getQuantity());
            pstmt.setBigDecimal(5, lineItem.getUnitPrice());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
    }
}
