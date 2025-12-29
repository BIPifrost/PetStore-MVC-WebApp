<%--
  Created by IntelliJ IDEA.
  User: 17506
  Date: 2025/11/5
  Time: 15:12
  To change this template use File | Settings | File Templates.
--%>
<%@ include file="../common/top.jsp"%>


<script src="[https://code.jquery.com/jquery-3.6.0.min.js](https://code.jquery.com/jquery-3.6.0.min.js)"></script>

<style>
    #product-tooltip {
        position: absolute;
        display: none; /* 默认隐藏 */
        border: 1px solid #ccc;
        background-color: #fff;
        padding: 15px;
        box-shadow: 2px 2px 5px rgba(0,0,0,0.2);
        z-index: 1000; /* 保证在最上层 */
        width: 250px;
        border-radius: 5px;
        font-size: 14px;
        line-height: 1.5;
    }

    /* 悬浮窗内标题样式 */
    #product-tooltip .tooltip-title {
        font-weight: bold;
        color: #333;
        margin-bottom: 5px;
        font-size: 16px;
        border-bottom: 1px solid #eee;
        padding-bottom: 5px;
    }

    #product-tooltip .tooltip-price {
        color: green;
        font-weight: bold;
        margin-top: 5px;
    }
</style>


<div id="BackLink">
    <a href="mainForm">Return to Main Menu</a>
</div>

<div id="Catalog">

    <table>
        <tr>
            <th>&nbsp;</th>
            <th>Product ID</th>
            <th>Name</th>
        </tr>
        <c:forEach var="product" items="${sessionScope.productList}">
            <tr>
                <td>
                    <a href="productForm?productId=${product.productId}"
                       class="product-description-link"
                       data-product-id="${product.productId}">
                            ${product.description}
                    </a>
                </td>
                <td>
                    <b>
                        <a href="productForm?productId=${product.productId}">
                            <font color="BLACK"> ${product.productId} </font>
                        </a>
                    </b>
                </td>
                <td>${product.name}</td>
            </tr>
        </c:forEach>
        <tr>
            <td></td>
        </tr>

    </table>

</div>

<div id="product-tooltip">
    <div class="tooltip-title"></div>
    <div class="tooltip-content"></div>
    <div class="tooltip-price"></div>
</div>

<%@ include file="../common/bottom.jsp"%>

<script type="text/javascript">
    $(document).ready(function() {
        var $tooltip = $('#product-tooltip');
        $('.product-description-link').on('mouseenter', 'img, image', function(e) {

            var productId = $(this).closest('a').attr('data-product-id');

            if (!productId) return;

            $tooltip.find('.tooltip-title').text("Loading...");
            $tooltip.find('.tooltip-content').text("");
            $tooltip.find('.tooltip-price').text("");

            updateTooltipPosition(e);
            $tooltip.show();

            $.ajax({
                url: 'productTooltip',
                type: 'GET',
                data: { productId: productId },
                dataType: 'json',
                success: function(product) {
                    if(product && product.productId) {
                        $tooltip.find('.tooltip-title').text(product.name || product.productId);
                        $tooltip.find('.tooltip-content').text("Category: " + product.categoryId);
                        $tooltip.find('.tooltip-price').text("Price: $" + product.listPrice);
                    } else {
                        $tooltip.find('.tooltip-title').text("No details found.");
                    }
                },
                error: function() {
                    $tooltip.find('.tooltip-title').text("Error fetching details.");
                }
            });

        }).on('mouseleave', 'img, image', function() {
            $tooltip.hide();

        }).on('mousemove', 'img, image', function(e) {
            updateTooltipPosition(e);
        });

        function updateTooltipPosition(e) {
            var top = e.pageY + 10;
            var left = e.pageX + 20;

            $tooltip.css({
                top: top + 'px',
                left: left + 'px'
            });
        }
    });
</script>