package csu.web.mypetstore.web.servlet.cart;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.CartItemDao;
import csu.web.mypetstore.persistance.impl.CartDaoImpl;
import csu.web.mypetstore.persistance.impl.CartItemDaoImpl;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;

/**
 * 处理购物车数量实时更新的AJAX请求
 */
@WebServlet("/cart/updateQuantity") // 与前端AJAX的URL一致
public class UpdateCartQuantityServlet extends HttpServlet {
    // 新增：注入数据库操作DAO（和UpdateCartServlet保持一致）
    private final CartItemDao cartItemDao = new CartItemDaoImpl();
    private final CartDao cartDao = new CartDaoImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 1. 设置响应格式：JSON + 中文编码
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            // 2. 获取请求参数
            String itemId = req.getParameter("itemId");
            int newQuantity = Integer.parseInt(req.getParameter("newQuantity"));

            // 3. 从Session获取购物车和登录账号（必须，同步数据库需要用户ID）
            HttpSession session = req.getSession();
            Account account = (Account) session.getAttribute("loginAccount");
            if (account == null) {
                out.write("{\"error\":\"未登录\"}");
                return;
            }

            Cart cart = (Cart) session.getAttribute("cart");
            // 兜底：若Session中无Cart，从数据库重新获取
            if (cart == null || cart.isEmpty()) {
                cart = cartDao.getCartByUserId(account.getUsername());
                if (cart == null) {
                    out.write("{\"error\":\"购物车为空\"}");
                    return;
                }
            }

            // 4. 校验商品是否存在
            CartItem cartItem = cart.getItemById(itemId);
            if (cartItem == null) {
                out.write("{\"error\":\"商品不存在\"}");
                return;
            }

            // 5. 更新购物车项（内存+数据库双向同步）
            if (newQuantity < 1) {
                // 数量<1则删除商品
                cart.removeItemById(cartItem.toString()); // 内存删除
                cartItemDao.deleteCartItem(cartItem.getCartItemId()); // 数据库删除
            } else {
                // 数量≥1则更新
                cartItem.setQuantity(newQuantity); // 内存更新（自动计算小计）
                cartItemDao.updateCartItem(cartItem); // 数据库更新
            }

            // 6. 同步更新整个购物车（数据库+Session）
            cartDao.updateCart(cart); // 数据库更新
            session.setAttribute("cart", cart); // 强制刷新Session中的Cart

            // 7. 重新计算总计
            BigDecimal total = cart.getSubTotal();

            // 8. 返回JSON数据
            out.write(String.format(
                    "{\"subtotal\":\"%s\", \"total\":\"%s\"}",
                    cartItem.getTotal().setScale(2, BigDecimal.ROUND_HALF_UP).toString(),
                    total.setScale(2, BigDecimal.ROUND_HALF_UP).toString()
            ));

        } catch (NumberFormatException e) {
            out.write("{\"error\":\"数量格式错误\"}");
        } catch (Exception e) {
            e.printStackTrace();
            out.write("{\"error\":\"服务器内部错误\"}");
        } finally {
            out.close();
        }
    }
}