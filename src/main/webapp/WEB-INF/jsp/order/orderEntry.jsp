<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/top.jsp"%>

<style>
    /* 核心flex样式（保留你提供的两个类） */
    .form-item-vertical {
        display: flex;
        flex-direction: column;
        gap: 6px;
        margin-bottom: 18px;
    }

    .form-item-horizontal {
        display: flex;
        align-items: center;
        gap: 1rem;
        margin-bottom: 20px;
    }

    /* 配套样式：替代原有table布局，确保页面美观 */
    .Button {
        padding: 5px 15px;
        margin: 10px 5px;
        cursor: pointer;
    }

    /* 表单容器：替代原有.formTable，适配flex布局 */
    .form-container {
        width: 100%;
        max-width: 600px;
        margin: 0 auto;
        padding: 1rem;
    }

    /* 表单标题：替代原有<th colspan="2"> */
    .form-title {
        font-weight: bold;
        font-size: 1.1rem;
        margin: 1.5rem 0 1rem 0;
        padding-bottom: 0.5rem;
        border-bottom: 1px solid #eee;
    }

    /* 标签样式：固定宽度，确保对齐 */
    .form-label {
        width: 120px;
        text-align: right;
        font-size: 0.95rem;
    }

    /* 输入框/下拉框样式：适配flex布局，充满剩余宽度 */
    .form-input, .form-select {
        flex: 1;
        padding: 6px 8px;
        border: 1px solid #ccc;
        border-radius: 4px;
        font-size: 0.95rem;
        min-width: 200px;
    }

    /* 复选框容器适配 */
    .checkbox-item {
        margin: 20px 0;
        padding-left: 120px; /* 对齐其他表单项 */
    }

    /* 按钮容器：居中对齐 */
    .btn-container {
        text-align: center;
        margin: 2rem 0;
    }

    /* 订单预览模块样式：替代预览表格 */
    .preview-module {
        margin: 2rem 0;
    }

    .preview-title {
        font-weight: bold;
        font-size: 1.1rem;
        margin-bottom: 1rem;
        padding-bottom: 0.5rem;
        border-bottom: 1px solid #eee;
    }

    .preview-item {
        display: flex;
        align-items: center;
        gap: 1rem;
        margin-bottom: 12px;
    }

    .preview-label {
        width: 120px;
        text-align: right;
        color: #666;
        font-size: 0.95rem;
    }

    .preview-value {
        flex: 1;
        font-size: 0.95rem;
    }

    /* 购物车预览列表样式 */
    .cart-preview-list {
        margin: 1rem auto;
        max-width: 800px;
    }

    .cart-preview-header, .cart-preview-row {
        display: flex;
        justify-content: space-between;
        padding: 10px;
        border-bottom: 1px solid #eee;
    }

    .cart-preview-header {
        font-weight: bold;
        background-color: #f5f5f5;
    }

    .cart-preview-col {
        flex: 1;
        text-align: center;
    }

    .cart-total {
        text-align: right;
        font-weight: bold;
        padding: 10px;
        margin-top: 10px;
    }

    /* 步骤导航按钮样式优化 */
    .order-header {
        display: flex;
        justify-content: center;
        gap: 0.5rem;
        margin-bottom: 2rem !important;
    }

    .order-header button {
        padding: 6px 16px;
        background: #eee;
        border: 1px solid #ddd;
        border-radius: 4px;
        cursor: default;
    }
</style>

<div id="BackLink">
    <a href="${pageContext.request.contextPath}/mainForm">Return to Main Menu</a>
</div>

<div id="Catalog">
    <!-- 步骤导航（禁用，仅展示） -->
    <div class="order-header">
        <button>1. 支付&账单地址</button>
        <button>2. 收货地址</button>
        <button>3. 订单核对</button>
    </div>

    <!-- 1. 支付&账单地址表单（使用flex布局重构） -->
    <div id="tab1" style="display: block;">
        <form id="form1" class="form-container">
            <!-- 支付详情标题 -->
            <div class="form-title">Payment Details</div>

            <!-- 卡类型：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="cardType" class="form-label">Card Type:</label>
                <select name="cardType" id="cardType" class="form-select" required>
                    <option value="Visa">Visa</option>
                    <option value="MasterCard">MasterCard</option>
                    <option value="American Express">American Express</option>
                </select>
            </div>

            <!-- 卡号：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="creditCard" class="form-label">Card Number:</label>
                <input type="text" name="creditCard" id="creditCard" class="form-input" />
            </div>

            <!-- 有效期：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="expiryDate" class="form-label">Expiry Date (MM/YYYY):</label>
                <input type="text" name="expiryDate" id="expiryDate" class="form-input" placeholder="MM/YYYY" required />
            </div>

            <!-- 账单地址标题 -->
            <div class="form-title">Billing Address</div>

            <!-- 名：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billToFirstName" class="form-label">First Name:</label>
                <input type="text" name="billToFirstName" id="billToFirstName" class="form-input" value="${sessionScope.loginAccount.firstName}" required />
            </div>

            <!-- 姓：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billToLastName" class="form-label">Last Name:</label>
                <input type="text" name="billToLastName" id="billToLastName" class="form-input" value="${sessionScope.loginAccount.lastName}" required/>
            </div>

            <!-- 地址1：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billAddress1" class="form-label">Address 1:</label>
                <input type="text" name="billAddress1" id="billAddress1" class="form-input" value="${sessionScope.loginAccount.address1}" required/>
            </div>

            <!-- 地址2：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billAddress2" class="form-label">Address 2:</label>
                <input type="text" name="billAddress2" id="billAddress2" class="form-input" value="${sessionScope.loginAccount.address2}" />
            </div>

            <!-- 城市：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billCity" class="form-label">City:</label>
                <input type="text" name="billCity" id="billCity" class="form-input" value="${sessionScope.loginAccount.city}" required/>
            </div>

            <!-- 州：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billState" class="form-label">State:</label>
                <input type="text" name="billState" id="billState" class="form-input" value="${sessionScope.loginAccount.state}"/>
            </div>

            <!-- 邮编：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billZip" class="form-label">Zip:</label>
                <input type="text" name="billZip" id="billZip" class="form-input" value="${sessionScope.loginAccount.zip}" required/>
            </div>

            <!-- 国家：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="billCountry" class="form-label">Country:</label>
                <input type="text" name="billCountry" id="billCountry" class="form-input" value="${sessionScope.loginAccount.country}" required/>
            </div>

            <!-- 不同收货地址复选框 -->
            <div class="checkbox-item">
                <input type="checkbox" id="shipDiff"/>
                <label for="shipDiff">Ship to different address</label>
            </div>

            <!-- 按钮容器 -->
            <div class="btn-container">
                <button type="button" class="Button" onclick="window.location.href='${pageContext.request.contextPath}/cartForm'">Back to Cart</button>
                <button type="button" class="Button" id="btnTab1ToTab2">Continue</button>
            </div>
        </form>
    </div>

    <!-- 2. 收货地址表单（默认隐藏，flex布局重构） -->
    <div id="tab2" style="display: none;">
        <form id="form2" class="form-container">
            <!-- 收货地址标题 -->
            <div class="form-title">Shipping Address</div>

            <!-- 名：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipToFirstName" class="form-label">First Name:</label>
                <input type="text" name="shipToFirstName" id="shipToFirstName" class="form-input" required/>
            </div>

            <!-- 姓：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipToLastName" class="form-label">Last Name:</label>
                <input type="text" name="shipToLastName" id="shipToLastName" class="form-input" required/>
            </div>

            <!-- 地址1：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipAddress1" class="form-label">Address 1:</label>
                <input type="text" name="shipAddress1" id="shipAddress1" class="form-input" required/>
            </div>

            <!-- 地址2：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipAddress2" class="form-label">Address 2:</label>
                <input type="text" name="shipAddress2" id="shipAddress2" class="form-input" />
            </div>

            <!-- 城市：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipCity" class="form-label">City:</label>
                <input type="text" name="shipCity" id="shipCity" class="form-input" required/>
            </div>

            <!-- 州：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipState" class="form-label">State:</label>
                <input type="text" name="shipState" id="shipState" class="form-input" />
            </div>

            <!-- 邮编：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipZip" class="form-label">Zip:</label>
                <input type="text" name="shipZip" id="shipZip" class="form-input" required/>
            </div>

            <!-- 国家：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="shipCountry" class="form-label">Country:</label>
                <input type="text" name="shipCountry" id="shipCountry" class="form-input" required/>
            </div>

            <!-- 快递方式：form-item-horizontal 水平布局 -->
            <div class="form-item-horizontal">
                <label for="courier" class="form-label">Courier:</label>
                <select name="courier" id="courier" class="form-select" required>
                    <option value="UPS">UPS</option>
                    <option value="FedEx">FedEx</option>
                    <option value="DHL">DHL</option>
                    <option value="USPS">USPS</option>
                </select>
            </div>

            <!-- 按钮容器 -->
            <div class="btn-container">
                <button type="button" class="Button" id="btnTab2ToTab1">Back to Payment</button>
                <button type="button" class="Button" id="btnTab2ToTab3">Continue</button>
            </div>
        </form>
    </div>

    <!-- 3. 订单核对（默认隐藏，flex布局重构） -->
    <div id="tab3" style="display: none; max-width: 800px; margin: 0 auto; padding: 1rem;">
        <!-- 订单预览标题 -->
        <div class="preview-title" style="text-align: center;">Order Preview</div>

        <!-- 支付详情预览模块 -->
        <div class="preview-module">
            <div class="preview-title">Payment Details</div>
            <div class="preview-item">
                <div class="preview-label">Card Type:</div>
                <div class="preview-value" id="previewCardType"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">Card Number:</div>
                <div class="preview-value" id="previewCreditCard"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">Expiry Date (MM/YYYY):</div>
                <div class="preview-value" id="previewExpiryDate"></div>
            </div>
        </div>

        <!-- 账单地址预览模块 -->
        <div class="preview-module">
            <div class="preview-title">Billing Address</div>
            <div class="preview-item">
                <div class="preview-label">First name:</div>
                <div class="preview-value" id="previewBillToFirstName"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">Last name:</div>
                <div class="preview-value" id="previewBillToLastName"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">Address 1:</div>
                <div class="preview-value" id="previewBillAddress1"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">Address 2:</div>
                <div class="preview-value" id="previewBillAddress2"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">City:</div>
                <div class="preview-value" id="previewBillCity"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">State:</div>
                <div class="preview-value" id="previewBillState"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">Zip:</div>
                <div class="preview-value" id="previewBillZip"></div>
            </div>
            <div class="preview-item">
                <div class="preview-label">Country:</div>
                <div class="preview-value" id="previewBillCountry"></div>
            </div>
        </div>

        <!-- 收货地址预览模块 -->
        <div class="preview-module">
            <div class="preview-title">Shipping Address</div>
            <div class="preview-item" id="previewShipToFirstNameRow">
                <div class="preview-label">First name:</div>
                <div class="preview-value" id="previewShipToFirstName"></div>
            </div>
            <div class="preview-item" id="previewShipToLastNameRow">
                <div class="preview-label">Last name:</div>
                <div class="preview-value" id="previewShipToLastName"></div>
            </div>
            <div class="preview-item" id="previewShipAddress1Row">
                <div class="preview-label">Address 1:</div>
                <div class="preview-value" id="previewShipAddress1"></div>
            </div>
            <div class="preview-item" id="previewShipAddress2Row">
                <div class="preview-label">Address 2:</div>
                <div class="preview-value" id="previewShipAddress2"></div>
            </div>
            <div class="preview-item" id="previewShipCityRow">
                <div class="preview-label">City:</div>
                <div class="preview-value" id="previewShipCity"></div>
            </div>
            <div class="preview-item" id="previewShipStateRow">
                <div class="preview-label">State:</div>
                <div class="preview-value" id="previewShipState"></div>
            </div>
            <div class="preview-item" id="previewShipZipRow">
                <div class="preview-label">Zip:</div>
                <div class="preview-value" id="previewShipZip"></div>
            </div>
            <div class="preview-item" id="previewShipCountryRow">
                <div class="preview-label">Country:</div>
                <div class="preview-value" id="previewShipCountry"></div>
            </div>
            <div class="preview-item" id="previewCourierRow">
                <div class="preview-label">Courier:</div>
                <div class="preview-value" id="previewCourier"></div>
            </div>
        </div>

        <!-- 购物车商品预览列表 -->
        <div class="cart-preview-list">
            <div class="cart-preview-header">
                <div class="cart-preview-col">Item ID</div>
                <div class="cart-preview-col">Description</div>
                <div class="cart-preview-col">Quantity</div>
                <div class="cart-preview-col">Price</div>
                <div class="cart-preview-col">Total Cost</div>
            </div>

            <c:forEach var="cartItem" items="${cart.cartItemList}">
                <div class="cart-preview-row">
                    <div class="cart-preview-col">
                        <a href="itemForm?itemId=${cartItem.item.itemId}">
                                ${cartItem.item.itemId}
                        </a>
                    </div>
                    <div class="cart-preview-col">
                        <c:if test="${cartItem.item != null}">
                            ${cartItem.item.attribute1} ${cartItem.item.attribute2}
                            ${cartItem.item.attribute3} ${cartItem.item.attribute4}
                            ${cartItem.item.attribute5} ${cartItem.item.product.name}
                        </c:if>
                        <c:if test="${cartItem.item == null}">
                            <i>{description unavailable}</i>
                        </c:if>
                    </div>
                    <div class="cart-preview-col">${cartItem.quantity}</div>
                    <div class="cart-preview-col">
                        <fmt:formatNumber value="${cartItem.item.listPrice}" pattern="$#,##0.00" />
                    </div>
                    <div class="cart-preview-col">
                        <fmt:formatNumber value="${cartItem.total}" pattern="$#,##0.00" />
                    </div>
                </div>
            </c:forEach>

            <div class="cart-total">
                Total: <fmt:formatNumber value="${cart.subTotal}" pattern="$#,##0.00" />
            </div>
        </div>

        <!-- 按钮容器 -->
        <div class="btn-container">
            <button type="button" class="Button" id="btnTab3ToTab2">Back to Shipping</button>
            <button type="button" class="Button" id="btnSubmitOrder">Confirm Order</button>
        </div>
    </div>
</div>

<%-- 定义全局变量供JS使用 --%>
<script>
    var ctxPath = "${pageContext.request.contextPath}";
</script>

<%-- 引入外部JS文件 --%>
<script src="${pageContext.request.contextPath}/js/order.js"></script>

<%@ include file="../common/bottom.jsp"%>