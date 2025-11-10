package csu.web.mypetstore.persistance;



import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class MailUtil {
    // 【重要：请替换为您的实际配置】
    // 注意：这里的密码必须是“授权码” (Authorization Code)，而不是您的登录密码
    private static final String HOST = "smtp.qq.com";
    private static final String SENDER_EMAIL = "1750695426@qq.com";
    private static final String SENDER_PASSWORD = "dvqwkyypjylccafd";

    // 生成随机 6 位数字验证码
    public static String generateCode() {
        return String.valueOf((int)((Math.random() * 9 + 1) * 100000));
    }

    // 发送邮件的核心方法
    public static boolean sendVerificationCode(String recipientEmail, String code) {
        Properties props = new Properties();
        props.put("mail.smtp.host", HOST);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipientEmail));
            message.setSubject("您的注册验证码");
            message.setContent("您好，您的注册验证码是：<b>" + code + "</b>，请在5分钟内使用。", "text/html;charset=UTF-8");

            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            System.err.println("邮件发送发生错误：");
            e.printStackTrace(); // 确保这行能将完整的错误堆栈打印到控制台
            return false;
        }
    }
}
