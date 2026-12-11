package cl.gaselvolcan.backend.pedido;

import cl.gaselvolcan.backend.usuario.Usuario;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Instant fecha = Instant.now();

    // Nulo cuando es una compra sin cuenta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repartidor_id")
    private Usuario repartidor;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, length = 20)
    private String metodoPago;

    @Column(nullable = false, length = 20)
    private String estado = "pendiente";

    private String region;
    private String comuna;
    private String calle;
    private String numero;
    private String departamento;
    private String referencia;

    public void agregarDetalle(DetallePedido detalle) {
        detalle.setPedido(this);
        detalles.add(detalle);
        total = total.add(detalle.getSubtotal());
    }

    public Long getId() { return id; }
    public Instant getFecha() { return fecha; }
    public Usuario getCliente() { return cliente; }
    public void setCliente(Usuario cliente) { this.cliente = cliente; }
    public Usuario getRepartidor() { return repartidor; }
    public void setRepartidor(Usuario repartidor) { this.repartidor = repartidor; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public BigDecimal getTotal() { return total; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getRegion() { return region; }
    public String getComuna() { return comuna; }
    public String getCalle() { return calle; }
    public String getNumero() { return numero; }
    public String getDepartamento() { return departamento; }
    public String getReferencia() { return referencia; }

    public void setDireccion(String region, String comuna, String calle, String numero,
                             String departamento, String referencia) {
        this.region = region;
        this.comuna = comuna;
        this.calle = calle;
        this.numero = numero;
        this.departamento = departamento;
        this.referencia = referencia;
    }
}
