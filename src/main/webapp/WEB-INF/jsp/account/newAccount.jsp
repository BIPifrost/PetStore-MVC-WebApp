<%@ include file="../common/top.jsp"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>

<div class="register-card">
    <!-- 错误提示：应用统一错误类选择器 -->
    <c:if test="${requestScope.newAccountMsg != null}">
        <p class="error-msg">${requestScope.newAccountMsg}</p>
    </c:if>

    <form action="newAccount" method="POST" class="register-form">
        <!-- 标题：应用表单标题类选择器 -->
        <h3 class="form-title">User Information</h3>

        <!-- User ID：应用垂直布局+标签+输入框+反馈类选择器 -->
        <div class="form-item-vertical">
            <label for="usernameInput" class="form-label">User ID:</label>
            <input type="text" name="username" id="usernameInput" required class="form-input"/>
            <span id="feedback" class="form-feedback"></span>
        </div>

        <!-- New password：应用垂直布局+标签+输入框类选择器 -->
        <div class="form-item-vertical">
            <label for="passwordInput" class="form-label">New password:</label>
            <input type="text" name="password" id="passwordInput" required class="form-input"/>
        </div>

        <!-- Repeat password：应用垂直布局+标签+输入框类选择器 -->
        <div class="form-item-vertical">
            <label class="form-label">Repeat password:</label>
            <input type="text" name="repeatedPassword" required class="form-input"/>
        </div>

        <!-- Email：应用垂直布局+标签+输入框类选择器 -->
        <div class="form-item-vertical">
            <label for="emailInput" class="form-label">Email:</label>
            <input type="text" id="emailInput" name="email" value="${sessionScope.loginAccount.email}" required class="form-input"/>
        </div>

        <!-- Verification code：应用水平布局+标签+输入框+按钮类选择器 -->
        <div class="form-item-horizontal">
            <label class="form-label">Verification code:</label>
            <input type="text" name="verificationCode" placeholder="verification code" required class="form-input verify-input"/>
            <button type="button" id="sendCodeButton" onclick="sendVerificationCode()" class="form-btn-send">
                Send VerificationCode
            </button>
        </div>

        <!-- accountInfo.jsp：应用容器类选择器 -->
        <div class="account-info-wrap">
            <%@ include file="accountInfo.jsp"%>
        </div>

        <!-- 提交按钮：应用统一提交按钮类选择器 -->
        <input type="submit" value="Save Account Information" class="form-submit">
    </form>
</div>

<script src="js/check-username.js"></script>

<script>
    var countdown = 60; // 倒计时 60 秒
    var sendButton = document.getElementById("sendCodeButton");

    function setTime() {
        if (countdown == 0) {
            sendButton.removeAttribute("disabled");
            sendButton.innerText = "send code";
            countdown = 60;
            return;
        } else {
            sendButton.setAttribute("disabled", true);
            sendButton.innerText = "(" + countdown + "s) 后重发";
            countdown--;
        }
        setTimeout(function() {
            setTime()
        }, 1000)
    }

    function sendVerificationCode() {
        var email = document.getElementById("emailInput").value;
        if (!email) {
            alert("Input the Email！");
            return;
        }

        // 1. 禁用按钮并开始倒计时
        setTime();

        // 2. 发送 AJAX 请求到 Servlet
        var xhr = new XMLHttpRequest();
        xhr.open("POST", "sendCode", true); // 假设您的 Servlet 映射路径是 /sendCode
        xhr.setRequestHeader("Content-Type", "application/x-www-form-urlencoded");
        xhr.onreadystatechange = function() {
            if (xhr.readyState == 4 && xhr.status == 200) {
                var responseMsg = xhr.responseText;
                alert(responseMsg); // 提示用户发送成功或失败
            }
        }
        xhr.send("email=" + email);
    }
</script>
<%@ include file="../common/bottom.jsp"%>