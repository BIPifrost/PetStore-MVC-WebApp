<%@ page contentType="text/html;charset=UTF-8" language="java"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>

<!DOCTYPE html>

<html>
<head>
    <title>MyPetStore</title>
    <link rel="StyleSheet" href="css/mypetstore.css" type="text/css" media="screen" />
    <script src="https://cdn.bootcdn.net/ajax/libs/jquery/3.6.1/jquery.min.js"></script>
</head>

<body>
<div class="container">
    <div id="Header">

        <div>
            <a href="mainForm" id="Logo">
                <img src="images/logo-topbar.gif" alt="MyPetStore" height="40">
    <%--            <span>宠物商城</span>--%>
            </a>
        </div>

        <div id="Search">
            <div id="SearchContent">
                <form action="searchForm" method="post" id="SearchForm">
                    <input type="text" name="keyword" id="keyword" placeholder="搜索宠物商店"/>
                    <input type="submit" value="搜索" id="SearchButton"/>
                </form>
                <div id="productAutoComplete" >
                    <ul id="productAutoList">
                    </ul>
                </div>
            </div>
        </div>

        <div id="Menu">
            <a href="cartForm">
                <img align="middle" name="img_cart" src="images/cart.gif" />
            </a>
            <div id="MenuContent">

                <c:if test="${sessionScope.loginAccount == null}">
                    <a href="signonForm" class="btn">登录</a>
                    <a href="newAccount" class="btn">注册</a>
                </c:if>

                <c:if test="${sessionScope.loginAccount != null}">
                    <a href="signoff">退出</a>
                    <a href="myAccount">我的账号</a>
                    <a href="listOrder">我的订单</a>
                </c:if>

            </div>
        </div>
    </div>
</div>

<div class="container">
    <div id="QuickLinks">
        <div id="Nav">
            <div class="Separator"></div>
            <a href="categoryForm?categoryId=FISH" class="NavCategory">
                <img src="images/sm_fish.gif" />
                <span>鱼类</span>
            </a>
            <div class="Separator"></div>

            <a href="categoryForm?categoryId=DOGS" class="NavCategory">
                <img src="images/sm_dogs.gif" />
                <span>小狗</span>
            </a>
            <div class="Separator"></div>

            <a href="categoryForm?categoryId=REPTILES" class="NavCategory">
                <img src="images/sm_reptiles.gif" />
                <span>爬行动物</span>
            </a>
            <div class="Separator"></div>

            <a href="categoryForm?categoryId=CATS" class="NavCategory">
                <img src="images/sm_cats.gif" />
                <span>猫咪</span>
            </a>
            <div class="Separator"></div>

            <a href="categoryForm?categoryId=BIRDS" class="NavCategory">
                <img src="images/sm_birds.gif" />
                <span>鸟类</span>
            </a>
        </div>
        <div id="HelpLink">
            <a href="help.html" class="NavCategory">帮助中心</a>
        </div>

    </div>
</div>
<div class="container">
    <div id="Content">
