package com.emarket.config;

import com.emarket.model.Categoria;
import com.emarket.model.Producto;
import com.emarket.repository.CategoriaRepository;
import com.emarket.repository.ProductoRepository;
import com.emarket.service.AuthService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga datos de prueba al iniciar la aplicacion.
 * Solo ejecuta si la DB esta vacia (productoRepository.count() == 0).
 *
 * Replica la jerarquia de categorias y productos de la version consola (Main.java),
 * preservando el PATRON COMPOSITE con persistencia JPA.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository  productoRepository;
    private final AuthService         authService;

    public DataInitializer(CategoriaRepository categoriaRepository,
                           ProductoRepository productoRepository,
                           AuthService authService) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository  = productoRepository;
        this.authService         = authService;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (productoRepository.count() > 0) {
            System.out.println("[DataInitializer] DB ya tiene datos, omitiendo inicializacion.");
            return;
        }
        System.out.println("[DataInitializer] Cargando datos de prueba...");
        cargarCategorias();
        cargarUsuarios();
        System.out.println("[DataInitializer] Datos cargados correctamente.");
    }

    private void cargarCategorias() {
        // Nivel 0 — raiz
        Categoria catalogo = guardarCategoria("Catalogo Tech", null);

        // Nivel 1 — marcas
        Categoria logitech    = guardarCategoria("Logitech",    catalogo);
        Categoria hyperx      = guardarCategoria("HyperX",      catalogo);
        Categoria asus        = guardarCategoria("ASUS",        catalogo);
        Categoria dell        = guardarCategoria("Dell",        catalogo);
        Categoria lenovo      = guardarCategoria("Lenovo",      catalogo);
        Categoria hp          = guardarCategoria("HP",          catalogo);
        Categoria samsung     = guardarCategoria("Samsung",     catalogo);
        Categoria apple       = guardarCategoria("Apple",       catalogo);
        Categoria motorola    = guardarCategoria("Motorola",    catalogo);
        Categoria lg          = guardarCategoria("LG",          catalogo);
        Categoria sony        = guardarCategoria("Sony",        catalogo);
        Categoria razer       = guardarCategoria("Razer",       catalogo);
        Categoria ensamblados = guardarCategoria("Ensamblados", catalogo);

        // Nivel 2 — tipos por marca
        Categoria logitechTeclados   = guardarCategoria("Teclados",    logitech);
        Categoria logitechMouses     = guardarCategoria("Mouses",      logitech);
        Categoria hyperxAuriculares  = guardarCategoria("Auriculares", hyperx);
        Categoria hyperxTeclados     = guardarCategoria("Teclados",    hyperx);
        Categoria asusLaptops        = guardarCategoria("Laptops",     asus);
        Categoria asusMonitores      = guardarCategoria("Monitores",   asus);
        Categoria dellLaptops        = guardarCategoria("Laptops",     dell);
        Categoria lenovoLaptops      = guardarCategoria("Laptops",     lenovo);
        Categoria hpLaptops          = guardarCategoria("Laptops",     hp);
        Categoria samsungCelulares   = guardarCategoria("Celulares",   samsung);
        Categoria samsungMonitores   = guardarCategoria("Monitores",   samsung);
        Categoria appleIphones       = guardarCategoria("iPhones",     apple);
        Categoria motorolaCelulares  = guardarCategoria("Celulares",   motorola);
        Categoria lgMonitores        = guardarCategoria("Monitores",   lg);
        Categoria sonyAuriculares    = guardarCategoria("Auriculares", sony);
        Categoria razerMouses        = guardarCategoria("Mouses",      razer);
        Categoria ensambladosGamer   = guardarCategoria("Gamer",       ensamblados);
        Categoria ensambladosOficina = guardarCategoria("Oficina",     ensamblados);

        // Productos
        producto("Logitech MX Keys",            "Teclado inalambrico, retroiluminado, multi-dispositivo",     150_000,  10, logitechTeclados);
        producto("Logitech MX Master 3",         "Mouse ergonomico, scroll magnetico, 8000 DPI",               95_000,  20, logitechMouses);
        producto("HyperX Cloud II",              "Auriculares gaming, 7.1 virtual, microfono desmontable",    180_000,  12, hyperxAuriculares);
        producto("HyperX Alloy Origins",         "Teclado mecanico gamer, switches HyperX Red, RGB",          160_000,  14, hyperxTeclados);
        producto("ASUS ROG Strix G16",           "Laptop gamer Intel i9, RTX 4070, 16GB RAM, 165Hz",        2_400_000,   4, asusLaptops);
        producto("ASUS ROG Swift PG27UQ",        "Monitor gaming 27\", 4K, 144Hz, G-Sync, HDR",               780_000,   5, asusMonitores);
        producto("Dell XPS 15",                  "Laptop OLED 15.6\", Intel i9, 32GB RAM",                  1_800_000,   5, dellLaptops);
        producto("Lenovo ThinkPad E14",          "Laptop empresarial Intel i7, 16GB RAM, robusta",           1_200_000,   8, lenovoLaptops);
        producto("HP EliteBook 840",             "Laptop corporativa Intel i5, 8GB RAM",                       950_000,  10, hpLaptops);
        producto("Samsung Galaxy S24 Ultra",     "Flagship con S-Pen, 200MP, Galaxy AI",                    2_100_000,   8, samsungCelulares);
        producto("Samsung Galaxy S24",           "Flagship Android con Galaxy AI integrada",                 1_500_000,  12, samsungCelulares);
        producto("Samsung Odyssey G7 32\"",      "Monitor curvo VA 165Hz, 1ms, FreeSync Premium",              580_000,   8, samsungMonitores);
        producto("iPhone 15 Pro Max",            "Pantalla 6.7\", chip A17 Pro, 5x zoom, titanio",           2_500_000,   6, appleIphones);
        producto("iPhone 15 Pro",                "Chip A17 Pro, camara 48MP, titanio",                       2_100_000,  10, appleIphones);
        producto("iPhone 15",                    "Chip A16, camara 48MP, Dynamic Island",                    1_600_000,  14, appleIphones);
        producto("Motorola Edge 40",             "Celular 6.55\", 144Hz, carga 68W, Android 13",               620_000,  15, motorolaCelulares);
        producto("LG UltraGear 27\" 4K",         "Monitor IPS UHD, HDR600, 144Hz, 1ms",                        650_000,   6, lgMonitores);
        producto("Sony WH-1000XM5",              "Auriculares noise cancelling, 30hs autonomia, LDAC",          450_000,   9, sonyAuriculares);
        producto("Razer DeathAdder V3",          "Mouse gamer 30000 DPI, ultraligero 59g",                      120_000,  18, razerMouses);
        producto("PC Gamer Ryzen 9 / RTX 4080", "Desktop gamer de alta gama, 64GB RAM, 2TB NVMe",            3_200_000,   3, ensambladosGamer);
        producto("PC Oficina Intel i3",          "Desktop de oficina, 8GB RAM, 512GB SSD",                      480_000,   7, ensambladosOficina);
    }

    private void cargarUsuarios() {
        authService.registrar("Administrador Sistema", "admin@emarket.com", "admin123", "ADMINISTRADOR");
        authService.registrar("Carlos Cliente", "cliente@emarket.com", "cliente123", "CLIENTE");
    }

    private Categoria guardarCategoria(String nombre, Categoria parent) {
        Categoria cat = new Categoria(nombre);
        cat.setParent(parent);
        return categoriaRepository.save(cat);
    }

    private void producto(String nombre, String desc, double precio, int stock, Categoria cat) {
        Producto p = new Producto(nombre, desc, precio, stock, cat);
        productoRepository.save(p);
    }
}
