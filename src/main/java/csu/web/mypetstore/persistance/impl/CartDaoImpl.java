package csu.web.mypetstore.persistance.impl;

import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.persistance.CartDao;
import csu.web.mypetstore.persistance.CartItemDao;
import csu.web.mypetstore.persistance.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.List;

public class CartDaoImpl implements CartDao {
    private static final String GET_CART_BY_USERID = "SELECT cart_id, user_id, created_time, updated_time FROM cart WHERE user_id = ?";
    private static final String SAVE_CART = "INSERT INTO cart (user_id) VALUES (?)";
    private static final String UPDATE_CART = "UPDATE cart SET updated_time = CURRENT_TIMESTAMP WHERE cart_id = ?";

    private final CartItemDao cartItemDao = new CartItemDaoImpl();

    @Override
    public Cart getCartByUserId(String userId) {
        Cart cart = null;
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_CART_BY_USERID)) {

            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                cart = new Cart();
                cart.setCartId(rs.getInt("cart_id"));
                cart.setUserId(rs.getString("user_id"));
                cart.setCreatedTime(rs.getTimestamp("created_time"));
                cart.setUpdatedTime(rs.getTimestamp("updated_time"));

                // 加载购物项
                List<CartItem> items = cartItemDao.getCartItemsByCartId(cart.getCartId());
                for (CartItem item : items) {
                    cart.addItem(item);
                }
            }
            DBUtil.closeResultSet(rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cart;
    }

    @Override
    public void saveCart(Cart cart) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SAVE_CART, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cart.getUserId());
            ps.executeUpdate();

            // 获取自增ID
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                cart.setCartId(rs.getInt(1));
            }
            DBUtil.closeResultSet(rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateCart(Cart cart) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_CART)) {

            ps.setInt(1, cart.getCartId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}