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
import modelo.Categoria;
import org.hibernate.Session;
import utilidades.HibernateUtil;

public class CategoriaDAO {

    // Extrae desde la db, las guarda y ordena todas las categorías por nombre
    public List<Categoria> listarTodas() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createSelectionQuery(
                    "FROM Categoria ORDER BY nombre ASC",
                    Categoria.class
            ).getResultList();
        }
    }

    // Buscar la categoría por su PK
    public Categoria buscarPorId(Long id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.find(Categoria.class, id);
        }
    }
}