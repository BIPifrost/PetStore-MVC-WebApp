<%@ include file="../common/top.jsp"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<style>
    /* 核心flex样式（保留你指定的两个类） */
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
        margin-bottom: 16px;
    }

    /* 订单详情配套样式，保持和之前订单页面视觉统一 */
    .order-detail-container {
        max-width: 800px;
        margin: 0 auto;
        padding: 1rem 2rem;
    }

    /* 订单标题样式（替代原有表头合并单元格） */
    .order-title {
        font-size: 1.3rem;
        font-weight: bold;
        text-align: center;
        padding: 1rem 0;
        margin-bottom: 2rem;
        border-bottom: 1px solid #eee;
    }

    /* 模块标题样式（替代原有<th colspan="2">） */
    .module-title {
        font-size: 1.1rem;
        font-weight: bold;
        margin: 1.5rem 0 1rem 0;
        padding-bottom: 0.5rem;
        border-bottom: 1px solid #eee;
    }

    /* 标签样式：固定宽度右对齐，确保布局整齐 */
    .detail-label {
        width: 140px;
        text-align: right;
        color: #666;
        font-size: 0.95rem;
    }

    /* 内容值样式：充满剩余宽度，展示订单数据 */
    .detail-value {
        flex: 1;
        font-size: 0.95rem;
        color: #333;
    }

    /* 订单商品列表样式（替代内嵌表格） */
    .order-item-list {
        margin: 2rem 0;
        border: 1px solid #eee;
        border-radius: 4px;
        overflow: hidden;
    }

    /* 商品列表头部 */
    .item-list-header {
        display: flex;
        justify-content: space-between;
        padding: 12px 10px;
        background-color: #f5f5f5;
        font-weight: bold;
    }

    /* 商品列表行 */
    .item-list-row {
        display: flex;
        justify-content: space-between;
        padding: 12px 10px;
        border-bottom: 1px solid #eee;
    }

    /* 商品列表列（适配弹性布局） */
    .item-list-col {
        flex: 1;
        text-align: center;
        font-size: 0.9rem;
    }

    /* 订单总计样式 */
    .order-total {
        text-align: right;
        font-weight: bold;
        font-size: 1.05rem;
        padding: 1rem;
        margin-top: 0.5rem;
    }

    /* 订单状态样式 */
    .order-status {
        margin: 1rem 0;
        padding-left: 140px;
        font-size: 0.95rem;
    }
</style>

<div id="BackLink">
    <a href="mainForm">Return to Main Menu</a>
</div>

<div id="Catalog">
    <!-- 订单详情容器：包裹所有内容，实现居中对齐 -->
    <div class="order-detail-container">
        <!-- 订单标题（替代原有第一个表格行，展示订单号和日期） -->
        <div class="order-title">
            Order #${order.orderId}
            <br>
            <fmt:formatDate value="${order.orderDate}" pattern="yyyy/MM/dd hh:mm:ss" />
        </div>

        <!-- 1. 支付详情模块（使用form-item-horizontal实现水平布局） -->
        <div class="module-title">Payment Details</div>
        <div class="form-item-horizontal">
            <div class="detail-label">Card Type:</div>
            <div class="detail-value"><c:out value="${order.cardType}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Card Number:</div>
            <div class="detail-value"><c:out value="${order.creditCard}" /> * Fake number!</div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Expiry Date (MM/YYYY):</div>
            <div class="detail-value"><c:out value="${order.expiryDate}" /></div>
        </div>

        <!-- 2. 账单地址模块（使用form-item-horizontal实现水平布局） -->
        <div class="module-title">Billing Address</div>
        <div class="form-item-horizontal">
            <div class="detail-label">First name:</div>
            <div class="detail-value"><c:out value="${order.billToFirstName}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Last name:</div>
            <div class="detail-value"><c:out value="${order.billToLastName}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Address 1:</div>
            <div class="detail-value"><c:out value="${order.billAddress1}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Address 2:</div>
            <div class="detail-value"><c:out value="${order.billAddress2}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">City:</div>
            <div class="detail-value"><c:out value="${order.billCity}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">State:</div>
            <div class="detail-value"><c:out value="${order.billState}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Zip:</div>
            <div class="detail-value"><c:out value="${order.billZip}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Country:</div>
            <div class="detail-value"><c:out value="${order.billCountry}" /></div>
        </div>

        <!-- 3. 收货地址模块（使用form-item-horizontal实现水平布局） -->
        <div class="module-title">Shipping Address</div>
        <div class="form-item-horizontal">
            <div class="detail-label">First name:</div>
            <div class="detail-value"><c:out value="${order.shipToFirstName}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Last name:</div>
            <div class="detail-value"><c:out value="${order.shipToLastName}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Address 1:</div>
            <div class="detail-value"><c:out value="${order.shipAddress1}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Address 2:</div>
            <div class="detail-value"><c:out value="${order.shipAddress2}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">City:</div>
            <div class="detail-value"><c:out value="${order.shipCity}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">State:</div>
            <div class="detail-value"><c:out value="${order.shipState}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Zip:</div>
            <div class="detail-value"><c:out value="${order.shipZip}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Country:</div>
            <div class="detail-value"><c:out value="${order.shipCountry}" /></div>
        </div>
        <div class="form-item-horizontal">
            <div class="detail-label">Courier:</div>
            <div class="detail-value"><c:out value="${order.courier}" /></div>
        </div>

        <!-- 订单状态 -->
        <div class="order-status">Status: <c:out value="${order.status}" /></div>

        <!-- 4. 订单商品列表（替代内嵌表格，使用弹性布局） -->
        <div class="order-item-list">
            <!-- 商品列表头部 -->
            <div class="item-list-header">
                <div class="item-list-col">Item ID</div>
                <div class="item-list-col">Description</div>
                <div class="item-list-col">Quantity</div>
                <div class="item-list-col">Price</div>
                <div class="item-list-col">Total Cost</div>
            </div>

            <!-- 商品列表数据行 -->
            <c:forEach var="lineItem" items="${order.lineItems}">
                <div class="item-list-row">
                    <div class="item-list-col">
                        <a href="${pageContext.request.contextPath}/itemForm?itemId=${lineItem.item.itemId}">
                                ${lineItem.item.itemId}
                        </a>
                    </div>
                    <div class="item-list-col">
                        <c:if test="${lineItem.item != null}">
                            ${lineItem.item.attribute1} ${lineItem.item.attribute2}
                            ${lineItem.item.attribute3} ${lineItem.item.attribute4}
                            ${lineItem.item.attribute5} ${lineItem.item.product.name}
                        </c:if>
                        <c:if test="${lineItem.item == null}">
                            <i>{description unavailable}</i>
                        </c:if>
                    </div>
                    <div class="item-list-col">${lineItem.quantity}</div>
                    <div class="item-list-col">
                        <fmt:formatNumber value="${lineItem.unitPrice}" pattern="$#,##0.00" />
                    </div>
                    <div class="item-list-col">
                        <fmt:formatNumber value="${lineItem.total}" pattern="$#,##0.00" />
                    </div>
                </div>
            </c:forEach>
        </div>

        <!-- 订单总计 -->
        <div class="order-total">
            Total: <fmt:formatNumber value="${order.totalPrice}" pattern="$#,##0.00" />
        </div>
    </div>
</div>

<%@ include file="../common/bottom.jsp"%>