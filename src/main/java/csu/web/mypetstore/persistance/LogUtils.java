package csu.web.mypetstore.persistance;

import csu.web.mypetstore.domain.OperationType;
import csu.web.mypetstore.domain.UserOperationLog;
import csu.web.mypetstore.persistance.impl.UserOperationLogDaoImpl;

public class LogUtils {

    // 记录日志（确保不影响主业务）
    public static void recordLog(String userId, OperationType operationType, String targetId, String details) {
        try {
            UserOperationLog log = new UserOperationLog();
            log.setUserId(userId);
            log.setOperationType(operationType.name());
            log.setTargetId(targetId);
            log.setDetails(details);
            new UserOperationLogDaoImpl().insertLog(log);
        } catch (Exception e) {
            // 日志记录失败不影响主流程，仅打印异常
            e.printStackTrace();
        }
    }
}
