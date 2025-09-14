<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.*" %>
<%@ page import="java.util.*" %>
<%@ page import="java.math.BigDecimal" %>
<!DOCTYPE html>
<html>
<head>
    <title>Sistema de Gestión de Almacén</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        table { border-collapse: collapse; width: 100%; margin-bottom: 20px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #f2f2f2; }
        tr:nth-child(even) { background-color: #f9f9f9; }
        .menu { margin-bottom: 20px; }
        .menu a { margin-right: 15px; text-decoration: none; color: #007bff; }
        .menu a:hover { text-decoration: underline; }
        .form-container { max-width: 500px; margin: 0 auto; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; }
        input[type="text"], input[type="number"], textarea, select {
            width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px;
        }
        .btn { padding: 8px 15px; background-color: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer; }
        .btn:hover { background-color: #0056b3; }
        .error { color: red; margin-bottom: 15px; }
    </style>
</head>
<body>
<h1>Sistema de Gestión de Almacén</h1>

<div class="menu">
    <a href="almacen?tabla=categorias&action=listar">Categorías</a>
    <a href="almacen?tabla=productos&action=listar">Productos</a>
</div>

<% String error = (String) request.getAttribute("error"); %>
<% if (error != null) { %>
<div class="error"><%= error %></div>
<% } %>

<%
    String tabla = request.getParameter("tabla");
    String action = request.getParameter("action");

    if (tabla == null) {
%>
<h2>Bienvenido al Sistema de Gestión de Almacén</h2>
<p>Seleccione una opción del menú para comenzar.</p>
<%
} else if ("categorias".equals(tabla)) {
    if ("listar".equals(action)) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> categorias = (List<Map<String, Object>>) request.getAttribute("categorias");
%>
<h2>Lista de Categorías</h2>
<a href="almacen?tabla=categorias&action=nuevo" class="btn">Nueva Categoría</a>

<% if (categorias != null && !categorias.isEmpty()) { %>
<table>
    <tr>
        <th>ID</th>
        <th>Nombre</th>
        <th>Descripción</th>
        <th>Acciones</th>
    </tr>
    <% for (Map<String, Object> categoria : categorias) { %>
    <tr>
        <td><%= categoria.get("id") %></td>
        <td><%= categoria.get("nombre") %></td>
        <td><%= categoria.get("descripcion") %></td>
        <td>
            <a href="almacen?tabla=categorias&action=editar&id=<%= categoria.get("id") %>">Editar</a> |
            <a href="almacen?tabla=categorias&action=eliminar&id=<%= categoria.get("id") %>"
               onclick="return confirm('¿Está seguro de eliminar esta categoría?')">Eliminar</a>
        </td>
    </tr>
    <% } %>
</table>
<% } else { %>
<p>No hay categorías registradas.</p>
<% } %>
<%
} else if ("form".equals(action)) {
    String tipo = (String) request.getAttribute("tipo");
    @SuppressWarnings("unchecked")
    Map<String, Object> categoria = (Map<String, Object>) request.getAttribute("categoria");
%>
<h2><%= "nuevo".equals(tipo) ? "Nueva" : "Editar" %> Categoría</h2>
<div class="form-container">
    <form action="almacen?tabla=categorias" method="post">
        <input type="hidden" name="accion" value="<%= "nuevo".equals(tipo) ? "insertar" : "actualizar" %>">
        <% if ("editar".equals(tipo)) { %>
        <input type="hidden" name="id" value="<%= categoria.get("id") %>">
        <% } %>

        <div class="form-group">
            <label for="nombre">Nombre:</label>
            <input type="text" id="nombre" name="nombre"
                   value="<%= "editar".equals(tipo) ? categoria.get("nombre") : "" %>" required>
        </div>

        <div class="form-group">
            <label for="descripcion">Descripción:</label>
            <textarea id="descripcion" name="descripcion"><%= "editar".equals(tipo) ? categoria.get("descripcion") : "" %></textarea>
        </div>

        <input type="submit" value="<%= "nuevo".equals(tipo) ? "Crear" : "Actualizar" %>" class="btn">
        <a href="almacen?tabla=categorias&action=listar" style="margin-left: 10px;">Cancelar</a>
    </form>
</div>
<%
    }
} else if ("productos".equals(tabla)) {
    if ("listar".equals(action)) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> productos = (List<Map<String, Object>>) request.getAttribute("productos");
%>
<h2>Lista de Productos</h2>
<a href="almacen?tabla=productos&action=nuevo" class="btn">Nuevo Producto</a>

<% if (productos != null && !productos.isEmpty()) { %>
<table>
    <tr>
        <th>ID</th>
        <th>Nombre</th>
        <th>Descripción</th>
        <th>Precio</th>
        <th>Stock</th>
        <th>Categoría</th>
        <th>Acciones</th>
    </tr>
    <% for (Map<String, Object> producto : productos) { %>
    <tr>
        <td><%= producto.get("id") %></td>
        <td><%= producto.get("nombre") %></td>
        <td><%= producto.get("descripcion") %></td>
        <td><%= producto.get("precio") %></td>
        <td><%= producto.get("stock") %></td>
        <td><%= producto.get("categoria_nombre") != null ? producto.get("categoria_nombre") : "Sin categoría" %></td>
        <td>
            <a href="almacen?tabla=productos&action=editar&id=<%= producto.get("id") %>">Editar</a> |
            <a href="almacen?tabla=productos&action=eliminar&id=<%= producto.get("id") %>"
               onclick="return confirm('¿Está seguro de eliminar este producto?')">Eliminar</a>
        </td>
    </tr>
    <% } %>
</table>
<% } else { %>
<p>No hay productos registrados.</p>
<% } %>
<%
} else if ("form".equals(action)) {
    String tipo = (String) request.getAttribute("tipo");
    @SuppressWarnings("unchecked")
    Map<String, Object> producto = (Map<String, Object>) request.getAttribute("producto");
    @SuppressWarnings("unchecked")
    List<Map<String, Object>> categorias = (List<Map<String, Object>>) request.getAttribute("categorias");
%>
<h2><%= "nuevo".equals(tipo) ? "Nuevo" : "Editar" %> Producto</h2>
<div class="form-container">
    <form action="almacen?tabla=productos" method="post">
        <input type="hidden" name="accion" value="<%= "nuevo".equals(tipo) ? "insertar" : "actualizar" %>">
        <% if ("editar".equals(tipo)) { %>
        <input type="hidden" name="id" value="<%= producto.get("id") %>">
        <% } %>

        <div class="form-group">
            <label for="nombre">Nombre:</label>
            <input type="text" id="nombre" name="nombre"
                   value="<%= "editar".equals(tipo) ? producto.get("nombre") : "" %>" required>
        </div>

        <div class="form-group">
            <label for="descripcion">Descripción:</label>
            <textarea id="descripcion" name="descripcion"><%= "editar".equals(tipo) ? producto.get("descripcion") : "" %></textarea>
        </div>

        <div class="form-group">
            <label for="precio">Precio:</label>
            <input type="number" step="0.01" id="precio" name="precio"
                   value="<%= "editar".equals(tipo) ? producto.get("precio") : "" %>" required>
        </div>

        <div class="form-group">
            <label for="stock">Stock:</label>
            <input type="number" id="stock" name="stock"
                   value="<%= "editar".equals(tipo) ? producto.get("stock") : "0" %>" required>
        </div>

        <div class="form-group">
            <label for="categoria_id">Categoría:</label>
            <select id="categoria_id" name="categoria_id">
                <option value="">Seleccione una categoría</option>
                <%
                    if (categorias != null) {
                        for (Map<String, Object> categoria : categorias) {
                            boolean selected = false;
                            if ("editar".equals(tipo) && producto != null) {
                                Integer catId = (Integer) producto.get("categoria_id");
                                Integer categoriaId = (Integer) categoria.get("id");
                                selected = (catId != null && catId.equals(categoriaId));
                            }
                %>
                <option value="<%= categoria.get("id") %>" <%= selected ? "selected" : "" %>>
                    <%= categoria.get("nombre") %>
                </option>
                <%
                        }
                    }
                %>
            </select>
        </div>

        <input type="submit" value="<%= "nuevo".equals(tipo) ? "Crear" : "Actualizar" %>" class="btn">
        <a href="almacen?tabla=productos&action=listar" style="margin-left: 10px;">Cancelar</a>
    </form>
</div>
<%
        }
    }
%>
</body>
</html>