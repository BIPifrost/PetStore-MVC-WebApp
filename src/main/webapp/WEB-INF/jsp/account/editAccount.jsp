<%@ include file="../common/top.jsp"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>

<div class="register-card">
  <c:if test="${requestScope.editAccountMsg != null}">
    <p class="error-msg">${requestScope.editAccountMsg}</p>
  </c:if>

  <form action="myAccount" method="POST" class="register-form">
    <h3 class="form-title">User Information</h3>

    <div class="form-item-vertical">
      <label class="form-label">User name:</label>
      <span class="form-input" style="background-color: #f9f9f9; border-color: #eee; display: flex; align-items: center;">
        ${sessionScope.loginAccount.username}
      </span>
    </div>

    <div class="form-item-vertical">
      <label class="form-label">New password:</label>
      <input type="password" name="password" class="form-input">
    </div>

    <div class="form-item-vertical">
      <label class="form-label">Repeat password:</label>
      <input type="text" name="repeatedPassword" class="form-input" />
    </div>

    <div class="account-info-wrap">
      <%@ include file="accountInfo.jsp"%>
    </div>

    <input type="submit" value="Save Account Information" class="form-submit" />
  </form>

  <div class="register-link-wrap" style="margin-top: 20px;">
    <a href="listOrder" class="register-link">My Orders</a>
  </div>
</div>

<%@ include file="../common/bottom.jsp"%>