package csu.web.mypetstore.web.servlet;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;

@WebServlet("/captchaImage")
public class CaptchaServlet extends HttpServlet {

    private static final int WIDTH = 100; // 图片宽度
    private static final int HEIGHT = 30; // 图片高度
    private static final int CODE_COUNT = 4; // 验证码位数

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 创建一张图片
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        Random random = new Random();

        // 设置背景色为白色
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // 绘制干扰线
        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256)));
            g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                    random.nextInt(WIDTH), random.nextInt(HEIGHT));
        }

        // 生成随机字符并绘制
        String allChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder captchaCode = new StringBuilder();
        g.setFont(new Font("Times New Roman", Font.BOLD, 22));

        for (int i = 0; i < CODE_COUNT; i++) {
            String code = String.valueOf(allChars.charAt(random.nextInt(allChars.length())));
            g.setColor(new Color(random.nextInt(100), random.nextInt(100), random.nextInt(100))); // 深色字符
            g.drawString(code, 15 + i * 20, 25);
            captchaCode.append(code);
        }

        // 将生成的验证码文本存入 Session
        HttpSession session = req.getSession();
        session.setAttribute("captcha_code", captchaCode.toString()); // 使用 "captcha_code" 作为键名

        // 将图片响应给浏览器
        resp.setContentType("image/jpeg");
        ImageIO.write(image, "jpeg", resp.getOutputStream());
    }
}
