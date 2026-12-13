package com.sandeeprsuthar.ajt.unit6.servlet;

import com.sandeeprsuthar.ajt.unit6.dao.ShopDAO;
import com.sandeeprsuthar.ajt.unit6.util.Html;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * S16 - Real world: college store shopping cart.
 *
 *   /s16/shop       products (MySQL) + the cart, which lives in the HttpSession as Map<productId, qty>
 *   POST /s16/cart  add / update / remove / clear (anyone, even before login)
 *   /s16/checkout   login required (filter); one database TRANSACTION reduces stock and saves the order
 *   /s16/orders     the user's order history
 *
 * @author sandeeprsuthar
 */
@WebServlet({"/s16/shop", "/s16/cart", "/s16/checkout", "/s16/orders"})
public class S16CartServlet extends HttpServlet {

    private final ShopDAO dao = new ShopDAO();

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> cart(HttpSession s) {
        Map<Integer, Integer> cart = (Map<Integer, Integer>) s.getAttribute("cart");
        if (cart == null) { cart = new LinkedHashMap<>(); s.setAttribute("cart", cart); }
        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if (req.getServletPath().equals("/s16/orders")) { orders(req, resp); return; }
            if (req.getServletPath().equals("/s16/checkout")) { resp.sendRedirect(req.getContextPath() + "/s16/shop"); return; }
            shop(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Database error - did you run setup.sql?", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Map<Integer, Integer> cart = cart(session);
        String back = req.getContextPath() + "/s16/shop";
        try {
            if (req.getServletPath().equals("/s16/checkout")) {
                if (cart.isEmpty()) { Html.flash(req, "Your cart is empty", "err"); resp.sendRedirect(back); return; }
                try {
                    int id = dao.placeOrder((String) session.getAttribute("enrollment"), cart);
                    cart.clear();
                    Html.flash(req, "Order #" + id + " placed. Stock updated in one transaction.", "ok");
                    resp.sendRedirect(req.getContextPath() + "/s16/orders");
                } catch (SQLException e) {
                    Html.flash(req, "Order failed and was rolled back: " + e.getMessage(), "err");
                    resp.sendRedirect(back);
                }
                return;
            }

            String action = req.getParameter("action");
            int id = req.getParameter("id") == null ? 0 : Integer.parseInt(req.getParameter("id"));
            Map<String, Object> p = dao.products().get(id);
            switch (action == null ? "" : action) {
                case "add":
                    if (p == null) break;
                    int newQty = cart.getOrDefault(id, 0) + 1;
                    if (newQty > (Integer) p.get("stock")) Html.flash(req, "Only " + p.get("stock") + " " + p.get("name") + " in stock", "err");
                    else { cart.put(id, newQty); Html.flash(req, "Added " + p.get("name"), "ok"); }
                    break;
                case "update":
                    int q = Integer.parseInt(req.getParameter("qty"));
                    if (q <= 0) cart.remove(id);
                    else if (p != null && q <= (Integer) p.get("stock")) cart.put(id, q);
                    else Html.flash(req, "Quantity not available", "err");
                    break;
                case "remove": cart.remove(id); break;
                case "clear": cart.clear(); break;
                default: break;
            }
            session.setAttribute("cart", cart);
            resp.sendRedirect(back);
        } catch (SQLException e) {
            throw new ServletException(e);
        } catch (NumberFormatException e) {
            resp.sendError(400, "Invalid product or quantity");
        }
    }

    private void shop(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        String ctx = req.getContextPath();
        Map<Integer, Map<String, Object>> products = dao.products();
        Map<Integer, Integer> cart = cart(req.getSession());

        StringBuilder list = new StringBuilder();
        for (Map<String, Object> p : products.values()) {
            int stock = (Integer) p.get("stock");
            list.append(Html.rowRaw(Html.esc(p.get("name")), String.format("Rs. %.2f", (Double) p.get("price")),
                    stock == 0 ? "<span class='badge CRITICAL'>Out of stock</span>" : String.valueOf(stock),
                    stock == 0 ? "" : "<form method='post' action='" + ctx + "/s16/cart'><input type='hidden' name='action' value='add'>"
                            + "<input type='hidden' name='id' value='" + p.get("id") + "'><button class='btn small'>Add to cart</button></form>"));
        }

        StringBuilder rows = new StringBuilder();
        double total = 0;
        for (Map.Entry<Integer, Integer> e : cart.entrySet()) {
            Map<String, Object> p = products.get(e.getKey());
            if (p == null) continue;
            double line = (Double) p.get("price") * e.getValue();
            total += line;
            rows.append(Html.rowRaw(Html.esc(p.get("name")),
                    "<form method='post' action='" + ctx + "/s16/cart' style='display:flex;gap:6px'><input type='hidden' name='action' value='update'>"
                            + "<input type='hidden' name='id' value='" + e.getKey() + "'><input name='qty' type='number' min='0' value='" + e.getValue()
                            + "' style='width:70px'><button class='btn small'>Update</button></form>",
                    String.format("Rs. %.2f", line),
                    "<form method='post' action='" + ctx + "/s16/cart'><input type='hidden' name='action' value='remove'><input type='hidden' name='id' value='"
                            + e.getKey() + "'><button class='btn small danger'>Remove</button></form>"));
        }
        double gst = total * 0.18;
        String cartHtml = cart.isEmpty() ? "<p>Your cart is empty.</p>"
                : "<table><tr><th>Item</th><th>Qty</th><th>Amount</th><th></th></tr>" + rows
                + String.format("<tr><td colspan='2'>Subtotal</td><td>Rs. %.2f</td><td></td></tr><tr><td colspan='2'>GST 18%%</td><td>Rs. %.2f</td><td></td></tr>"
                        + "<tr><th colspan='2'>Total</th><th>Rs. %.2f</th><th></th></tr>", total, gst, total + gst) + "</table>"
                + "<form method='post' action='" + ctx + "/s16/checkout' style='display:inline'><button>Checkout (login required)</button></form> "
                + "<form method='post' action='" + ctx + "/s16/cart' style='display:inline'><input type='hidden' name='action' value='clear'><button class='btn secondary'>Clear cart</button></form>";

        Html.page(req, resp, "S16 Shop", "<div class='card'><h1>S16 - College store</h1><table><tr><th>Product</th><th>Price</th><th>Stock</th><th></th></tr>"
                + list + "</table></div><div class='card'><h2>My cart (stored in HttpSession)</h2>" + cartHtml
                + "<p><a href='" + ctx + "/s16/orders'>My orders</a></p></div>");
    }

    private void orders(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        StringBuilder rows = new StringBuilder();
        for (String[] o : dao.orders((String) req.getSession().getAttribute("enrollment"))) rows.append(Html.row("#" + o[0], o[1], "Rs. " + o[2], o[3]));
        Html.page(req, resp, "S16 Orders", "<div class='card'><h1>My orders</h1><table><tr><th>Order</th><th>Items</th><th>Total (before GST)</th><th>Placed</th></tr>"
                + (rows.length() == 0 ? "<tr><td colspan='4'>No orders yet</td></tr>" : rows.toString()) + "</table>"
                + "<a class='btn' href='" + req.getContextPath() + "/s16/shop'>Continue shopping</a></div>");
    }
}
