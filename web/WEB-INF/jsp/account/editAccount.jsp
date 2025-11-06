<%@ include file="../common/top.jsp"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>

<div id="Catalog">
  <c:if test="${requestScope.editAccountMsg != null}">
    <p><font color="red"> ${requestScope.editAccountMsg} </font></p>
  </c:if>
  <form action="myAccount" method="POST">
    <h3>User Information</h3>

    <table>
      <tr>
        <td>User ID:</td>
        <td>${sessionScope.username}</td>
      </tr>
      <tr>
        <td>New password:</td>
        <td>
          <input type="password" name="password">
        </td>
      </tr>
      <tr>
        <td>Repeat password:</td>
        <td>
          <input type="text" name="repeatedPassword" />
        </td>
      </tr>
    </table>
    <%@ include file="accountInfo.jsp"%>

    <input type="submit" value="Save Account Information" />
  </form>
  <a href="listOrders">My Orders</a>
</div>

<%@ include file="../common/bottom.jsp"%>
