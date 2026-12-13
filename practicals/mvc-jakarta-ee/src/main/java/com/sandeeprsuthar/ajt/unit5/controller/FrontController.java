package com.sandeeprsuthar.ajt.unit5.controller;

import com.sandeeprsuthar.ajt.unit5.dao.ProductDAO;
import com.sandeeprsuthar.ajt.unit5.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * P05 - Front Controller + Command pattern: a mini Spring MVC.
 *
 * ONE servlet receives every request under /app/*. It looks up an Action (Command)
 * for the path, runs it, and the action returns a logical view name. A tiny
 * "view resolver" turns "products" into /WEB-INF/views/p05-products.jsp.
 *
 *   /app/home            -> HomeAction
 *   /app/products        -> ProductListAction       (?category=Books)
 *   /app/product?id=3    -> ProductDetailAction
 *   /app/anything-else   -> 404 view
 *
 * Adding a page = adding one Action class + one line in the map.
 * Spring's DispatcherServlet, @Controller and ViewResolver follow this exact design.
 *
 * @author sandeeprsuthar
 */
@WebServlet("/app/*")
public class FrontController extends HttpServlet {

    /** The Command interface. */
    @FunctionalInterface
    public interface Action {
        String execute(HttpServletRequest req, HttpServletResponse resp) throws Exception;
    }

    private final Map<String, Action> actions = new HashMap<>();
    private final ProductDAO productDao = new ProductDAO();

    @Override
    public void init() {
        actions.put("/home", (req, resp) -> {
            req.setAttribute("message", "Welcome to ShopKart - served by FrontController + HomeAction");
            return "home";
        });

        actions.put("/products", (req, resp) -> {
            String cat = req.getParameter("category");
            req.setAttribute("products", productDao.findAll(cat));
            req.setAttribute("categories", productDao.categories());
            return "products";
        });

        actions.put("/product", (req, resp) -> {
            Product p = productDao.findById(Integer.parseInt(req.getParameter("id")));
            if (p == null) { resp.setStatus(HttpServletResponse.SC_NOT_FOUND); return "notfound"; }
            req.setAttribute("product", p);
            return "product";
        });
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo() == null ? "/home" : req.getPathInfo();      // e.g. "/products"
        Action action = actions.get(path);

        String view;
        long start = System.nanoTime();
        try {
            if (action == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                req.setAttribute("missingPath", path);
                view = "notfound";
            } else {
                view = action.execute(req, resp);
            }
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("missingPath", path + " (bad id)");
            view = "notfound";
        } catch (Exception e) {
            throw new ServletException(e);
        }
        req.setAttribute("dispatchInfo", String.format("path=%s, action=%s, view=%s, %.1f ms", path,
                action == null ? "none" : "found", view, (System.nanoTime() - start) / 1e6));

        // View resolver: logical name -> physical JSP
        req.getRequestDispatcher("/WEB-INF/views/p05-" + view + ".jsp").forward(req, resp);
    }
}
