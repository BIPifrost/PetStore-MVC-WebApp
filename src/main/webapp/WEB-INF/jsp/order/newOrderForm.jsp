<%@ include file="../common/top.jsp"%>

<div id="Catalog">
    <form action="newOrderForm" method="post">
        <input type="hidden" name="action" value="newOrder"/>

        <table class="formTable">
            <tr>
                <th colspan="2">Payment Details</th>
            </tr>
            <tr>
                <td class="label">Card Type:</td>
                <td class="field">
                    <select name="order.cardType" class="selectField" required>
                        <option value="Visa" <c:if test="${sessionScope.order.cardType == 'Visa'}">selected</c:if>>Visa</option>
                        <option value="MasterCard" <c:if test="${sessionScope.order.cardType == 'MasterCard'}">selected</c:if>>MasterCard</option>
                        <option value="American Express" <c:if test="${sessionScope.order.cardType == 'American Express'}">selected</c:if>>American Express</option>
                    </select>
                </td>
            </tr>
            <tr>
                <td class="label">Card Number:</td>
                <td class="field">
                    <input type="text" name="order.creditCard" class="textField" value="${sessionScope.order.creditCard}" required />
                    <span class="hint">* Use a fake number!</span>
                </td>
            </tr>
            <tr>
                <td class="label">Expiry Date (MM/YYYY):</td>
                <td class="field">
                    <input type="text" name="order.expiryDate" class="textField" placeholder="MM/YYYY" value="${sessionScope.order.expiryDate}" required />
                </td>
            </tr>

            <tr>
                <th colspan="2">Billing Address</th>
            </tr>
            <tr>
                <td class="label">First name:</td>
                <td class="field">
                    <input type="text" name="order.billToFirstName" class="textField" value="${sessionScope.order.billToFirstName}" required />
                </td>
            </tr>
            <tr>
                <td class="label">Last name:</td>
                <td class="field">
                    <input type="text" name="order.billToLastName" class="textField" value="${sessionScope.order.billToLastName}" required />
                </td>
            </tr>
            <tr>
                <td class="label">Address 1:</td>
                <td class="field">
                    <input type="text" name="order.billAddress1" class="textField" value="${sessionScope.order.billAddress1}" required />
                </td>
            </tr>
            <tr>
                <td class="label">Address 2:</td>
                <td class="field">
                    <input type="text" name="order.billAddress2" class="textField" value="${sessionScope.order.billAddress2}" />
                </td>
            </tr>
            <tr>
                <td class="label">City:</td>
                <td class="field">
                    <input type="text" name="order.billCity" class="textField" value="${sessionScope.order.billCity}" required />
                </td>
            </tr>
            <tr>
                <td class="label">State:</td>
                <td class="field">
                    <input type="text" name="order.billState" class="textField" value="${sessionScope.order.billState}" />
                </td>
            </tr>
            <tr>
                <td class="label">Zip:</td>
                <td class="field">
                    <input type="text" name="order.billZip" class="textField" value="${sessionScope.order.billZip}" required />
                </td>
            </tr>
            <tr>
                <td class="label">Country:</td>
                <td class="field">
                    <input type="text" name="order.billCountry" class="textField" value="${sessionScope.order.billCountry}" required />
                </td>
            </tr>

            <tr>
                <td colspan="2" class="field">
                    <input type="checkbox" name="shippingAddressRequired" class="checkbox"/>
                    <label>Ship to different address...</label>
                </td>
            </tr>
        </table>

        <input type="submit" value="Continue" class="Button" />
    </form>
</div>

<%@ include file="../common/bottom.jsp"%>