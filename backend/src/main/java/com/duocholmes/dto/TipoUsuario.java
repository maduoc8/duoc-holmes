package com.duocholmes.dto;

import java.util.List;

public record TipoUsuario(String codigo, String nombre, String descripcion, List<Permiso> permisos) {

	public record Permiso(String modulo, boolean ver, boolean crear, boolean editar, boolean eliminar) {
	}

	public static final List<TipoUsuario> TODOS = List.of(
			new TipoUsuario("administrador", "Administrador", "acceso total al sistema", List.of(
					new Permiso("Libros", true, true, true, true),
					new Permiso("Usuarios", true, true, true, true),
					new Permiso("Pedidos", true, true, true, true),
					new Permiso("Tienda pública", true, false, false, false))),
			new TipoUsuario("vendedor", "Vendedor", "sólo puede ver libros y pedidos", List.of(
					new Permiso("Libros", true, false, false, false),
					new Permiso("Usuarios", false, false, false, false),
					new Permiso("Pedidos", true, false, false, false),
					new Permiso("Tienda pública", true, false, false, false))),
			new TipoUsuario("cliente", "Cliente", "compras en la tienda", List.of(
					new Permiso("Libros", false, false, false, false),
					new Permiso("Usuarios", false, false, false, false),
					new Permiso("Pedidos", false, false, false, false),
					new Permiso("Tienda pública", true, false, false, false))));
}
