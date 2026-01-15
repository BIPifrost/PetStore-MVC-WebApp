<%@ include file="../common/top.jsp"%>

<div id="BackLink">
    <a href="productForm?productId=${sessionScope.product.productId}">
        &larr; Return to ${sessionScope.product.productId}
    </a>
</div>

<div id="CardShow">

    <div class="product-card">

        <div class="card-header">
            <h1 class="card-title">
                ${sessionScope.item.attribute1}
                ${sessionScope.item.attribute2} ${sessionScope.item.attribute3}
                ${sessionScope.item.attribute4} ${sessionScope.item.attribute5}
                ${sessionScope.product.name}
            </h1>
            <span class="card-subtitle">Item ID: ${sessionScope.item.itemId}</span>
        </div>

        <div class="card-body">
            <p class="product-desc">
                ${sessionScope.product.description}
            </p>

            <div class="stock-info">
                <c:if test="${sessionScope.item.quantity <= 0}">
                    <span class="stock-status back-ordered">Back ordered</span>
                </c:if>
                <c:if test="${sessionScope.item.quantity > 0}">
                    <span class="stock-status in-stock">
                        &#10004; ${sessionScope.item.quantity} in stock
                    </span>
                </c:if>
            </div>
        </div>

        <div class="card-footer">
            <div class="price-tag">
                <fmt:formatNumber value="${sessionScope.item.listPrice}" pattern="$#,##0.00" />
            </div>

            <a href="addItemToCart?workingItemId=${sessionScope.item.itemId}" class="add-cart-btn">
                Add to Cart
            </a>
        </div>

    </div>
</div>

<%@ include file="../common/bottom.jsp"%>



