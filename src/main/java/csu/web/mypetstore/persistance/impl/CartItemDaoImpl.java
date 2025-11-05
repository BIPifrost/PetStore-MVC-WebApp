package csu.web.mypetstore.persistance.impl;

import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.persistance.CartItemDao;
import csu.web.mypetstore.persistance.DBUtil;
import csu.web.mypetstore.persistance.ItemDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CartItemDaoImpl implements CartItemDao {
    private static final String GET_ITEMS_BY_CARTID = "SELECT cart_item_id, cart_id, item_id, quantity, created_time, updated_time FROM cart_item WHERE cart_id = ?";
    private static final String SAVE_CART_ITEM = "INSERT INTO cart_item (cart_id, item_id, quantity) VALUES (?, ?, ?)";
    private static final String UPDATE_CART_ITEM = "UPDATE cart_item SET quantity = ?, updated_time = CURRENT_TIMESTAMP WHERE cart_item_id = ?";
    private static final String DELETE_CART_ITEM = "DELETE FROM cart_item WHERE cart_item_id = ?";
    private static final String DELETE_ITEMS_BY_CARTID = "DELETE FROM cart_item WHERE cart_id = ?";

    private final ItemDao itemDao = new ItemDaoImpl();

    @Override
    public List<CartItem> getCartItemsByCartId(int cartId) {
        List<CartItem> items = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(GET_ITEMS_BY_CARTID)) {

            ps.setInt(1, cartId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                CartItem cartItem = new CartItem();
                cartItem.setCartItemId(rs.getInt("cart_item_id"));
                cartItem.setCartId(rs.getInt("cart_id"));
                cartItem.setQuantity(rs.getInt("quantity"));
                cartItem.setCreatedTime(rs.getTimestamp("created_time"));
                cartItem.setUpdatedTime(rs.getTimestamp("updated_time"));

                // 加载关联的商品信息
                Item item = itemDao.getItem(rs.getString("item_id"));
                cartItem.setItem(item);
                cartItem.setInStock(item.getQuantity() > 0); // 设置库存状态

                items.add(cartItem);
            }
            DBUtil.closeResultSet(rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return items;
    }

    @Override
    public void saveCartItem(CartItem cartItem) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SAVE_CART_ITEM, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, cartItem.getCartId());
            ps.setString(2, cartItem.getItem().getItemId());
            ps.setInt(3, cartItem.getQuantity());
            ps.executeUpdate();

            // 获取自增ID
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                cartItem.setCartItemId(rs.getInt(1));
            }
            DBUtil.closeResultSet(rs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void updateCartItem(CartItem cartItem) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_CART_ITEM)) {

            ps.setInt(1, cartItem.getQuantity());
            ps.setInt(2, cartItem.getCartItemId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteCartItem(int cartItemId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_CART_ITEM)) {

            ps.setInt(1, cartItemId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteCartItemsByCartId(int cartId) {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE_ITEMS_BY_CARTID)) {

            ps.setInt(1, cartId);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}