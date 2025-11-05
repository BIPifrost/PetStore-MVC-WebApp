<%@ include file="../common/top.jsp"%>

<div id="Catalog">
    <c:if test="${requestScope.newAccountMsg != null}">
        <p><font color="red"> ${requestScope.newAccountMsg} </font></p>
    </c:if>
    <form action="newAccount" method="POST">
        <h3>User Information</h3>

        <table>
            <tr>
                <td>User ID:</td>
                <td>
                    <input type="text" name="username" />
                </td>
            </tr>
            <tr>
                <td>New password:</td>
                <td>
                    <input type="text" name="password" />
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
</div>

<%@ include file="../common/bottom.jsp"%>