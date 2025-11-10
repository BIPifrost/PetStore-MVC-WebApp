package csu.web.mypetstore.persistance;

import csu.web.mypetstore.domain.Cart;

public interface CartDao {
    // 根据用户ID查询购物车
    Cart getCartByUserId(String userId);

    // 新增购物车
    void saveCart(Cart cart);

    // 更新购物车（主要更新时间）
    void updateCart(Cart cart);
}
