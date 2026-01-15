<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<h3 class="form-title">Account Information</h3>

<div class="form-item-horizontal">
    <div class="form-item-vertical">
        <label class="form-label">First name:</label>
        <input type="text" name="firstName" value="${sessionScope.loginAccount.firstName}" class="form-input" />
    </div>

    <div class="form-item-vertical">
        <label class="form-label">Last name:</label>
        <input type="text" name="lastName" value="${sessionScope.loginAccount.lastName}" class="form-input" />
    </div>
</div>

<c:if test="${sessionScope.loginAccount != null}">
    <div class="form-item-vertical">
        <label class="form-label">Email:</label>
        <input type="text" id="emailInput" name="email" value="${sessionScope.loginAccount.email}" class="form-input" />
    </div>
</c:if>

<div class="form-item-vertical">
    <label class="form-label">Phone:</label>
    <input type="text" name="phone" value="${sessionScope.loginAccount.phone}" class="form-input" />
</div>

<div class="form-item-vertical">
    <label class="form-label">Address 1:</label>
    <input type="text" name="address1" value="${sessionScope.loginAccount.address1}" class="form-input" />
</div>

<div class="form-item-vertical">
    <label class="form-label">Address 2:</label>
    <input type="text" name="address2" value="${sessionScope.loginAccount.address2}" class="form-input" />
</div>

<div class="form-item-horizontal">
    <div class="form-item-vertical">
        <label class="form-label">City:</label>
        <input type="text" name="city" value="${sessionScope.loginAccount.city}" class="form-input" />
    </div>

    <div class="form-item-vertical">
        <label class="form-label">State:</label>
        <input type="text" name="state" value="${sessionScope.loginAccount.state}" class="form-input" />
    </div>
</div>

<div class="form-item-horizontal">
    <div class="form-item-vertical">
        <label class="form-label">Zip:</label>
        <input type="text" name="zip" value="${sessionScope.loginAccount.zip}" class="form-input" />
    </div>

    <div class="form-item-vertical">
        <label class="form-label">Country:</label>
        <input type="text" name="country" value="${sessionScope.loginAccount.country}" class="form-input" />
    </div>
</div>

<h3 class="form-title">Profile Information</h3>

<div class="form-item-horizontal">
    <div class="form-item-vertical">
        <label class="form-label">Language Preference:</label>
        <select name="languagePreference" class="form-input">
            <c:forEach var="language" items="${languages}">
                <option value="${language}" <c:if test="${sessionScope.loginAccount.languagePreference == language}">selected</c:if>>
                        ${language}
                </option>
            </c:forEach>
        </select>
    </div>

    <div class="form-item-vertical">
        <label class="form-label">Favourite Category:</label>
        <select name="favouriteCategoryId" class="form-input">
            <c:forEach var="category" items="${categories}">
                <option value="${category}" <c:if test="${sessionScope.loginAccount.favouriteCategoryId == category}">selected</c:if>>
                        ${category}
                </option>
            </c:forEach>
        </select>
    </div>
</div>

<div class="form-item-horizontal">
    <div class="form-item-horizontal">
        <input type="checkbox" name="listOption" <c:if test="${sessionScope.loginAccount.listOption}">checked</c:if>/>
        <label class="form-label">Enable MyList</label>
    </div>

    <div class="form-item-horizontal">
        <input type="checkbox" name="bannerOption" <c:if test="${sessionScope.loginAccount.bannerOption}">checked</c:if>/>
        <label class="form-label">Enable MyBanner</label>
    </div>
</div>