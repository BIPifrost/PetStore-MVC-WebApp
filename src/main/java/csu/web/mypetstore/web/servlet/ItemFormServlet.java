package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.*;
import csu.web.mypetstore.persistance.impl.UserOperationLogDaoImpl;
import csu.web.mypetstore.service.CatalogService;
import csu.web.mypetstore.util.LogUtils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class ItemFormServlet extends HttpServlet {
    private CatalogService catalogService;

    private static final String ITEM_FORM = "/WEB-INF/jsp/catalog/item.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String itemId = req.getParameter("itemId");
        catalogService = new CatalogService();
        Item item = catalogService.getItem(itemId);
        Product product = item.getProduct();

        HttpSession session = req.getSession();
        session.setAttribute("product", product);
        session.setAttribute("item", item);

        // 用户查看商品详情时
        Account account = (Account) session.getAttribute("loginAccount");
        if (account != null) {
            LogUtils.recordLog(
                    account.getUsername(),
                    OperationType.BROWSE_PRODUCT,
                    itemId,
                    "浏览商品: " + item.getProduct().getName() + "（ID:" + itemId + "）"
            );
        }

        req.getRequestDispatcher(ITEM_FORM).forward(req, resp);

    }
}
