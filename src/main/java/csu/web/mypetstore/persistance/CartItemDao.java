package csu.web.mypetstore.persistance;


import csu.web.mypetstore.domain.CartItem;
import java.util.List;

public interface CartItemDao {
    // 根据购物车ID查询购物项
    List<CartItem> getCartItemsByCartId(int cartId);

    // 新增购物项
    void saveCartItem(CartItem cartItem);

    // 更新购物项（主要更新数量）
    void updateCartItem(CartItem cartItem);

    // 删除购物项
    void deleteCartItem(int cartItemId);

    // 批量删除购物项
    void deleteCartItemsByCartId(int cartId);
}
