package csu.web.mypetstore.web.servlet;


import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import csu.web.mypetstore.persistance.MailUtil;

// 假设您的 web.xml 或 @WebServlet 映射路径为 /sendCode
@WebServlet("/sendCode")
public class SendCodeServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        String email = request.getParameter("email");

        if (email == null || email.isEmpty()) {
            response.getWriter().write("邮箱地址无效。");
            return;
        }

        // 1. 生成验证码
        String verificationCode = MailUtil.generateCode();

        // 2. 存入 Session 并设置状态
        HttpSession session = request.getSession();
        session.setAttribute("verification_code", verificationCode);
        session.setAttribute("email_to_verify", email);
        session.setAttribute("code_timestamp", System.currentTimeMillis()); // 记录时间戳

        // 设置 Session 不活动时间（5分钟）
        session.setMaxInactiveInterval(5 * 60);

        // 3. 发送邮件
        boolean success = MailUtil.sendVerificationCode(email, verificationCode);

        if (success) {
            response.getWriter().write("验证码已成功发送到您的邮箱，请在5分钟内完成验证。");
        } else {
            // 记录日志，但不向用户暴露敏感错误信息
            response.getWriter().write("邮件发送失败，请检查邮箱地址或服务器配置。");
        }
    }
}
