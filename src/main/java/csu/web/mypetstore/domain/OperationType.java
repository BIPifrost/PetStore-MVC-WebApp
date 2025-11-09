package csu.web.mypetstore.domain;

public enum OperationType {
    LOGIN("登录"),
    BROWSE_PRODUCT("浏览商品"),
    ADD_TO_CART("添加购物车"),
    REMOVE_FROM_CART("移除购物车"),
    UPDATE_ACCOUNT("更新用户信息"),
    SEARCH_PRODUCT("搜索商品"),
    CREATE_ORDER("创建订单");

    private final String desc;

    OperationType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
