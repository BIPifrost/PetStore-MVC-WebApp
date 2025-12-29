
<%@ include file="../common/top.jsp"%>

<style>
    /* 悬浮窗样式 */
    #category-tooltip {
        position: absolute;
        display: none; /* 默认隐藏 */
        border: 1px solid #333;
        background-color: #fff9e6; /* 淡黄色背景 */
        padding: 10px;
        width: 250px;
        box-shadow: 3px 3px 5px rgba(0,0,0,0.3);
        z-index: 1000;
        border-radius: 5px;
        font-family: Arial, sans-serif;
        font-size: 12px;
    }

    #category-tooltip h4 {
        margin: 0 0 5px 0;
        color: #006400; /* 深绿色标题 */
        border-bottom: 1px dashed #999;
        padding-bottom: 3px;
    }

    #category-tooltip ul {
        list-style-type: none;
        padding: 0;
        margin: 0;
    }

    #category-tooltip li {
        margin-bottom: 3px;
    }
</style>

<div id="Welcome">
    <div id="WelcomeContent">
        <%--    <c:if test="${sessionScope.accountBean != null }">--%>
        <%--      <c:if test="${sessionScope.accountBean.authenticated}">--%>
        <%--      Welcome ${sessionScope.accountBean.account.firstName}!--%>
        <%--      </c:if>--%>
        <%--    </c:if>--%>
    </div>
</div>

<div id="Main">
    <div id="Sidebar">
        <div id="SidebarContent">
            <a href="categoryForm?categoryId=FISH"
               onmousemove="showCategoryInfo(event, 'FISH')"
               onmouseout="hideCategoryInfo()"><img src="images/fish_icon.gif" /></a> <br />
            Saltwater, Freshwater <br />

            <a href="categoryForm?categoryId=DOGS"
               onmousemove="showCategoryInfo(event, 'DOGS')"
               onmouseout="hideCategoryInfo()"><img src="images/dogs_icon.gif" /></a> <br />
            Various Breeds <br />

            <a href="categoryForm?categoryId=CATS"
               onmousemove="showCategoryInfo(event, 'CATS')"
               onmouseout="hideCategoryInfo()"><img src="images/cats_icon.gif" /></a> <br />
            Various Breeds, Exotic Varieties <br />

            <a href="categoryForm?categoryId=REPTILES"
               onmousemove="showCategoryInfo(event, 'REPTILES')"
               onmouseout="hideCategoryInfo()"><img src="images/reptiles_icon.gif" /></a> <br />
            Lizards, Turtles, Snakes <br />

            <a href="categoryForm?categoryId=BIRDS"
               onmousemove="showCategoryInfo(event, 'BIRDS')"
               onmouseout="hideCategoryInfo()"><img src="images/birds_icon.gif" /></a> <br />
            Exotic Varieties
        </div>
    </div>

    <div id="MainImage">
        <div id="MainImageContent">
            <map name="estoremap">
                <area alt="Birds" coords="72,2,280,250" href="categoryForm?categoryId=BIRDS" shape="RECT"
                      onmousemove="showCategoryInfo(event, 'BIRDS')"
                      onmouseout="hideCategoryInfo()" />

                <area alt="Fish" coords="2,180,72,250" href="categoryForm?categoryId=FISH" shape="RECT"
                      onmousemove="showCategoryInfo(event, 'FISH')"
                      onmouseout="hideCategoryInfo()" />

                <area alt="Dogs" coords="60,250,130,320" href="categoryForm?categoryId=DOGS" shape="RECT"
                      onmousemove="showCategoryInfo(event, 'DOGS')"
                      onmouseout="hideCategoryInfo()" />

                <area alt="Reptiles" coords="140,270,210,340" href="categoryForm?categoryId=REPTILES" shape="RECT"
                      onmousemove="showCategoryInfo(event, 'REPTILES')"
                      onmouseout="hideCategoryInfo()" />

                <area alt="Cats" coords="225,240,295,310" href="categoryForm?categoryId=CATS" shape="RECT"
                      onmousemove="showCategoryInfo(event, 'CATS')"
                      onmouseout="hideCategoryInfo()" />

                <area alt="Birds" coords="280,180,350,250" href="categoryForm?categoryId=BIRDS" shape="RECT"
                      onmousemove="showCategoryInfo(event, 'BIRDS')"
                      onmouseout="hideCategoryInfo()" />
            </map>
            <img height="355" src="images/splash.gif" align="middle"
                 usemap="#estoremap" width="350" /></div>
    </div>

    <div id="Separator">&nbsp;</div>
</div>

<div id="category-tooltip"></div>

<script type="text/javascript">
    // 缓存 XMLHttpRequest 对象
    var xmlHttp;

    // 创建 XMLHttpRequest 对象
    function createXMLHttpRequest() {
        if (window.XMLHttpRequest) {
            xmlHttp = new XMLHttpRequest();
        } else if (window.ActiveXObject) {
            xmlHttp = new ActiveXObject("Microsoft.XMLHTTP");
        }
    }

    // 鼠标移入事件：发起 AJAX 请求
    function showCategoryInfo(event, categoryId) {
        createXMLHttpRequest();
        var url = "categoryAjax?categoryId=" + categoryId + "&timestamp=" + new Date().getTime();

        xmlHttp.open("GET", url, true);
        xmlHttp.onreadystatechange = function() {
            handleStateChange(event);
        };
        xmlHttp.send(null);
    }


    function handleStateChange(e) {
        if (xmlHttp.readyState == 4) {
            if (xmlHttp.status == 200) {

                var products = JSON.parse(xmlHttp.responseText);

                var content = "<h4>Top Products</h4>";
                if (products.length > 0) {
                    content += "<ul>";
                    var limit = products.length > 3 ? 3 : products.length;
                    for (var i = 0; i < limit; i++) {
                        content += "<li><b>" + products[i].name + "</b>: " + products[i].id + "</li>";
                    }
                    content += "</ul>";
                    if (products.length > 3) content += "<div>...and more!</div>";
                } else {
                    content += "<p>No products available.</p>";
                }
                var tooltip = document.getElementById("category-tooltip");
                tooltip.innerHTML = content;
                tooltip.style.display = "block";
                tooltip.style.left = (e.clientX + 15) + "px"; // 鼠标右侧 15px
                tooltip.style.top = (e.clientY + 15) + "px";  // 鼠标下方 15px
            }
        }
    }
    function hideCategoryInfo() {
        if (xmlHttp && xmlHttp.readyState !== 4) {
            xmlHttp.abort();
        }
        var tooltip = document.getElementById("category-tooltip");
        tooltip.style.display = "none";
    }
</script>

<%@ include file="../common/bottom.jsp"%>
