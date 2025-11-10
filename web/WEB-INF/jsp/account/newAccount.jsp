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
                    <input type="text" name="username" />
                </td>
            </tr>
            <tr>
                <td>New password:</td>
                <td>
                    <input type="text" name="password" />
                </td>
            </tr>
            <tr>
                <td>Repeat password:</td>
                <td>
                    <input type="text" name="repeatedPassword" />
                </td>
            </tr>
        </table>

        <%@ include file="accountInfo.jsp"%>

        <table>
            <tr>
                <td>Vertification Code:</td>
                <td><input type="text" name="verificationCode" size="6" placeholder="Input the Vertification Code" required /></td>
            </tr>
        </table>
        <input type="submit" value="Save Account Information" />
    </form>
</div>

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
            alert("input the email");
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