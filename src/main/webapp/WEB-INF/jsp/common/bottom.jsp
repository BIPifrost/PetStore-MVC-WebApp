<%@ page contentType="text/html;charset=UTF-8" language="java"%>
</div>
</div>

<div class="container">
    <div id="Footer">

        <div class="footer-section">
            <div id="Logo" >
                <img src="images/logo-topbar.gif" alt="MyPetStore" height="30">
            </div>
            <div class="social-links">
                <a href="https://www.csu.edu.cn" class="links">
<%--                    <img src="images/new-images/school.png" />--%>
                    CSU
                </a>
                <a href="https://gitee.com/wwwaker/web2025" class="links">
<%--                    <img src="images/new-images/github.png" />--%>
                    Gitee
                </a>
            </div>

        </div>
        <div class="footer-section">
            <div class="footer-title">快速链接</div>
            <ul class="footer-links">
                <li><a href="mainForm">首页</a></li>
                <li><a href="categoryForm?categoryId=FISH">鱼类</a></li>
                <li><a href="categoryForm?categoryId=DOGS">狗狗</a></li>
                <li><a href="categoryForm?categoryId=CATS">猫咪</a></li>
                <li><a href="categoryForm?categoryId=BIRDS">鸟类</a></li>
                <li><a href="categoryForm?categoryId=REPTILES">爬行动物</a></li>
            </ul>
        </div>

        <div class="footer-section">
            <c:if test="${sessionScope.loginAccount != null }">
                <c:if test="${sessionScope.loginAccount.bannerOption}">
                    ${sessionScope.loginAccount.bannerName}
                </c:if>
            </c:if>
        </div>

    </div>
</div>
<script src="js/productAutoComplete.js"></script>
</body>
</html>