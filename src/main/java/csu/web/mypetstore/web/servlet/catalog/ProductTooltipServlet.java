package csu.web.mypetstore.web.servlet.catalog;

import com.google.gson.Gson;
import csu.web.mypetstore.domain.Item;     // 引入 Item
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;                 // 引入 HashMap
import java.util.List;                    // 引入 List
import java.util.Map;                     // 引入 Map

@WebServlet("/productTooltip")
public class ProductTooltipServlet extends HttpServlet {

    private CatalogService catalogService;

    @Override
    public void init() throws ServletException {
        catalogService = new CatalogService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        String productId = request.getParameter("productId");
        PrintWriter out = response.getWriter();

        if (productId != null && !productId.trim().isEmpty()) {

            Product product = catalogService.getProduct(productId);

            List<Item> itemList = catalogService.getItemListByProduct(productId);

            if (product != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("productId", product.getProductId());
                data.put("name", product.getName());
                data.put("description", product.getDescription());
                data.put("categoryId", product.getCategoryId());

                if (itemList != null && !itemList.isEmpty()) {
                    data.put("listPrice", itemList.get(0).getListPrice());
                } else {
                    data.put("listPrice", "暂无报价");
                }
                Gson gson = new Gson();
                out.write(gson.toJson(data));
            } else {
                out.write("{}");
            }
        }
        out.close();
    }
}
