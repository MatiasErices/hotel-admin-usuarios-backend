package cl.duoc.hoteladmin.model;

/**
 * Roles del sistema.
 * ADMIN: acceso total. VENDEDOR: no gestiona usuarios. CLIENTE: solo la tienda.
 */
public enum Rol {
    ADMIN,
    VENDEDOR,
    CLIENTE
}
