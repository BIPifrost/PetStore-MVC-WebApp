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

    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_COUNT = 4;
    private static final String CHAR_SET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        Random random = new Random();


        GradientPaint gradient = new GradientPaint(
                0, 0,
                new Color(random.nextInt(100)+156, random.nextInt(100)+156, random.nextInt(100)+156),
                WIDTH, HEIGHT,
                new Color(random.nextInt(100)+156, random.nextInt(100)+156, random.nextInt(100)+156)
        );
        g.setPaint(gradient);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        for (int i = 0; i < 20; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.fillRect(
                    random.nextInt(WIDTH),
                    random.nextInt(HEIGHT),
                    1, 1
            );
        }


        for (int i = 0; i < 3; i++) {
            g.setColor(new Color(random.nextInt(100) + 100, random.nextInt(100) + 100, random.nextInt(100) + 100));
            g.setStroke(new BasicStroke(2.0f));
            int x1 = random.nextInt(WIDTH / 2);
            int y1 = random.nextInt(HEIGHT);
            int x2 = WIDTH - random.nextInt(WIDTH / 2);
            int y2 = random.nextInt(HEIGHT);
            int ctrlX = random.nextInt(WIDTH);
            int ctrlY = random.nextInt(HEIGHT);
            g.drawArc(x1, y1, x2, y2, ctrlX, ctrlY);
        }

        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(100), random.nextInt(100), random.nextInt(100)));
            g.drawLine(
                    random.nextInt(WIDTH),
                    random.nextInt(HEIGHT),
                    random.nextInt(WIDTH),
                    random.nextInt(HEIGHT)
            );
        }

        StringBuilder captchaCode = new StringBuilder();
        g.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 28)); // 加粗斜体，字体稍大

        for (int i = 0; i < CODE_COUNT; i++) {

            String code = String.valueOf(CHAR_SET.charAt(random.nextInt(CHAR_SET.length())));
            captchaCode.append(code);

            g.setColor(new Color(random.nextInt(80), random.nextInt(80), random.nextInt(80)));

            AffineTransform transform = new AffineTransform();

            transform.rotate(Math.toRadians(random.nextInt(30) - 15), 15 + i * 25, 25);

            transform.scale(0.95 + random.nextDouble() * 0.1, 0.95 + random.nextDouble() * 0.1);
            g.setTransform(transform);

            g.drawString(code, 15 + i * 25, 30 ); // 上下随机偏移

            g.setTransform(new AffineTransform());
        }

        HttpSession session = req.getSession();
        session.setAttribute("captcha_code", captchaCode.toString());

        resp.setContentType("image/jpeg");
        ImageIO.write(image, "jpeg", resp.getOutputStream());
        g.dispose();
    }
}
