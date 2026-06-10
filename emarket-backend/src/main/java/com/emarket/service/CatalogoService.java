package com.emarket.service;

import com.emarket.dto.CategoriaRequest;
import com.emarket.dto.ProductoRequest;
import com.emarket.exception.EMarketException;
import com.emarket.model.Categoria;
import com.emarket.model.Producto;
import com.emarket.repository.CategoriaRepository;
import com.emarket.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogoService {

    private final ProductoRepository  productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ValidadorRol        validadorRol;

    public CatalogoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           ValidadorRol validadorRol) {
        this.productoRepository  = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.validadorRol        = validadorRol;
    }

    // =========================================================
    // Consultas del catalogo (cliente) — solo productos activos
    // =========================================================

    @Transactional(readOnly = true)
    public List<Producto> listarProductos(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return productoRepository.findByActivoTrue();
        }
        return productoRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre);
    }

    /**
     * Retorna las categorias raiz. Cada una lleva sus subcategorias (EAGER).
     * PATRON COMPOSITE — la jerarquia completa se construye recursivamente.
     */
    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findByParentIsNull();
    }

    /**
     * Filtra productos de una categoria y sus subcategorias (Composite).
     */
    @Transactional(readOnly = true)
    public List<Producto> productosPorCategoria(String nombreCategoria) {
        return categoriaRepository.findByParentIsNull().stream()
                .map(raiz -> raiz.buscarPorNombre(nombreCategoria))
                .filter(c -> c != null)
                .findFirst()
                .map(Categoria::listarTodosLosProductos)
                .orElse(List.of())
                .stream()
                .filter(Producto::isActivo)
                .toList();
    }

    /**
     * Filtra productos por ID exacto de categoria (evita colisiones de nombre).
     */
    @Transactional(readOnly = true)
    public List<Producto> productosPorCategoriaId(String categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .map(Categoria::listarTodosLosProductos)
                .orElse(List.of())
                .stream()
                .filter(Producto::isActivo)
                .toList();
    }

    // =========================================================
    // ABM de Productos (solo ADMINISTRADOR)
    // =========================================================

    /** Lista TODOS los productos, activos e inactivos, para el panel admin. */
    @Transactional(readOnly = true)
    public List<Producto> listarProductosAdmin() {
        return productoRepository.findAll();
    }

    @Transactional
    public Producto crearProducto(ProductoRequest req) {
        validadorRol.exigirAdministrador(req.getAdminId());
        Categoria categoria = buscarCategoria(req.getCategoriaId());
        Producto producto = new Producto(req.getNombre().trim(), req.getDescripcion(),
                                         req.getPrecio(), req.getStock(), categoria);
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto editarProducto(String productoId, ProductoRequest req) {
        validadorRol.exigirAdministrador(req.getAdminId());
        Producto producto = buscarProducto(productoId);
        Categoria categoria = buscarCategoria(req.getCategoriaId());
        producto.setNombre(req.getNombre().trim());
        producto.setDescripcion(req.getDescripcion());
        producto.setPrecio(req.getPrecio());
        producto.setStock(req.getStock());
        producto.setCategoria(categoria);
        return productoRepository.save(producto);
    }

    /**
     * Baja LOGICA: marca el producto inactivo. Desaparece del catalogo cliente,
     * pero los pedidos historicos que lo referencian siguen siendo consistentes.
     */
    @Transactional
    public Producto eliminarProducto(String productoId, String adminId) {
        validadorRol.exigirAdministrador(adminId);
        Producto producto = buscarProducto(productoId);
        producto.setActivo(false);
        return productoRepository.save(producto);
    }

    /** Reactiva un producto dado de baja logicamente. */
    @Transactional
    public Producto reactivarProducto(String productoId, String adminId) {
        validadorRol.exigirAdministrador(adminId);
        Producto producto = buscarProducto(productoId);
        producto.setActivo(true);
        return productoRepository.save(producto);
    }

    // =========================================================
    // ABM de Categorias (solo ADMINISTRADOR) — PATRON COMPOSITE
    // =========================================================

    @Transactional
    public Categoria crearCategoria(CategoriaRequest req) {
        validadorRol.exigirAdministrador(req.getAdminId());
        Categoria categoria = new Categoria(req.getNombre().trim());
        if (req.getParentId() != null && !req.getParentId().isBlank()) {
            categoria.setParent(buscarCategoria(req.getParentId()));
        }
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria editarCategoria(String categoriaId, CategoriaRequest req) {
        validadorRol.exigirAdministrador(req.getAdminId());
        Categoria categoria = buscarCategoria(categoriaId);
        categoria.setNombre(req.getNombre().trim());

        String nuevoParentId = req.getParentId();
        if (nuevoParentId == null || nuevoParentId.isBlank()) {
            categoria.setParent(null);
        } else {
            if (nuevoParentId.equals(categoriaId)) {
                throw new EMarketException("Una categoria no puede ser su propio padre.");
            }
            Categoria nuevoParent = buscarCategoria(nuevoParentId);
            if (esDescendiente(categoria, nuevoParent)) {
                throw new EMarketException(
                        "Movimiento invalido: '" + nuevoParent.getNombre()
                        + "' es subcategoria de '" + categoria.getNombre()
                        + "' (generaria un ciclo en la jerarquia).");
            }
            categoria.setParent(nuevoParent);
        }
        return categoriaRepository.save(categoria);
    }

    /**
     * Eliminacion segura: solo se permite borrar categorias VACIAS
     * (sin subcategorias y sin productos), para no romper la jerarquia
     * Composite ni dejar productos huerfanos.
     */
    @Transactional
    public void eliminarCategoria(String categoriaId, String adminId) {
        validadorRol.exigirAdministrador(adminId);
        Categoria categoria = buscarCategoria(categoriaId);
        if (!categoria.getSubcategorias().isEmpty()) {
            throw new EMarketException("No se puede eliminar '" + categoria.getNombre()
                    + "': tiene " + categoria.getSubcategorias().size()
                    + " subcategoria(s). Elimine o mueva las subcategorias primero.");
        }
        if (!categoria.getProductos().isEmpty()) {
            throw new EMarketException("No se puede eliminar '" + categoria.getNombre()
                    + "': tiene " + categoria.getProductos().size()
                    + " producto(s) asociado(s). Mueva los productos a otra categoria primero.");
        }
        categoriaRepository.delete(categoria);
    }

    // =========================================================
    // Helpers privados
    // =========================================================

    private Producto buscarProducto(String id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EMarketException("Producto no encontrado: " + id));
    }

    private Categoria buscarCategoria(String id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EMarketException("Categoria no encontrada: " + id));
    }

    /** true si 'posibleDescendiente' esta dentro del subarbol de 'raiz' (Composite). */
    private boolean esDescendiente(Categoria raiz, Categoria posibleDescendiente) {
        for (Categoria sub : raiz.getSubcategorias()) {
            if (sub.getId().equals(posibleDescendiente.getId()) || esDescendiente(sub, posibleDescendiente)) {
                return true;
            }
        }
        return false;
    }
}
