package csu.web.mypetstore.domain;

import java.util.Date;

public class UserOperationLog {
    private int logId;
    private String userId;
    private String operationType;
    private String targetId;
    private Date operationTime;
    private String details;

    // getter和setter
    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getOperationType() { return operationType; }
    public void setOperationType(String operationType) { this.operationType = operationType; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public Date getOperationTime() { return operationTime; }
    public void setOperationTime(Date operationTime) { this.operationTime = operationTime; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
