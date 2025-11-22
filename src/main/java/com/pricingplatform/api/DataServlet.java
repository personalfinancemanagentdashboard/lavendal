package com.pricingplatform.api;

import com.google.gson.Gson;
import com.pricingplatform.dao.CustomerDAO;
import com.pricingplatform.dao.PricingRuleDAO;
import com.pricingplatform.dao.ProductDAO;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

public class DataServlet extends HttpServlet {
    private final ProductDAO productDAO;
    private final CustomerDAO customerDAO;
    private final PricingRuleDAO ruleDAO;
    private final Gson gson;

    public DataServlet() {
        this.productDAO = new ProductDAO();
        this.customerDAO = new CustomerDAO();
        this.ruleDAO = new PricingRuleDAO();
        this.gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        
        PrintWriter out = resp.getWriter();
        String path = req.getPathInfo();

        try {
            if (path == null || path.equals("/")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println("{\"error\": \"Please specify /products, /customers, or /rules\"}");
                return;
            }

            switch (path) {
                case "/products":
                    out.println(gson.toJson(productDAO.getAll()));
                    break;
                case "/customers":
                    out.println(gson.toJson(customerDAO.getAll()));
                    break;
                case "/rules":
                    out.println(gson.toJson(ruleDAO.getAll()));
                    break;
                default:
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println("{\"error\": \"Endpoint not found\"}");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"error\": \"" + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }
}
