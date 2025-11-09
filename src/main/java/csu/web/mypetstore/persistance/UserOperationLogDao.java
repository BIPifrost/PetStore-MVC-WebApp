package csu.web.mypetstore.persistance;

import csu.web.mypetstore.domain.UserOperationLog;

public interface UserOperationLogDao {
    // 插入日志记录
    void insertLog(UserOperationLog log);
}