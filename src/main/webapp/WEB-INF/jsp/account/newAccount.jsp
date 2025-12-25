<%@ include file="../common/top.jsp"%>
<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>

<div id="Catalog">
    <c:if test="${requestScope.newAccountMsg != null}">
        <p><font color="red"> ${requestScope.newAccountMsg} </font></p>
    </c:if>
    <form action="newAccount" method="POST">
        <h3>User Information</h3>

        <table>
            <tr>
                <td>User ID:</td>
                <td>
                    <input type="text" name="username" id="usernameInput" required/>
                    <span id="feedback"></span>
                </td>
            </tr>
            <tr>
                <td>New password:</td>
                <td>
                    <input type="text" name="password" id="passwordInput" required/>
                </td>
            </tr>
            <tr>
                <td>Repeat password:</td>
                <td>
                    <input type="text" name="repeatedPassword" required/>
                </td>
            </tr>
            <tr>
                <td>Email:</td>
                <td>
                    <input type="text" id="emailInput" name="email" size="40" value="${sessionScope.loginAccount.email}" required/>
                </td>
            </tr>
            <tr>
                <td>Verification code:</td>
                <td>
                    <input type="text" name="verificationCode" size="15" placeholder="verification code" required />
                    <button type="button" id="sendCodeButton" onclick="sendVerificationCode()">Send VerificationCode</button>
                </td>
            </tr>
        </table>

        <%@ include file="accountInfo.jsp"%>

        <input type="submit" value="Save Account Information" />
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