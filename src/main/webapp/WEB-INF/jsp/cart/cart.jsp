<%@ include file="../common/top.jsp"%>

<div id="BackLink">
    <a href="mainForm">Return to Main Menu</a>
</div>

<div id="Catalog">
    <div id="Cart">
        <h2>Shopping Cart</h2>

        <%-- 保留原表单，阻止Enter提交 --%>
        <form action="updateCart" method="post" onkeydown="if(event.keyCode===13){event.preventDefault();return false;}">
            <table>
                <tr>
                    <th><b>Item ID</b></th>
                    <th><b>Product ID</b></th>
                    <th><b>Description</b></th>
                    <th><b>In Stock?</b></th>
                    <th><b>Quantity</b></th>
                    <th><b>List Price</b></th>
                    <th><b>Total Cost</b></th>
                    <th>&nbsp;</th>
                </tr>

                <c:choose>
                    <c:when test="${empty sessionScope.cart or sessionScope.cart.numberOfItems == 0}">
                        <tr>
                            <td colspan="8"><b>Your cart is empty.</b></td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="cartItem" items="${sessionScope.cart.cartItems}">
                            <tr>
                                <td>
                                    <a href="itemForm?itemId=${cartItem.item.itemId}">${cartItem.item.itemId}</a>
                                </td>
                                <td>${cartItem.item.product.productId}</td>
                                <td>
                                        ${cartItem.item.attribute1} ${cartItem.item.attribute2}
                                        ${cartItem.item.attribute3} ${cartItem.item.attribute4}
                                        ${cartItem.item.attribute5} ${cartItem.item.product.name}
                                </td>
                                <td>${cartItem.inStock}</td>
                                <td>
                                    <input type="number"
                                           class="quantity-input"
                                           data-itemid="${cartItem.item.itemId}"
                                           name="${cartItem.item.itemId}"
                                           value="${cartItem.quantity}"
                                           min="1"
                                           oninput="updateCartQuantity(this)" />
                                </td>
                                <td>
                                    <fmt:formatNumber value="${cartItem.item.listPrice}" pattern="$#,##0.00" />
                                </td>
                                <td id="total-cost-${cartItem.item.itemId}" class="cart-item-total">
                                    <fmt:formatNumber value="${cartItem.total}" pattern="$#,##0.00" />
                                </td>
                                <td>
                                    <a href="removeCartItem?workingItemId=${cartItem.item.itemId}" class="Button">Remove</a>
                                </td>
                            </tr>
                        </c:forEach>

                        <%-- 修复Sub Total行：删除嵌套td，修正colspan，恢复原始布局 --%>
                        <tr>
                                <%-- colspan=7 覆盖前7列，包含Sub Total文本+按钮 --%>
                            <td colspan="7">
                                Sub Total: <span id="cart-subtotal">
                                    <fmt:formatNumber value="${sessionScope.cart.subTotal}" pattern="$#,##0.00" />
                                </span>
                                <input type="submit" value="Update Cart" />
                            </td>
                                <%-- 最后一列留空，匹配表头的8列结构 --%>
                            <td>&nbsp;</td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </table>
        </form>

        <c:if test="${not empty sessionScope.cart and sessionScope.cart.numberOfItems > 0}">
            <a href="orderEntry" class="Button">Proceed to Checkout</a>
        </c:if>
    </div>

    <div id="MyList">
        <c:if test="${sessionScope.loginAccount != null}">
            <c:if test="${!empty sessionScope.loginAccount.listOption}">
                <%@ include file="includeMyList.jsp"%>
            </c:if>
        </c:if>
    </div>

<%--    <div id="Separator">&nbsp;</div>--%>
</div>

<script>
    // 格式化金额（兼容各种数值格式）
    function formatCurrency(amount) {
        if (!amount || isNaN(Number(amount))) return '$0.00';
        const num = Number(amount);
        return '$' + num.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ",");
    }

    // 实时更新购物车数量
    function updateCartQuantity(input) {
        // 1. 校验数量
        const newQuantity = Math.max(1, parseInt(input.value) || 1);
        input.value = newQuantity;

        // 2. 找到当前商品行，计算小计
        let tr = input;
        while (tr.tagName !== "TR") {
            tr = tr.parentElement;
            if (!tr) return;
        }
        const tds = tr.querySelectorAll("td");
        const listPriceTd = tds[5]; // 第6列=List Price
        const listPrice = Number(listPriceTd.textContent.replace(/[^0-9.]/g, "")) || 0;
        const manualSubtotal = listPrice * newQuantity;

        // 3. 更新当前商品的Total Cost
        const totalCostTd = tds[6]; // 第7列=Total Cost
        totalCostTd.textContent = formatCurrency(manualSubtotal);

        // 4. 累加所有商品小计，更新Sub Total（仅更新span，保留按钮）
        let total = 0;
        document.querySelectorAll(".cart-item-total").forEach(costTd => {
            const cost = Number(costTd.textContent.replace(/[^0-9.]/g, "")) || 0;
            total += cost;
        });
        const subTotalSpan = document.getElementById("cart-subtotal");
        if (subTotalSpan) {
            subTotalSpan.textContent = formatCurrency(total);
        }

        // 5. AJAX同步后端（Session+数据库）
        const itemId = input.getAttribute("data-itemid");
        const xhr = new XMLHttpRequest();
        xhr.open("POST", "${pageContext.request.contextPath}/cart/updateQuantity", true);
        xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
        xhr.send("itemId=" + encodeURIComponent(itemId) + "&newQuantity=" + encodeURIComponent(newQuantity));
    }
</script>

<%@ include file="../common/bottom.jsp"%>