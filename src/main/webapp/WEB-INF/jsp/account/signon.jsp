<%@ include file="../common/top.jsp"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%--<body style="margin: 0; padding: 0; box-sizing: border-box; font-family: 'Microsoft YaHei', sans-serif; background-color: #f5f5f5; display: flex; justify-content: center; align-items: center; min-height: 100vh;">--%>

<div class="login-card">
    <form action="signOn" method="post" class="login-form">
        <!-- 提示文本：应用类选择器 -->
        <div class="form-tip">
            Please enter your username and password.
        </div>

        <!-- 错误提示：应用类选择器 -->
        <c:if test="${requestScope.signOnMsg != null}">
            <div class="error-msg">
                    ${requestScope.signOnMsg}
            </div>
        </c:if>

        <!-- 用户名输入框：应用垂直布局+标签+输入框类选择器 -->
        <div class="form-item-vertical">
            <label for="username" class="form-label">Username</label>
            <input type="text" name="username" id="username" placeholder="Please enter your username"
                   class="form-input">
        </div>

        <!-- 密码输入框：应用垂直布局+标签+输入框类选择器 -->
        <div class="form-item-vertical">
            <label for="password" class="form-label">Password</label>
            <input type="password" name="password" id="password" placeholder="Please enter your password"
                   class="form-input">
        </div>

        <!-- 验证码区域：应用水平布局+标签+输入框+图片类选择器 -->
        <div class="form-item-horizontal">
            <label class="form-label">Vertification Code</label>
            <input type="text" name="captchaInput" required placeholder="Input the code"
                   class="form-input captcha-input">
            <img id="captchaImg" src="captchaImage"
                 onclick="this.src='captchaImage?' + new Date().getTime()"
                 alt="Click to refresh captcha"
                 class="captcha-img">
        </div>

        <!-- 登录按钮：应用提交按钮类选择器 -->
        <input type="submit" value="Login" class="form-submit">
    </form>

    <!-- 注册链接：应用容器+链接类选择器 -->
    <div class="register-link-wrap">
        Need a username and password?
        <a href="${pageContext.request.contextPath}/newAccount" class="register-link">
            Register Now!
        </a>
    </div>
</div>
<%--</body>--%>

<%@ include file="../common/bottom.jsp"%>

