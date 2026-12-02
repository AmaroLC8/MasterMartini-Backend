package com.mastermartini.cursos.config;

import com.mastermartini.cursos.model.Producto;
import com.mastermartini.cursos.model.Receta;
import com.mastermartini.cursos.repository.ProductoRepository;
import com.mastermartini.cursos.repository.RecetaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

// Carga las 10 recetas y los 18 productos de la app (CursoRepository.kt y ProductoRepository.kt) si sus tablas están vacías.
// Se insertan en el mismo orden de la app, así MySQL les da los mismos ids (1..10 y 1..18) en una tabla nueva.
// Además, en cada arranque completa soloPlanPro de las recetas que aún no lo tienen (ver marcarRecetasPlanPro).
// @Component: Spring crea la clase; al ser CommandLineRunner, ejecuta run() una vez al arrancar.
@Component
public class CatalogoSeeder implements CommandLineRunner {

    // URLs copiadas de DatosEmpresa.kt de la app (mismos nombres).
    private static final String URL_VIDEO_MASTERCLASS =
            "https://res.cloudinary.com/t5y3rddt/video/upload/v1795651333/6605708-hd_1920_1080_25fps.mp4";
    private static final String URL_VIDEO_ARROZ_CON_LECHE =
            "https://res.cloudinary.com/ohimrm8m/video/upload/v1795782169/video1.mp4";
    private static final String URL_VIDEO_FETUCCINI_SETAS =
            "https://res.cloudinary.com/ohimrm8m/video/upload/v1795782172/video2.mp4";
    private static final String URL_VIDEO_HELADO_BERRIES =
            "https://res.cloudinary.com/ohimrm8m/video/upload/v1795782184/video3.mp4";
    private static final String URL_VIDEO_TORTA_CHOCOLATE_AVELLANA =
            "https://res.cloudinary.com/ohimrm8m/video/upload/v1795782186/video4.mp4";
    private static final String URL_VIDEO_HELADO_AVELLANA =
            "https://res.cloudinary.com/ohimrm8m/video/upload/v1795782189/video5.mp4";
    private static final String URL_IMG_CHOCOLATERIA =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1795741497/dolce.jpg";
    private static final String URL_IMG_PASTELERIA =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1795741259/images.jpg";
    private static final String URL_IMG_PANADERIA =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1795741459/burro-e1673875052863.webp";
    private static final String URL_IMG_PROD_CARAVELLA_1 =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1795741738/D_NQ_NP_863526-MLA118020741059_092026-O-crema-de-avellanas-y-cacao-caravella-master-martini-5kg.webp";
    private static final String URL_IMG_PROD_CARAVELLA_2 =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1795741580/D_NQ_NP_672333-MLA116515403460_092026-O-crema-de-avellanas-y-cacao-caravella-master-martini-5kg.webp";
    private static final String URL_IMG_PROD_CREMAS_OTROS =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1795741036/D_NQ_NP_811160-MLA116053218117_082026-O.webp";
    private static final String URL_IMG_PROD_MARGARINAS =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1796251655/Margarinas-1-600x400.jpg";
    private static final String URL_IMG_PROD_MANTECAS =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1796251653/mantecas.jpg";
    private static final String URL_IMG_PROD_CREMAS =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1796251652/cremas_liquidas_uht.jpg";
    private static final String URL_IMG_PROD_CHOCOLATES_PUROS =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1796251656/chocolates_puros.jpg";
    private static final String URL_IMG_PROD_SUCEDANEOS =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1796251657/chocolates_sucedaneos.jpg";
    private static final String URL_IMG_PROD_COBERTURAS_COLOR =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1796251652/coberturas_de_color.jpg";
    private static final String URL_IMG_PROD_PASTELERIA_INST =
            "https://res.cloudinary.com/ohimrm8m/image/upload/v1796251656/pastelereia_instantanea.jpg";

    // Imágenes antiguas de productos para migrar bases existentes sin pisar cambios manuales.
    private static final List<String> URLS_IMG_PROD_ANTIGUAS = List.of(
            URL_IMG_PROD_CARAVELLA_1,
            URL_IMG_PROD_CARAVELLA_2,
            URL_IMG_PROD_CREMAS_OTROS
    );

    private static final Map<String, String> IMAGENES_POR_PRODUCTO = Map.ofEntries(
            Map.entry("Gran Master Hoja", URL_IMG_PROD_MARGARINAS),
            Map.entry("Master Export Horneo", URL_IMG_PROD_MARGARINAS),
            Map.entry("Manteca Unigral", URL_IMG_PROD_MANTECAS),
            Map.entry("Bravo Crem", URL_IMG_PROD_CREMAS),
            Map.entry("Decor Up", URL_IMG_PROD_CREMAS),
            Map.entry("Monnalisa", URL_IMG_PROD_CREMAS),
            Map.entry("Decor Art", URL_IMG_PROD_CREMAS),
            Map.entry("Orasì", URL_IMG_PROD_CREMAS),
            Map.entry("Chocolate Ariba", URL_IMG_PROD_CHOCOLATES_PUROS),
            Map.entry("Ariba Zero Latto", URL_IMG_PROD_CHOCOLATES_PUROS),
            Map.entry("Cobertura Caravella", URL_IMG_PROD_SUCEDANEOS),
            Map.entry("Coberturas de color Caravella", URL_IMG_PROD_COBERTURAS_COLOR),
            Map.entry("Crema Pastelera", URL_IMG_PROD_PASTELERIA_INST),
            Map.entry("Crema Chantilly", URL_IMG_PROD_PASTELERIA_INST),
            Map.entry("Merengue", URL_IMG_PROD_PASTELERIA_INST),
            Map.entry("Polvo de Hornear", URL_IMG_PROD_PASTELERIA_INST),
            Map.entry("Azúcar Glass", URL_IMG_PROD_PASTELERIA_INST)
    );

    // Recetas exclusivas del Plan Pro (las 3 más exigentes): 1 Curva de Templado (Avanzada),
    // 3 Laminado de Masa de Hoja (Avanzada) y 6 Ganache y Relleno para Macarons (Media).
    private static final List<Long> RECETAS_PLAN_PRO = List.of(1L, 3L, 6L);

    // Chef institucional y nombres antiguos a migrar sin pisar cambios hechos por el administrador.
    private static final String CHEF_EQUIPO = "Equipo técnico Master Martini";
    private static final List<String> CHEFS_ANTIGUOS = List.of(
            "Chef Elena Rossi",
            "Chef Ignacio Bravo Durán",
            "Chef Lucía Fernández",
            "Chef Roberto Valenzuela",
            "Chef Master Martini"
    );

    private final RecetaRepository recetaRepository;
    private final ProductoRepository productoRepository;

    // Spring entrega los repositorios por el constructor.
    public CatalogoSeeder(RecetaRepository recetaRepository, ProductoRepository productoRepository) {
        this.recetaRepository = recetaRepository;
        this.productoRepository = productoRepository;
    }

    // Carga cada catálogo por separado, solo si su tabla está vacía (no se duplica al reiniciar).
    // @Override: implementa el run() de CommandLineRunner.
    @Override
    public void run(String... args) {
        if (recetaRepository.count() == 0) {
            recetaRepository.saveAll(recetas());
        }
        if (productoRepository.count() == 0) {
            productoRepository.saveAll(productos());
        }
        marcarRecetasPlanPro();
        recetaRepository.actualizarChefsIniciales(CHEF_EQUIPO, CHEFS_ANTIGUOS);
        IMAGENES_POR_PRODUCTO.forEach((nombre, url) ->
                productoRepository.actualizarImagenSiAntigua(nombre, url, URLS_IMG_PROD_ANTIGUAS));
    }

    // Solo toca las recetas con soloPlanPro null (nuevas o de bases antiguas): es idempotente y respeta lo que edite el admin.
    private void marcarRecetasPlanPro() {
        recetaRepository.marcarExclusivasSinValor(RECETAS_PLAN_PRO);
        recetaRepository.marcarLibresSinValor();
    }

    // Las 10 recetas de CursoRepository.kt, en orden (id 1 a 10).
    private List<Receta> recetas() {
        return List.of(
            // 1
            new Receta(
                "Curva de Templado en Chocolatería",
                "Chocolate Ariba",
                CHEF_EQUIPO,
                "15 min",
                List.of(
                    "Pica el Chocolate Ariba amargo en trozos pequeños y parejos.",
                    "Derrite dos tercios a baño maría, sin que entre agua, hasta llegar a 45-50 °C.",
                    "Agrega el tercio restante picado y revuelve hasta bajar a 28-29 °C.",
                    "Vuelve a calentar suavemente hasta 31-32 °C. Esa es la temperatura de trabajo.",
                    "Prueba en la punta de una espátula: debe quedar brillante y firme en unos 5 minutos.",
                    "Llena los moldes de bombones, retira el exceso y deja cristalizar a temperatura ambiente."
                ),
                "Chocolatería",
                "Aprende la curva de templado del chocolate puro para lograr bombones brillantes, crujientes y que no se derriten en la mano.",
                List.of(
                    "600 g de Chocolate Ariba amargo",
                    "150 g de ganache o praliné para rellenar (opcional)",
                    "50 g de almendras tostadas para decorar (opcional)",
                    "1 pizca de sal de mar para decorar (opcional)"
                ),
                "Rinde 40 bombones",
                "Avanzada",
                false,
                URL_VIDEO_MASTERCLASS,
                URL_IMG_CHOCOLATERIA
            ),
            // 2
            new Receta(
                "Estabilización y Batido de Cremas",
                "Bravo Crem",
                CHEF_EQUIPO,
                "20 min",
                List.of(
                    "Enfría la Bravo Crem en el refrigerador a 4 °C desde el día anterior.",
                    "Enfría también el bol y las varillas de la batidora.",
                    "Bate a velocidad media hasta que la crema empiece a espesar.",
                    "No agregues azúcar: Bravo Crem ya viene azucarada.",
                    "Detén el batido cuando la crema forme picos firmes.",
                    "Úsala de inmediato o guárdala tapada en el refrigerador."
                ),
                "Decoración",
                "Aprende a batir y estabilizar crema vegetal para decorar tortas con una crema firme que dura varios días.",
                List.of(
                    "1 litro de Bravo Crem",
                    "1 cucharadita de esencia de vainilla (opcional)",
                    "Colorante en gel (opcional)"
                ),
                "Decora 2 tortas de 22 cm",
                "Fácil",
                false,
                URL_VIDEO_MASTERCLASS,
                URL_IMG_PASTELERIA
            ),
            // 3
            new Receta(
                "Laminado de Masa de Hoja Artesanal",
                "Gran Master Hoja",
                "Maestro Marco Zanetti",
                "35 min",
                List.of(
                    "Prepara la masa base con harina, agua y sal. Deja reposar 30 minutos.",
                    "Estira la masa en forma de cruz.",
                    "Pon la Gran Master Hoja al centro y envuélvela con la masa.",
                    "Estira y dobla la masa en tres. Repite este pliegue tres veces.",
                    "Refrigera 20 minutos entre cada pliegue.",
                    "Corta las piezas y hornea a 200 °C hasta que estén doradas."
                ),
                "Panadería",
                "Aprende a laminar masa de hoja con margarina especial para hojaldre y lograr capas crujientes y bien separadas.",
                List.of(
                    "1 kg de harina sin polvos de hornear",
                    "500 ml de agua fría",
                    "20 g de sal",
                    "500 g de Gran Master Hoja",
                    "1 huevo para pintar"
                ),
                "Rinde 30 palmeras",
                "Avanzada",
                false,
                URL_VIDEO_MASTERCLASS,
                URL_IMG_PANADERIA
            ),
            // 4
            new Receta(
                "Torta Chocolate Avellana Caravella",
                "Caravella Escamas Chocolate",
                CHEF_EQUIPO,
                "35 min",
                List.of(
                    "Divide el bizcochuelo de chocolate en 3 partes parejas.",
                    "Humedece la primera capa con el jarabe de remojo.",
                    "Rellena con chocolate avellana y mermelada de guinda, e incorpora el segundo bizcochuelo.",
                    "Repite el remojo y el relleno, y coloca la última capa de bizcochuelo.",
                    "Cubre la superficie y el contorno de la torta con ganache de chocolate negro.",
                    "Decora con Caravella escamas de chocolate."
                ),
                "Decoración",
                "Aprende a armar, rellenar y cubrir una torta de chocolate y avellana con ganache y escamas Caravella.",
                List.of(
                    "1 bizcochuelo de chocolate (15 personas)",
                    "160 g de chocolate avellana",
                    "200 g de mermelada de guinda",
                    "300 g de jarabe de remojo",
                    "200 g de ganache de chocolate negro",
                    "100 g de Caravella escamas de chocolate"
                ),
                "Rinde 15 porciones",
                "Media",
                false,
                URL_VIDEO_TORTA_CHOCOLATE_AVELLANA,
                URL_IMG_CHOCOLATERIA
            ),
            // 5
            new Receta(
                "Helado Artesanal de Mix de Berries",
                "Orasì Soia",
                CHEF_EQUIPO,
                "20 min",
                List.of(
                    "Vierte 1 litro de base Orasì Soia en un jarro medidor.",
                    "Agrega los 400 g de mix de berries sobre la base vegetal.",
                    "Mixea hasta lograr una mezcla completamente homogénea.",
                    "Lleva la mezcla a la máquina mantecadora de helados.",
                    "Espera 12 minutos de mantecado, retira y monta para servir."
                ),
                "Heladería",
                "Prepara un helado artesanal vegano de frutos rojos usando base Orasì Soia y mix de berries.",
                List.of(
                    "1 litro de base Orasì Soia",
                    "400 g de mix de berries"
                ),
                "Rinde 1,4 litros aprox.",
                "Fácil",
                true,
                URL_VIDEO_HELADO_BERRIES,
                URL_IMG_CHOCOLATERIA
            ),
            // 6
            new Receta(
                "Ganache y Relleno para Macarons",
                "Chocolate Ariba",
                CHEF_EQUIPO,
                "30 min",
                List.of(
                    "Pica el Chocolate Ariba de leche en trozos pequeños.",
                    "Calienta la Decor Up hasta que hierva suavemente.",
                    "Vierte la crema sobre el chocolate y espera 1 minuto.",
                    "Mezcla desde el centro hasta lograr una ganache lisa y agrega la mantequilla.",
                    "Deja que tome cuerpo y rellena las tapas de los macarons."
                ),
                "Pastelería",
                "Aprende a preparar una ganache de chocolate de leche suave y firme, ideal para rellenar macarons.",
                List.of(
                    "300 g de Chocolate Ariba de leche",
                    "150 ml de Decor Up",
                    "20 g de mantequilla sin sal",
                    "40 tapas de macarons",
                    "1 pizca de sal"
                ),
                "Rellena 20 macarons",
                "Media",
                false,
                URL_VIDEO_MASTERCLASS,
                URL_IMG_PASTELERIA
            ),
            // 7
            new Receta(
                "Brioche Tradicional Italiano",
                "Master Export Horneo",
                "Maestro Giovanni Rossi",
                "45 min",
                List.of(
                    "Mezcla harina, azúcar, levadura y huevos.",
                    "Amasa durante 10 minutos hasta que la masa esté elástica.",
                    "Incorpora la Master Export Horneo de a poco.",
                    "Deja leudar hasta que la masa duplique su tamaño.",
                    "Forma los panes, píntalos con huevo y hornea a 180 °C.",
                    "Deja enfriar y espolvorea Azúcar Glass si quieres."
                ),
                "Panadería",
                "Aprende a hacer un brioche esponjoso y dorado, con el amasado y el leudado que pide la receta italiana.",
                List.of(
                    "500 g de harina",
                    "60 g de azúcar",
                    "10 g de levadura seca",
                    "5 huevos (4 para la masa y 1 para pintar)",
                    "200 g de Master Export Horneo",
                    "1 pizca de sal",
                    "Azúcar Glass para espolvorear (opcional)"
                ),
                "Rinde 12 bollos",
                "Media",
                false,
                URL_VIDEO_MASTERCLASS,
                URL_IMG_PANADERIA
            ),
            // 8
            new Receta(
                "Arroz con Leche con Orasì Almendra",
                "Orasì Bio Almendra",
                CHEF_EQUIPO,
                "25 min",
                List.of(
                    "En una cacerola, incorpora el arroz y el agua junto con la canela en rama y las cáscaras de naranja.",
                    "Cocina a fuego medio hasta que el arroz comience a ablandarse.",
                    "Incorpora los 800 ml de Orasì Bio Almendra y sigue revolviendo constantemente.",
                    "Añade el endulzante a gusto y continúa revolviendo hasta obtener cremosidad.",
                    "Sirve tibio o frío en pocillos y decora con canela."
                ),
                "Pastelería",
                "Prepara un arroz con leche cremoso y 100% vegetal usando Orasì Bio Almendra, canela y cáscara de naranja.",
                List.of(
                    "250 g de arroz",
                    "500 ml de agua",
                    "Canela en rama",
                    "Cáscaras de naranja",
                    "Endulzante a gusto",
                    "800 ml de Orasì Bio Almendra"
                ),
                "Rinde 6 porciones",
                "Fácil",
                true,
                URL_VIDEO_ARROZ_CON_LECHE,
                URL_IMG_PASTELERIA
            ),
            // 9
            new Receta(
                "Fetuccini en Salsa de Setas con Orasì Avena",
                "Orasì Bio Avena",
                CHEF_EQUIPO,
                "25 min",
                List.of(
                    "En un sartén con aceite, agrega las setas y los aliños para saltear.",
                    "Prepara la salsa añadiendo los 300 ml de Orasì Bio Avena y la harina blanca.",
                    "Agrega algo de aliño y revuelve hasta obtener una consistencia cremosa.",
                    "Cuece la pasta al dente y escúrrela.",
                    "Adhiere los fetuccini a la salsa de setas y combina bien antes de servir."
                ),
                "Cocina",
                "Prepara fetuccini en salsa cremosa de setas sin lácteos utilizando Orasì Bio Avena.",
                List.of(
                    "120 g de pasta (fetuccini)",
                    "150 g de setas",
                    "50 g de harina blanca",
                    "100 ml de aceite",
                    "Aliños a gusto",
                    "300 ml de Orasì Bio Avena"
                ),
                "Rinde 2 porciones",
                "Fácil",
                true,
                URL_VIDEO_FETUCCINI_SETAS,
                URL_IMG_PASTELERIA
            ),
            // 10
            new Receta(
                "Helado Artesanal de Avellana",
                "Pasta de Avellana Master Martini",
                CHEF_EQUIPO,
                "20 min",
                List.of(
                    "Añade 1 litro de base blanca y 100 g de pasta de avellana en un jarro.",
                    "Mixea hasta integrar por completo la pasta de avellana.",
                    "Vierte la mezcla en la mantecadora (equipo Frigomat G10) hasta lograr cremosidad.",
                    "Sirve en copa acompañado de brownie y avellana trozada."
                ),
                "Heladería",
                "Elabora un helado artesanal de avellana cremoso con base blanca, pasta de avellana, brownie y avellanas trozadas.",
                List.of(
                    "1 litro de base blanca",
                    "100 g de pasta de avellana",
                    "100 g de brownie",
                    "20 g de avellana trozada"
                ),
                "Rinde 1,2 litros aprox.",
                "Fácil",
                false,
                URL_VIDEO_HELADO_AVELLANA,
                URL_IMG_CHOCOLATERIA
            )
        );
    }

    // Los 18 productos de ProductoRepository.kt, en orden (id 1 a 18).
    private List<Producto> productos() {
        return List.of(
            // 1
            new Producto("Gran Master Hoja", "Margarinas",
                "Margarina italiana de alto rendimiento para masas de hoja y danesas: croissants, palmeras y vol au vent.",
                List.of("Croissants y masas danesas", "Palmeras", "Vol au vent"),
                false, URL_IMG_PROD_MARGARINAS),
            // 2
            new Producto("Master Export Horneo", "Margarinas",
                "Margarina para horneo de masas dulces y saladas.",
                List.of("Brioche y panes dulces", "Queques y masas dulces", "Masas saladas horneadas"),
                false, URL_IMG_PROD_MARGARINAS),
            // 3
            new Producto("Manteca Unigral", "Mantecas",
                "Grasa vegetal que reemplaza total o parcialmente la grasa habitual, sin grasas trans, y alarga la vida útil del producto.",
                List.of(
                    "Reemplazar la grasa habitual en panes y masas",
                    "Productos sin grasas trans",
                    "Alargar la vida útil de lo que se vende"
                ),
                false, URL_IMG_PROD_MANTECAS),
            // 4
            new Producto("Bravo Crem", "Cremas vegetales",
                "Crema vegetal azucarada, lista para batir.",
                List.of("Crema batida para decorar tortas", "Rellenos batidos"),
                false, URL_IMG_PROD_CREMAS),
            // 5
            new Producto("Decor Up", "Cremas vegetales",
                "Crema vegetal azucarada para rellenos y pastelería tradicional.",
                List.of("Rellenos de tortas", "Ganache y pastelería tradicional"),
                false, URL_IMG_PROD_CREMAS),
            // 6
            new Producto("Monnalisa", "Cremas vegetales",
                "Crema vegetal para decoraciones de alta precisión y coberturas.",
                List.of("Decoraciones con manga de alta precisión", "Coberturas de tortas"),
                false, URL_IMG_PROD_CREMAS),
            // 7
            new Producto("Decor Art", "Cremas vegetales",
                "Crema vegetal azucarada para rellenos y decoraciones tradicionales.",
                List.of("Rellenos de tortas", "Decoraciones tradicionales"),
                false, URL_IMG_PROD_CREMAS),
            // 8
            new Producto("Orasì", "Cremas vegetales",
                "Crema vegetal sabor vainilla para pastelería vegana.",
                List.of("Mousses veganas", "Ganache vegana", "Rellenos sin leche"),
                true, URL_IMG_PROD_CREMAS),
            // 9
            new Producto("Chocolate Ariba", "Chocolates y coberturas",
                "Chocolate puro con cacao de Costa de Marfil, en discos, cacao en polvo y gotas.",
                List.of("Bombones templados", "Ganache y rellenos", "Repostería con gotas o cacao en polvo"),
                false, URL_IMG_PROD_CHOCOLATES_PUROS),
            // 10
            new Producto("Ariba Zero Latto", "Chocolates y coberturas",
                "Chocolate amargo 60% vegano, sin leche, soya ni gluten.",
                List.of("Postres veganos", "Sorbetes sin leche", "Trufas y ganache vegana"),
                true, URL_IMG_PROD_CHOCOLATES_PUROS),
            // 11
            new Producto("Cobertura Caravella", "Chocolates y coberturas",
                "Sucedáneo de chocolate para bañar, cubrir y rellenar; no necesita templado.",
                List.of("Bañar galletas y frutas", "Cubrir tortas y glaseados", "Rellenar"),
                false, URL_IMG_PROD_SUCEDANEOS),
            // 12
            new Producto("Coberturas de color Caravella", "Chocolates y coberturas",
                "Coberturas de color con colorantes y saborizantes naturales, para decorar, rellenar y cubrir.",
                List.of("Decorar tortas y galletas", "Bañar con colores", "Rellenar"),
                false, URL_IMG_PROD_COBERTURAS_COLOR),
            // 13
            new Producto("Crema Pastelera", "Pastelería instantánea",
                "Mezcla en polvo lista para usar.",
                List.of("Rellenar tartaletas", "Rellenar berlines y pasteles"),
                false, URL_IMG_PROD_PASTELERIA_INST),
            // 14
            new Producto("Crema Chantilly", "Pastelería instantánea",
                "Mezcla en polvo lista para usar.",
                List.of("Decorar postres", "Rellenar tortas"),
                false, URL_IMG_PROD_PASTELERIA_INST),
            // 15
            new Producto("Merengue", "Pastelería instantánea",
                "Mezcla en polvo lista para usar.",
                List.of("Decorar tortas", "Suspiros horneados"),
                false, URL_IMG_PROD_PASTELERIA_INST),
            // 16
            new Producto("Polvo de Hornear", "Pastelería instantánea",
                "Mezcla en polvo lista para usar.",
                List.of("Queques y bizcochos", "Galletas"),
                false, URL_IMG_PROD_PASTELERIA_INST),
            // 17
            new Producto("Azúcar Glass", "Pastelería instantánea",
                "Mezcla en polvo lista para usar.",
                List.of("Espolvorear panes y postres", "Glaseados"),
                false, URL_IMG_PROD_PASTELERIA_INST),
            // 18
            new Producto("Vita Frit", "Fritura",
                "Aceite para freír.",
                List.of("Sopaipillas y churros", "Empanadas fritas"),
                false, URL_IMG_PROD_CREMAS_OTROS)
        );
    }
}
