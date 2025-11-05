package csu.web.mypetstore.web.servlet;

import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.CatalogService; // 需要导入 Service 层
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession; // 需要导入 HttpSession
import java.io.IOException;
import java.util.List;

public class SearchProductServlet extends HttpServlet {

    private CatalogService catalogService;

    // 定义要转发到的搜索结果 JSP 页面路径
    private static final String SEARCH_RESULTS_JSP = "/WEB-INF/jsp/catalog/searchproduct.jsp";

    // 根据您的 JSP 表单，提交方式是 method="post"，所以使用 doPost()
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // 1. 接收用户的输入
        //    参数 "keyword" 必须与前端 <input type="text" name="keyword"> 的 name 属性一致
        String keyword = request.getParameter("keyword");

        // 2. 检查并处理输入
        if (keyword != null && !keyword.trim().isEmpty()) {

            // 实例化 Service
            catalogService = new CatalogService();

            // 调用 Service 方法执行搜索（假设该方法会执行数据库查询）
            // 注意：这里需要您的 CatalogService 中有 searchProductList 方法
            List<Product> productList = catalogService.searchProductList(keyword);

            // 3. 将结果存储到 Session
            HttpSession session = request.getSession();
            // 键名 "productList" 必须与 searchproduct.jsp 中使用的 ${sessionScope.productList} 一致
            session.setAttribute("productList", productList);
        }

        // 4. 转发到搜索结果页面
        request.getRequestDispatcher(SEARCH_RESULTS_JSP).forward(request, response);
    }
}
