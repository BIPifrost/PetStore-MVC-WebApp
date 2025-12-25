<%@ include file="../common/top.jsp"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<div id="Catalog">
    <form action="signOn" method="post">
        <p>Please enter your username and password.</p>
        <c:if test="${requestScope.signOnMsg != null}">
            <p><font color="red"> ${requestScope.signOnMsg} </font></p>
        </c:if>
        <p>
            Username:<input type="text" name="username"> <br />
            Password:<input type="password" name="password">
        </p>
        <p>
            Vertification Code:
            <input type="text" name="captchaInput" size="6" placeholder="input the code" required
                   style="width: 100px; margin-right: 5px;"/>

            <img id="captchaImg" src="captchaImage"
                 onclick="this.src='captchaImage?' + new Date().getTime()"
                 alt="Refresh" style="cursor: pointer; height: 28px; vertical-align: middle;">
        </p>
        <input type="submit" value="Login">
    </form>
    Need a username and password?
    <a href="${pageContext.request.contextPath}/newAccount">Register Now!</a>

</div>

<%@ include file="../common/bottom.jsp"%>

