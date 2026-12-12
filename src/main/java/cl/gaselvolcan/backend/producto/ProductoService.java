package cl.gaselvolcan.backend.producto;

import cl.gaselvolcan.backend.categoria.Categoria;
import cl.gaselvolcan.backend.categoria.CategoriaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository repository;

    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository repository, CategoriaRepository categorias) {
        this.repository = repository;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return repository.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public Producto buscar(Long id) {
        return repository.findById(id)
                .filter(producto -> Boolean.TRUE.equals(producto.getActivo()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Producto crear(ProductoRequest datos) {
        Producto producto = new Producto();
        producto.setCodigo(datos.codigo() == null || datos.codigo().isBlank()
                ? generarCodigo(datos.categoria())
                : datos.codigo().trim());
        copiar(datos, producto);
        return repository.save(producto);
    }

    public Producto actualizar(Long id, ProductoRequest datos) {
        Producto actual = buscar(id);
        copiar(datos, actual);
        return actual;
    }

    private void copiar(ProductoRequest datos, Producto producto) {
        String nombreCategoria = datos.categoria().trim();
        Categoria categoria = categorias.findByNombreIgnoreCase(nombreCategoria)
                .orElseGet(() -> categorias.save(new Categoria(nombreCategoria)));

        producto.setNombre(datos.nombre().trim());
        producto.setCategoria(categoria);
        producto.setDescripcion(datos.descripcion());
        producto.setPrecio(datos.precio());
        producto.setPrecioComercial(datos.precioComercial());
        producto.setDescuento(datos.descuento() == null ? 0 : datos.descuento());
        producto.setStock(datos.stock());
        producto.setImagen(datos.imagen());
    }

    public void eliminar(Long id) {
        Producto producto = buscar(id);
        producto.setActivo(false);
        repository.save(producto);
    }

    private String generarCodigo(String categoria) {
        String texto = categoria == null ? "" : categoria.toLowerCase(Locale.ROOT);

        String prefijo;
        if (texto.contains("cilindro")) prefijo = "CL";
        else if (texto.contains("regulador")) prefijo = "RG";
        else if (texto.contains("manguera")) prefijo = "MG";
        else if (texto.contains("accesorio")) prefijo = "AC";
        else prefijo = "PR";

        int siguiente = repository.findByCodigoStartingWith(prefijo).stream()
                .map(Producto::getCodigo)
                .filter(codigo -> codigo.substring(prefijo.length()).matches("\\d+"))
                .mapToInt(codigo -> Integer.parseInt(codigo.substring(prefijo.length())))
                .max()
                .orElse(0) + 1;

        return prefijo + String.format("%03d", siguiente);
    }
}