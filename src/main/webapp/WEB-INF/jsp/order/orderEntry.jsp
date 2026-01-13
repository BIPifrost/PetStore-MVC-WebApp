<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/top.jsp"%>

<style>
    /* 简单样式，确保页面美观 */
    .Button {
        padding: 5px 15px;
        margin: 10px 5px;
        cursor: pointer;
    }
    .formTable {
        margin: 10px 0;
    }
    .formTable td {
        padding: 5px;
    }
</style>

<div id="BackLink">
    <a href="${pageContext.request.contextPath}/mainForm">Return to Main Menu</a>
</div>

<div id="Catalog">
    <!-- 步骤导航（禁用，仅展示） -->
    <div style="margin-bottom: 10px;" class="order-header">
        <button  style="padding: 3px 10px; background: #eee;">1. 支付&账单地址</button>
        <button  style="padding: 3px 10px; background: #eee;">2. 收货地址</button>
        <button  style="padding: 3px 10px; background: #eee;">3. 订单核对</button>
    </div>

    <!-- 1. 支付&账单地址表单 -->
    <div id="tab1" style="display: block;">
        <form id="form1">
            <table class="formTable">
                <tr><th colspan="2">Payment Details</th></tr>
                <tr>
                    <td>Card Type:</td>
                    <td>
                        <select name="cardType" id="cardType" required>
                            <option value="Visa">Visa</option>
                            <option value="MasterCard">MasterCard</option>
                            <option value="American Express">American Express</option>
                        </select>
                    </td>
                </tr>
                <tr>
                    <td>Card Number:</td>
                    <td><input type="text" name="creditCard" id="creditCard" /></td>
                </tr>
                <tr>
                    <td>Expiry Date (MM/YYYY):</td>
                    <td><input type="text" name="expiryDate" id="expiryDate" placeholder="MM/YYYY" required /></td>
                </tr>
                <tr><th colspan="2">Billing Address</th></tr>
                <tr>
                    <td>First Name:</td>
                    <td><input type="text" name="billToFirstName" id="billToFirstName" value="${sessionScope.loginAccount.firstName}" required /></td>
                </tr>
                <tr>
                    <td>Last Name:</td>
                    <td><input type="text" name="billToLastName" id="billToLastName" value="${sessionScope.loginAccount.lastName}" required/></td>
                </tr>
                <tr>
                    <td>Address 1:</td>
                    <td><input type="text" name="billAddress1" id="billAddress1" value="${sessionScope.loginAccount.address1}" required/></td>
                </tr>
                <tr>
                    <td>Address 2:</td>
                    <td><input type="text" name="billAddress2" id="billAddress2" value="${sessionScope.loginAccount.address2}" /></td>
                </tr>
                <tr>
                    <td>City:</td>
                    <td><input type="text" name="billCity" id="billCity" value="${sessionScope.loginAccount.city}" required/></td>
                </tr>
                <tr>
                    <td>State:</td>
                    <td><input type="text" name="billState" id="billState" value="${sessionScope.loginAccount.state}"/ ></td>
                </tr>
                <tr>
                    <td>Zip:</td>
                    <td><input type="text" name="billZip" id="billZip" value="${sessionScope.loginAccount.zip}" required/></td>
                </tr>
                <tr>
                    <td>Country:</td>
                    <td><input type="text" name="billCountry" id="billCountry" value="${sessionScope.loginAccount.country}" required/></td>
                </tr>
                <tr>
                    <td colspan="2">
                        <input type="checkbox" id="shipDiff"/>
                        <label for="shipDiff">Ship to different address</label>
                    </td>
                </tr>
            </table>
            <button type="button" class="Button" onclick="window.location.href='${pageContext.request.contextPath}/cartForm'">Back to Cart</button>
            <button type="button" class="Button" id="btnTab1ToTab2">Continue</button>
        </form>
    </div>

    <!-- 2. 收货地址表单（默认隐藏） -->
    <div id="tab2" style="display: none;">
        <form id="form2">
            <table class="formTable">
                <tr><th colspan="2">Shipping Address</th></tr>
                <tr>
                    <td>First Name:</td>
                    <td><input type="text" name="shipToFirstName" id="shipToFirstName" required/></td>
                </tr>
                <tr>
                    <td>Last Name:</td>
                    <td><input type="text" name="shipToLastName" id="shipToLastName" required/></td>
                </tr>
                <tr>
                    <td>Address 1:</td>
                    <td><input type="text" name="shipAddress1" id="shipAddress1" required/></td>
                </tr>
                <tr>
                    <td>Address 2:</td>
                    <td><input type="text" name="shipAddress2" id="shipAddress2" /></td>
                </tr>
                <tr>
                    <td>City:</td>
                    <td><input type="text" name="shipCity" id="shipCity" required/></td>
                </tr>
                <tr>
                    <td>State:</td>
                    <td><input type="text" name="shipState" id="shipState" /></td>
                </tr>
                <tr>
                    <td>Zip:</td>
                    <td><input type="text" name="shipZip" id="shipZip" required/></td>
                </tr>
                <tr>
                    <td>Country:</td>
                    <td><input type="text" name="shipCountry" id="shipCountry" required/></td>
                </tr>
                <tr>
                    <td>Courier:</td>
                    <td>
                        <select name="courier" id="courier" required>
                            <option value="UPS">UPS</option>
                            <option value="FedEx">FedEx</option>
                            <option value="DHL">DHL</option>
                            <option value="USPS">USPS</option>
                        </select>
                    </td>
                </tr>
            </table>
            <button type="button" class="Button" id="btnTab2ToTab1">Back to Payment</button>
            <button type="button" class="Button" id="btnTab2ToTab3">Continue</button>
        </form>
    </div>

    <!-- 3. 订单核对（默认隐藏） -->
    <div id="tab3" style="display: none;">
        <table class="formTable">
            <tr>
                <th align="center" colspan="2">
                    Order Preview
                </th>
            </tr>

            <tr>
                <th colspan="2">Payment Details</th>
            </tr>
            <tr>
                <td>Card Type:</td>
                <td id="previewCardType"></td>
            </tr>
            <tr>
                <td>Card Number:</td>
                <td id="previewCreditCard"></td>
            </tr>
            <tr>
                <td>Expiry Date (MM/YYYY):</td>
                <td id="previewExpiryDate"></td>
            </tr>

            <tr>
                <th colspan="2">Billing Address</th>
            </tr>
            <tr>
                <td>First name:</td>
                <td id="previewBillToFirstName"></td>
            </tr>
            <tr>
                <td>Last name:</td>
                <td id="previewBillToLastName"></td>
            </tr>
            <tr>
                <td>Address 1:</td>
                <td id="previewBillAddress1"></td>
            </tr>
            <tr>
                <td>Address 2:</td>
                <td id="previewBillAddress2"></td>
            </tr>
            <tr>
                <td>City:</td>
                <td id="previewBillCity"></td>
            </tr>
            <tr>
                <td>State:</td>
                <td id="previewBillState"></td>
            </tr>
            <tr>
                <td>Zip:</td>
                <td id="previewBillZip"></td>
            </tr>
            <tr>
                <td>Country:</td>
                <td id="previewBillCountry"></td>
            </tr>

            <tr>
                <th colspan="2">Shipping Address</th>
            </tr>
            <tr id="previewShipToFirstNameRow">
                <td>First name:</td>
                <td id="previewShipToFirstName"></td>
            </tr>
            <tr id="previewShipToLastNameRow">
                <td>Last name:</td>
                <td id="previewShipToLastName"></td>
            </tr>
            <tr id="previewShipAddress1Row">
                <td>Address 1:</td>
                <td id="previewShipAddress1"></td>
            </tr>
            <tr id="previewShipAddress2Row">
                <td>Address 2:</td>
                <td id="previewShipAddress2"></td>
            </tr>
            <tr id="previewShipCityRow">
                <td>City:</td>
                <td id="previewShipCity"></td>
            </tr>
            <tr id="previewShipStateRow">
                <td>State:</td>
                <td id="previewShipState"></td>
            </tr>
            <tr id="previewShipZipRow">
                <td>Zip:</td>
                <td id="previewShipZip"></td>
            </tr>
            <tr id="previewShipCountryRow">
                <td>Country:</td>
                <td id="previewShipCountry"></td>
            </tr>
            <tr id="previewCourierRow">
                <td>Courier:</td>
                <td id="previewCourier"></td>
            </tr>

            <tr>
                <td colspan="2">
                    <table>
                        <tr>
                            <th>Item ID</th>
                            <th>Description</th>
                            <th>Quantity</th>
                            <th>Price</th>
                            <th>Total Cost</th>
                        </tr>
                        <c:forEach var="cartItem" items="${cart.cartItemList}">
                            <tr>
                                <td>
                                    <a href="itemForm?itemId=${cartItem.item.itemId}">
                                            ${cartItem.item.itemId}
                                    </a>
                                </td>
                                <td>
                                    <c:if test="${cartItem.item != null}">
                                        ${cartItem.item.attribute1}
                                        ${cartItem.item.attribute2}
                                        ${cartItem.item.attribute3}
                                        ${cartItem.item.attribute4}
                                        ${cartItem.item.attribute5}
                                        ${cartItem.item.product.name}
                                    </c:if>
                                    <c:if test="${cartItem.item == null}">
                                        <i>{description unavailable}</i>
                                    </c:if>
                                </td>
                                <td>${cartItem.quantity}</td>
                                <td>
                                    <fmt:formatNumber value="${cartItem.item.listPrice}"
                                                      pattern="$#,##0.00" />
                                </td>
                                <td>
                                    <fmt:formatNumber value="${cartItem.total}"
                                                      pattern="$#,##0.00" />
                                </td>
                            </tr>
                        </c:forEach>
                        <tr>
                            <th colspan="5">
                                Total:
                                <fmt:formatNumber value="${cart.subTotal}"
                                                  pattern="$#,##0.00" />
                            </th>
                        </tr>
                    </table>
                </td>
            </tr>
        </table>
        <button type="button" class="Button" id="btnTab3ToTab2">Back to Shipping</button>
        <button type="button" class="Button" id="btnSubmitOrder">Confirm Order</button>
    </div>
</div>

<%-- 定义全局变量供JS使用 --%>
<script>
    var ctxPath = "${pageContext.request.contextPath}";
</script>

<%-- 引入外部JS文件 --%>
<script src="${pageContext.request.contextPath}/js/order.js"></script>

<%@ include file="../common/bottom.jsp"%>


