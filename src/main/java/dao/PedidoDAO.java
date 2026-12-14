package dao;

import modelo.LineaPedido;
import modelo.Pedido;
import org.hibernate.Session;

public class PedidoDAO {

    public void guardar(Session session, Pedido pedido) {
        session.persist(pedido);
        if (pedido.getLineas() != null) {
            for (LineaPedido linea : pedido.getLineas()) {
                session.persist(linea);
            }
        }
    }

    public Pedido buscarPorId(Session session, Long idPedido) {
        return session.find(Pedido.class, idPedido);
    }
}