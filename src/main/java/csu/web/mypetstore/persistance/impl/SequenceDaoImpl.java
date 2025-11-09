package csu.web.mypetstore.persistance.impl;

import csu.web.mypetstore.domain.Sequence;
import csu.web.mypetstore.persistance.DBUtil;
import csu.web.mypetstore.persistance.SequenceDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SequenceDaoImpl implements SequenceDao {
    // SQL语句常量定义
    private static final String SELECT_SEQUENCE = "SELECT name, nextid FROM SEQUENCE WHERE NAME = ?";
    private static final String UPDATE_SEQUENCE = "UPDATE SEQUENCE SET NEXTID = ? WHERE NAME = ?";

    @Override
    public Sequence getSequence(Sequence sequence) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Sequence resultSequence = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(SELECT_SEQUENCE);
            // 直接设置查询参数
            pstmt.setString(1, sequence.getName());
            rs = pstmt.executeQuery();

            if (rs.next()) {
                resultSequence = new Sequence();
                // 直接在方法内进行结果集映射
                resultSequence.setName(rs.getString("name"));
                resultSequence.setNextId(rs.getInt("nextid"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
        return resultSequence;
    }

    @Override
    public void updateSequence(Sequence sequence) {
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(UPDATE_SEQUENCE);
            // 直接在方法内设置更新参数
            pstmt.setInt(1, sequence.getNextId());
            pstmt.setString(2, sequence.getName());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.closePreparedStatement(pstmt);
            DBUtil.closeConnection(conn);
        }
    }

}