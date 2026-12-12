package cl.gaselvolcan.backend.producto;

import cl.gaselvolcan.backend.categoria.Categoria;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.RoundingMode;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String nombre;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoriaEntidad;

    @Column(length = 1000)
    private String descripcion;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @PositiveOrZero
    @Column(precision = 10, scale = 2)
    private BigDecimal precioComercial;

    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private Integer descuento = 0;

    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer stock;

    @Column(length = 255)
    private String imagen;

    @Column(nullable = false)
    private Boolean activo = true;

    public Producto() {
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    @JsonProperty("categoria")
    public String getCategoriaNombre() { return categoriaEntidad == null ? null : categoriaEntidad.getNombre(); }
    public void setCategoria(Categoria categoria) { this.categoriaEntidad = categoria; }

    @JsonIgnore
    public BigDecimal getPrecioFinal() {
        return precio.multiply(BigDecimal.valueOf(100 - descuento))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
    }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public BigDecimal getPrecioComercial() { return precioComercial; }
    public void setPrecioComercial(BigDecimal precioComercial) { this.precioComercial = precioComercial; }
    public Integer getDescuento() { return descuento; }
    public void setDescuento(Integer descuento) { this.descuento = descuento; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}