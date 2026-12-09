/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author william.marin
 */

import java.util.List;
import modelo.Producto;
import org.hibernate.Session;
import utilidades.HibernateUtil;
public class ProductoDAO {
    
    // Extrae desde la db los productos y su categoría, los ordena por nombre
    public List<Producto> listarTodos() {
        
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createSelectionQuery(
            "FROM Producto p JOIN FETCH p.categoria ORDER BY p.nombre ASC",
                    Producto.class).getResultList();
        }
        
    }
    
    // buscar el producto por su pk
    public Producto buscarPorId(Long id) {
        
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createSelectionQuery(
                "FROM Producto p JOIN FETCH p.categoria WHERE p.idProducto = :id", Producto.class)
                    .setParameter("id", id)
                    .getSingleResultOrNull();
        }
        
        
    }
    
}
