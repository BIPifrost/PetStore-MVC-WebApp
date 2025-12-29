package csu.web.mypetstore.web.servlet.catalog;

import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.CatalogService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class CategoryAjaxServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String categoryId = req.getParameter("categoryId");

        CatalogService catalogService = new CatalogService();
        List<Product> productList = catalogService.getProductListByCategory(categoryId);
        StringBuilder json = new StringBuilder();
        json.append("[");

        if (productList != null && productList.size() > 0) {
            for (int i = 0; i < productList.size(); i++) {
                Product p = productList.get(i);
                json.append("{");
                json.append("\"id\":\"").append(p.getProductId()).append("\",");
                json.append("\"name\":\"").append(p.getName()).append("\",");
                json.append("\"description\":\"").append(handleSpecialChars(p.getDescription())).append("\"");
                json.append("}");

                if (i < productList.size() - 1) {
                    json.append(",");
                }
            }
        }
        json.append("]");

        PrintWriter out = resp.getWriter();
        out.print(json.toString());
        out.flush();
        out.close();
    }

    private String handleSpecialChars(String input) {
        if (input == null) return "";
        return input.replace("\"", "\\\"").replace("\n", " ");
    }
}
