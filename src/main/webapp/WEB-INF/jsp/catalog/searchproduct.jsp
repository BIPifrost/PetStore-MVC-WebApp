
<%@ include file="../common/top.jsp"%>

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