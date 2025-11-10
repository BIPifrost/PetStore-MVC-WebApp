package csu.web.mypetstore.web.servlet;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;

@WebServlet("/captchaImage")
public class CaptchaServlet extends HttpServlet {

    private static final int WIDTH = 120;  // 适当加宽，避免字符重叠
    private static final int HEIGHT = 40; // 适当加高，容纳扭曲
    private static final int CODE_COUNT = 4; // 保持4位不变
    private static final String CHAR_SET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"; // 仅数字（如需字母可保留原字符集）

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        Random random = new Random();

        // 1. 绘制复杂背景（渐变+噪点）
        // 1.1 渐变背景
        GradientPaint gradient = new GradientPaint(
                0, 0,
                new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256)),
                WIDTH, HEIGHT,
                new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256))
        );
        g.setPaint(gradient);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // 1.2 背景噪点（随机点）
        for (int i = 0; i < 100; i++) { // 100个噪点
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.fillRect(
                    random.nextInt(WIDTH),
                    random.nextInt(HEIGHT),
                    1, 1
            );
        }

        // 2. 绘制干扰线（曲线+交叉线）
        // 2.1 曲线干扰
        for (int i = 0; i < 3; i++) { // 3条曲线
            g.setColor(new Color(random.nextInt(150) + 50, random.nextInt(150) + 50, random.nextInt(150) + 50));
            g.setStroke(new BasicStroke(2.0f)); // 线粗2px
            int x1 = random.nextInt(WIDTH / 2);
            int y1 = random.nextInt(HEIGHT);
            int x2 = WIDTH - random.nextInt(WIDTH / 2);
            int y2 = random.nextInt(HEIGHT);
            int ctrlX = random.nextInt(WIDTH);
            int ctrlY = random.nextInt(HEIGHT);
            g.drawArc(x1, y1, x2, y2, ctrlX, ctrlY); // 弧线干扰
        }

        // 2.2 交叉直线干扰
        for (int i = 0; i < 5; i++) { // 5条直线
            g.setColor(new Color(random.nextInt(100), random.nextInt(100), random.nextInt(100)));
            g.drawLine(
                    random.nextInt(WIDTH),
                    random.nextInt(HEIGHT),
                    random.nextInt(WIDTH),
                    random.nextInt(HEIGHT)
            );
        }

        // 3. 生成并绘制扭曲的4位字符
        StringBuilder captchaCode = new StringBuilder();
        g.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 28)); // 加粗斜体，字体稍大

        for (int i = 0; i < CODE_COUNT; i++) {
            // 3.1 随机字符
            String code = String.valueOf(CHAR_SET.charAt(random.nextInt(CHAR_SET.length())));
            captchaCode.append(code);

            // 3.2 字符颜色（深色，与背景区分）
            g.setColor(new Color(random.nextInt(80), random.nextInt(80), random.nextInt(80)));

            // 3.3 字符扭曲（旋转+缩放）
            AffineTransform transform = new AffineTransform();
            // 旋转角度：-30°到30°之间
            transform.rotate(Math.toRadians(random.nextInt(60) - 30), 15 + i * 25, 25);
            // 缩放：0.8到1.2倍之间
            transform.scale(0.8 + random.nextDouble() * 0.4, 0.8 + random.nextDouble() * 0.4);
            g.setTransform(transform);

            // 3.4 绘制字符（位置微调，避免重叠）
            g.drawString(code, 15 + i * 25, 30 + random.nextInt(5) - 2); // 上下随机偏移

            // 重置变换，避免影响后续绘制
            g.setTransform(new AffineTransform());
        }

        // 4. 保存验证码到Session
        HttpSession session = req.getSession();
        session.setAttribute("captcha_code", captchaCode.toString());

        // 5. 输出图片
        resp.setContentType("image/jpeg");
        ImageIO.write(image, "jpeg", resp.getOutputStream());
        g.dispose(); // 释放资源
    }
}
