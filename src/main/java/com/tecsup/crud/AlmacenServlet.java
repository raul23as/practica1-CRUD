package com.tecsup.crud;

import java.io.*;
import java.sql.*;
import java.util.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/almacen")
public class AlmacenServlet extends HttpServlet {
    private static final String URL = "jdbc:mysql://localhost:3306/almacen";
    private static final String USER = "root";
    private static final String PASS = "";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String tabla = request.getParameter("tabla");

        if (tabla == null) {
            request.getRequestDispatcher("index.jsp").forward(request, response);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            if ("categorias".equals(tabla)) {
                if ("listar".equals(action)) {
                    listarCategorias(request, response, conn);
                } else if ("nuevo".equals(action)) {
                    formularioCategoria(request, response, conn, "nuevo", null);
                } else if ("editar".equals(action)) {
                    String id = request.getParameter("id");
                    formularioCategoria(request, response, conn, "editar", id);
                } else if ("eliminar".equals(action)) {
                    eliminarCategoria(request, response, conn);
                }
            } else if ("productos".equals(tabla)) {
                if ("listar".equals(action)) {
                    listarProductos(request, response, conn);
                } else if ("nuevo".equals(action)) {
                    formularioProducto(request, response, conn, "nuevo", null);
                } else if ("editar".equals(action)) {
                    String id = request.getParameter("id");
                    formularioProducto(request, response, conn, "editar", id);
                } else if ("eliminar".equals(action)) {
                    eliminarProducto(request, response, conn);
                }
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String tabla = request.getParameter("tabla");
        String action = request.getParameter("accion");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);

            if ("categorias".equals(tabla)) {
                if ("insertar".equals(action)) {
                    insertarCategoria(request, response, conn);
                } else if ("actualizar".equals(action)) {
                    actualizarCategoria(request, response, conn);
                }
            } else if ("productos".equals(tabla)) {
                if ("insertar".equals(action)) {
                    insertarProducto(request, response, conn);
                } else if ("actualizar".equals(action)) {
                    actualizarProducto(request, response, conn);
                }
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
            request.getRequestDispatcher("index.jsp").forward(request, response);
        }
    }

    // Métodos para Categorías
    private void listarCategorias(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM categorias");

            // Convert ResultSet to List
            List<Map<String, Object>> categoriasList = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> categoria = new HashMap<>();
                categoria.put("id", rs.getInt("id"));
                categoria.put("nombre", rs.getString("nombre"));
                categoria.put("descripcion", rs.getString("descripcion"));
                categoriasList.add(categoria);
            }

            request.setAttribute("categorias", categoriasList);
            request.getRequestDispatcher("index.jsp?tabla=categorias&action=listar").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void formularioCategoria(HttpServletRequest request, HttpServletResponse response,
                                     Connection conn, String tipo, String id) throws ServletException, IOException {
        try {
            if ("editar".equals(tipo) && id != null) {
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM categorias WHERE id = ?");
                stmt.setInt(1, Integer.parseInt(id));
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Map<String, Object> categoria = new HashMap<>();
                    categoria.put("id", rs.getInt("id"));
                    categoria.put("nombre", rs.getString("nombre"));
                    categoria.put("descripcion", rs.getString("descripcion"));
                    request.setAttribute("categoria", categoria);
                }
            }
            request.setAttribute("tipo", tipo);
            request.getRequestDispatcher("index.jsp?tabla=categorias&action=form").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void insertarCategoria(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            String nombre = request.getParameter("nombre");
            String descripcion = request.getParameter("descripcion");

            PreparedStatement stmt = conn.prepareStatement("INSERT INTO categorias (nombre, descripcion) VALUES (?, ?)");
            stmt.setString(1, nombre);
            stmt.setString(2, descripcion);
            stmt.executeUpdate();

            response.sendRedirect("almacen?tabla=categorias&action=listar");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void actualizarCategoria(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            String nombre = request.getParameter("nombre");
            String descripcion = request.getParameter("descripcion");

            PreparedStatement stmt = conn.prepareStatement("UPDATE categorias SET nombre = ?, descripcion = ? WHERE id = ?");
            stmt.setString(1, nombre);
            stmt.setString(2, descripcion);
            stmt.setInt(3, Integer.parseInt(id));
            stmt.executeUpdate();

            response.sendRedirect("almacen?tabla=categorias&action=listar");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void eliminarCategoria(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");

            PreparedStatement stmt = conn.prepareStatement("DELETE FROM categorias WHERE id = ?");
            stmt.setInt(1, Integer.parseInt(id));
            stmt.executeUpdate();

            response.sendRedirect("almacen?tabla=categorias&action=listar");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // Métodos para Productos
    private void listarProductos(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT p.*, c.nombre as categoria_nombre FROM productos p LEFT JOIN categorias c ON p.categoria_id = c.id");

            // Convert ResultSet to List
            List<Map<String, Object>> productosList = new ArrayList<>();
            while (rs.next()) {
                Map<String, Object> producto = new HashMap<>();
                producto.put("id", rs.getInt("id"));
                producto.put("nombre", rs.getString("nombre"));
                producto.put("descripcion", rs.getString("descripcion"));
                producto.put("precio", rs.getBigDecimal("precio"));
                producto.put("stock", rs.getInt("stock"));
                producto.put("categoria_nombre", rs.getString("categoria_nombre"));
                productosList.add(producto);
            }

            request.setAttribute("productos", productosList);
            request.getRequestDispatcher("index.jsp?tabla=productos&action=listar").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void formularioProducto(HttpServletRequest request, HttpServletResponse response,
                                    Connection conn, String tipo, String id) throws ServletException, IOException {
        try {
            // Obtener categorías para el select
            Statement stmtCategorias = conn.createStatement();
            ResultSet categorias = stmtCategorias.executeQuery("SELECT * FROM categorias");

            // Convert categorias ResultSet to List
            List<Map<String, Object>> categoriasList = new ArrayList<>();
            while (categorias.next()) {
                Map<String, Object> categoria = new HashMap<>();
                categoria.put("id", categorias.getInt("id"));
                categoria.put("nombre", categorias.getString("nombre"));
                categoriasList.add(categoria);
            }
            request.setAttribute("categorias", categoriasList);

            if ("editar".equals(tipo) && id != null) {
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM productos WHERE id = ?");
                stmt.setInt(1, Integer.parseInt(id));
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    Map<String, Object> producto = new HashMap<>();
                    producto.put("id", rs.getInt("id"));
                    producto.put("nombre", rs.getString("nombre"));
                    producto.put("descripcion", rs.getString("descripcion"));
                    producto.put("precio", rs.getBigDecimal("precio"));
                    producto.put("stock", rs.getInt("stock"));
                    producto.put("categoria_id", rs.getInt("categoria_id"));
                    request.setAttribute("producto", producto);
                }
            }
            request.setAttribute("tipo", tipo);
            request.getRequestDispatcher("index.jsp?tabla=productos&action=form").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void insertarProducto(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            String nombre = request.getParameter("nombre");
            String descripcion = request.getParameter("descripcion");
            String precio = request.getParameter("precio");
            String stock = request.getParameter("stock");
            String categoria_id = request.getParameter("categoria_id");

            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO productos (nombre, descripcion, precio, stock, categoria_id) VALUES (?, ?, ?, ?, ?)");
            stmt.setString(1, nombre);
            stmt.setString(2, descripcion);
            stmt.setBigDecimal(3, new java.math.BigDecimal(precio));
            stmt.setInt(4, Integer.parseInt(stock));
            if (categoria_id != null && !categoria_id.isEmpty()) {
                stmt.setInt(5, Integer.parseInt(categoria_id));
            } else {
                stmt.setNull(5, java.sql.Types.INTEGER);
            }
            stmt.executeUpdate();

            response.sendRedirect("almacen?tabla=productos&action=listar");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void actualizarProducto(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            String nombre = request.getParameter("nombre");
            String descripcion = request.getParameter("descripcion");
            String precio = request.getParameter("precio");
            String stock = request.getParameter("stock");
            String categoria_id = request.getParameter("categoria_id");

            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE productos SET nombre = ?, descripcion = ?, precio = ?, stock = ?, categoria_id = ? WHERE id = ?");
            stmt.setString(1, nombre);
            stmt.setString(2, descripcion);
            stmt.setBigDecimal(3, new java.math.BigDecimal(precio));
            stmt.setInt(4, Integer.parseInt(stock));
            if (categoria_id != null && !categoria_id.isEmpty()) {
                stmt.setInt(5, Integer.parseInt(categoria_id));
            } else {
                stmt.setNull(5, java.sql.Types.INTEGER);
            }
            stmt.setInt(6, Integer.parseInt(id));
            stmt.executeUpdate();

            response.sendRedirect("almacen?tabla=productos&action=listar");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void eliminarProducto(HttpServletRequest request, HttpServletResponse response, Connection conn)
            throws ServletException, IOException {
        try {
            String id = request.getParameter("id");

            PreparedStatement stmt = conn.prepareStatement("DELETE FROM productos WHERE id = ?");
            stmt.setInt(1, Integer.parseInt(id));
            stmt.executeUpdate();

            response.sendRedirect("almacen?tabla=productos&action=listar");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}