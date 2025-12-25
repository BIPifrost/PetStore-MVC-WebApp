
$(function (){
    $('#keyword').on('mouseenter input focus', function () {
        var keyword = $(this).val();
        if (keyword !== '' && keyword!== null && keyword.length !== 0) {
            $.ajax({
                type:'GET',
                url:'http://localhost:8080/productAutoComplete?keyword='+keyword,
                success: function (data) {
                    var productListHTML = '';
                    for (var i = 0; i < data.length; i++) {
                        productListHTML += '<li class="productAutoItem" data-productId="' + data[i].productId + '">';
                        productListHTML += data[i].name;
                        productListHTML += '</li>';
                    }
                    $('#productAutoList').html(productListHTML);
                    $('#productAutoComplete').show();
                },
                error: function (errorMsg) {
                    console.log(errorMsg);
                }
            })
        }else{
            $('#productAutoComplete').hide();
        }
    })

    $(document).on('click', '.productAutoItem', function () {
        var productId = $(this).data('productid');
        var productName = $(this).text();
        $('#productAutoComplete').hide();
        // $('#keyword').val(productName);

        window.location.href = 'http://localhost:8080/productForm?productId='+productId;
    });

    $('#productAutoComplete').on('mouseleave', function () {
        $(this).hide();
    });
})