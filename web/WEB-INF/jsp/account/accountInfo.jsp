<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<h3>Account Information</h3>

<table>
    <tr>
        <td>First name:</td>
        <td><input type="text" name="firstName" value="${sessionScope.loginAccount.firstName}" /></td>
    </tr>
    <tr>
        <td>Last name:</td>
        <td><input type="text" name="lastName" value="${sessionScope.loginAccount.lastName}" /></td>
    </tr>
    <tr>
        <td>Email:</td>
        <td>
            <input type="text" id="emailInput" name="email"
                   size="40" value="${sessionScope.loginAccount.email}"/>

            <%-- 【新增】只有当 requestScope.isEditPage 不为 true 时才显示发送验证码按钮 --%>
            <c:if test="${!requestScope.isEditPage}">
                <button type="button" id="sendCodeButton" onclick="sendVerificationCode()">Send Vertification Code</button>
            </c:if>
        </td>
    </tr>
    <tr>
        <td>Phone:</td>
        <td><input type="text" name="phone" value="${sessionScope.loginAccount.phone}"/></td>
    </tr>
    <tr>
        <td>Address 1:</td>
        <td><input type="text" name="address1" size="40" value="${sessionScope.loginAccount.address1}"/></td>
    </tr>
    <tr>
        <td>Address 2:</td>
        <td><input type="text" name="address2" size="40" value="${sessionScope.loginAccount.address2}"/></td>
    </tr>
    <tr>
        <td>City:</td>
        <td><input type="text" name="city" value="${sessionScope.loginAccount.city}"/></td>
    </tr>
    <tr>
        <td>State:</td>
        <td><input type="text" name="state" size="4" value="${sessionScope.loginAccount.state}"/></td>
    </tr>
    <tr>
        <td>Zip:</td>
        <td><input type="text" name="zip" size="10" value="${sessionScope.loginAccount.zip}"/></td>
    </tr>
    <tr>
        <td>Country:</td>
        <td><input type="text" name="country" size="15" value="${sessionScope.loginAccount.country}"/></td>
    </tr>
</table>

<h3>Profile Information</h3>

<table>
    <tr>
        <td>Language Preference:</td>
        <td>
            <select name="languagePreference">
                <c:forEach var="language" items="${languages}">
                    <option value="${language}"
                            <c:if test="${sessionScope.loginAccount.languagePreference == language}">selected</c:if>>
                            ${language}
                    </option>
                </c:forEach>
            </select>
        </td>
    </tr>
    <tr>
        <td>Favourite Category:</td>
        <td>
            <select name="favouriteCategoryId">
                <c:forEach var="category" items="${categories}">
                    <option value="${category}"
                            <c:if test="${sessionScope.loginAccount.favouriteCategoryId == category}">selected</c:if>>
                            ${category}
                    </option>
                </c:forEach>
            </select>
        </td>
    </tr>
    <tr>
        <td>Enable MyList</td>
        <td>
            <input type="checkbox" name="listOption"
                   <c:if test="${sessionScope.loginAccount.listOption}">checked</c:if>/>
        </td>
    </tr>
    <tr>
        <td>Enable MyBanner</td>
        <td>
            <input type="checkbox" name="bannerOption"
                   <c:if test="${sessionScope.loginAccount.bannerOption}">checked</c:if>/>
        </td>
    </tr>

</table>
