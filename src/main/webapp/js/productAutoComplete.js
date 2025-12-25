
$(function (){
    $('#keyword').on('keyup', function () {
        var keyword = $(this).val();
        $.ajax({
            type:'GET',
            url:'http://localhost:8080/mypetstore/productAutoComplete?keyword',
            success:function (data) {
                console.log(data);
            },
            error:function (errorMsg) {
                console.log(errorMsg);
            }
        })
    })
})