package csu.web.mypetstore.persistance.impl;

import csu.web.mypetstore.domain.UserOperationLog;
import csu.web.mypetstore.persistance.DBUtil;
import csu.web.mypetstore.persistance.UserOperationLogDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;

public class UserOperationLogDaoImpl implements UserOperationLogDao {
    private static final String INSERT_LOG = "INSERT INTO user_operation_log " +
            "(user_id, operation_type, target_id, details, operation_time) " +
            "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";

    @Override
    public void insertLog(UserOperationLog log) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_LOG)) {

            ps.setString(1, log.getUserId());
            ps.setString(2, log.getOperationType());
            ps.setString(3, log.getTargetId());
            ps.setString(4, log.getDetails());
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
