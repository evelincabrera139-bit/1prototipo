"""
generar_infografias.py — Genera docs/infografia_patron.png (patrón Prototype) en formato IMAGEN.

La composición sigue la infografía de referencia de la actividad (tarjetas de
"¿Qué es?", "Problema", "Solución", "Diagrama UML", "¿Cuándo usarlo?",
"Implementación en Java", "Paso a paso", "Ventajas", "Limitaciones",
"Ejemplo práctico", "Aplicaciones reales" y "En resumen"), pero con el caso de
uso de la Cafetería The Bear y fotografías reales de la panadería.

Flujo:
  1. Arma el póster en HTML con las fotos de ``docs/infografia/fotos``.
  2. Lo captura con Chrome/Chromium sin interfaz y recorta el sobrante.
  3. Guarda ``docs/infografia_patron.png`` (1440 px de ancho).

Uso (desde la raíz del proyecto):
    python3 docs/infografia/fuentes/generar_infografias.py

Requisitos: Python 3 con Pillow y Google Chrome o Chromium. No necesita internet.
"""
import html
import json
import pathlib
import re
import shutil
import subprocess
import sys

from PIL import Image

# --- Rutas -------------------------------------------------------------------
CARPETA_FUENTES = pathlib.Path(__file__).resolve().parent          # docs/infografia/fuentes
CARPETA_FOTOS = CARPETA_FUENTES.parent / "fotos"                     # docs/infografia/fotos
CARPETA_DOCS = CARPETA_FUENTES.parent.parent                         # docs
CREDITOS = json.loads((CARPETA_FUENTES / "contenido.json").read_text(encoding="utf-8"))["creditos"]
ANCHO = 1440            # ancho final de la infografía, en píxeles
ALTO_MAXIMO = 4000      # alto de la ventana de captura (luego se recorta)
FONDO = (238, 243, 251)  # color de fondo del póster (para recortar el sobrante)

# Fotografías reales usadas (todas en docs/infografia/fotos, con crédito en CREDITOS.md).
FOTO_LOTE = "prototipo-lote.jpg"
FOTO_PIEZAS = "prototipo-piezas.jpg"
FOTO_CROISSANTS = "prototipo-croissants.jpg"

# --- Código que se muestra (resumen fiel del código real del proyecto) --------
CODIGO_IMPLEMENTACION = """// 1. Interfaz de copia explícita
public interface Prototipo<T> {
    T clonar();      // método de clonación
}

// 2. Prototipo con constructor de copia
public abstract class PanDulce
        implements Prototipo<PanDulce> {
    private String nombre;
    private List<String> ingredientes;
    private Decoracion decoracion;

    protected PanDulce(PanDulce original) {
        // inmutable: se comparte
        this.nombre = original.nombre;
        // mutable: copia profunda
        this.ingredientes = new ArrayList<>(
            original.ingredientes);
        this.decoracion =
            original.decoracion.clonar();
    }
}

// 3. Clase concreta
public class Croissant extends PanDulce {
    @Override
    public Croissant clonar() {
        return new Croissant(this);
    }
}"""

CODIGO_EJEMPLO = """public class VitrinaPrototipos {
    private final Map<String, PanDulce> prototipos =
            new LinkedHashMap<>();

    public void registrar(String clave, PanDulce p) {
        prototipos.put(clave, p.clonar()); // clon
    }

    public PanDulce obtenerPieza(String clave) {
        PanDulce modelo = prototipos.get(clave);
        if (modelo == null) {
            throw new IllegalArgumentException(
                    "No existe: " + clave);
        }
        return modelo.clonar();  // entrega una copia
    }
}"""

CODIGO_USO = """VitrinaPrototipos vitrina = VitrinaPrototipos.conSurtidoDeLaCasa();
PanDulce clon1 = vitrina.obtenerPieza("croissant-clasico");
PanDulce clon2 = vitrina.obtenerPieza("croissant-clasico");

// Personalizamos solo lo necesario
clon2.cambiarNombre("Croissant de chocolate");
clon2.obtenerDecoracion().cambiarCobertura("baño de chocolate");
clon2.cambiarPrecio(Moneda.de("48.00"));

System.out.println(clon1);
System.out.println(clon2);"""

# Salida real de ejecutar el fragmento anterior.
RESULTADO_CONSOLA = [
    "Croissant de mantequilla [Hojaldre] 80 g, barniz de huevo con hojuelas de almendra - $42.00 MXN",
    "Croissant de chocolate [Hojaldre] 80 g, baño de chocolate con hojuelas de almendra - $48.00 MXN",
]

# --- Estilos -------------------------------------------------------------------
CSS = """
*{box-sizing:border-box;margin:0;padding:0}
html,body{width:1440px;background:#eef3fb}
body{font:16px/1.4 Inter,"DejaVu Sans",sans-serif;color:#1d2433}
.poster{padding:16px 18px 18px}
.top{display:grid;grid-template-columns:330px 1fr 420px;gap:16px;align-items:stretch;
  background:linear-gradient(100deg,#13306b 0%,#1f4fa8 55%,#13306b 100%);border-radius:22px;padding:16px;position:relative;overflow:hidden}
.top .fondo{position:absolute;inset:0;background-size:cover;background-position:center 60%;opacity:.22}
.top>*{position:relative}
.insignia{background:#14295a;border:3px solid #fff;border-radius:18px;color:#fff;display:flex;gap:12px;align-items:center;padding:10px 14px}
.insignia img{width:92px;height:92px;object-fit:cover;border-radius:12px;border:3px solid #ffd54a}
.insignia .t1{font:800 19px Inter}.insignia .t2{font:900 40px/1 Inter;letter-spacing:1px}.insignia .t3{font:600 13px Inter;color:#ffd54a}
.titulo{text-align:center;color:#fff;display:flex;flex-direction:column;justify-content:center}
.titulo h1{font:900 italic 74px/1 Inter;text-shadow:0 4px 0 #0b1d45}
.pill{display:inline-block;margin:10px auto 0;background:#ffd54a;color:#13306b;font:800 26px Inter;padding:6px 28px;border-radius:40px;border:3px solid #13306b}
.objetivo{background:#fff;border-radius:18px;padding:14px 20px;display:flex;flex-direction:column;justify-content:center}
.objetivo h3{font:900 italic 26px Inter;color:#13306b;display:flex;gap:10px;align-items:center}
.objetivo p{font:500 19px/1.3 Inter;color:#1d2433;margin-top:4px}
.diana{width:30px;height:30px;border-radius:50%;background:radial-gradient(circle,#e53935 0 22%,#fff 23% 42%,#e53935 43% 62%,#fff 63% 80%,#e53935 81%)}
.fila{display:grid;gap:14px;margin-top:14px}
.f2{grid-template-columns:270px minmax(0,1fr) minmax(0,1fr) 380px}
.f3{grid-template-columns:270px minmax(0,1fr) 360px}
.f4{grid-template-columns:minmax(0,1fr) 360px}
.card{background:#fff;border-radius:18px;border:3px solid #c9d6ee;padding:14px 16px;position:relative}
.cab{display:inline-flex;align-items:center;gap:10px;font:900 italic 24px Inter;color:#fff;background:#3b2a8f;
  padding:5px 18px 5px 10px;border-radius:12px;margin-bottom:10px}
.cab .ic{width:30px;height:30px;border-radius:50%;background:#ffd54a;color:#3b2a8f;display:flex;align-items:center;justify-content:center;font:900 18px Inter;font-style:normal}
.morado .cab{background:#3b2a8f}.verde .cab{background:#2e7d32}.rojo .cab{background:#c62828}.azul .cab{background:#1f4fa8}.ambar .cab{background:#b26a00}
.verde{border-color:#a5d6a7;background:#f4fbf3}.rojo{border-color:#ef9a9a;background:#fff5f5}.ambar{border-color:#ffe082;background:#fffaf0}
.que p{font:500 19px/1.35 Inter}.mark{background:#ffe56b;font-weight:800;padding:0 3px}
.lista{list-style:none}.lista li{display:flex;gap:10px;margin:8px 0;font:500 16.5px/1.3 Inter}
.ok,.no{flex:none;width:24px;height:24px;border-radius:6px;color:#fff;font:900 16px "DejaVu Sans";display:flex;align-items:center;justify-content:center;margin-top:1px}
.ok{background:#2e9e44}.no{background:#d32f2f;border-radius:50%}
.prob h3,.sol h3{text-align:center;font:900 22px/1.15 Inter;margin-bottom:8px}
.prob{background:#fff5f4;border-color:#f3b0a8}.prob h3{color:#b3261e}
.sol{background:#f3fbf1;border-color:#a9d9a2}.sol h3{color:#1f6b2a}
.flujo{display:grid;grid-template-columns:126px 40px minmax(0,1fr);align-items:center;gap:6px;margin:4px 0 10px}
.origen{text-align:center;font:800 15px/1.2 Inter;color:#3b2a8f}
.origen .caja{width:118px;height:96px;border-radius:12px;border:3px solid #3b2a8f;margin:0 auto 6px;overflow:hidden;background:#dfe7fa;display:flex;align-items:center;justify-content:center}
.origen .caja img{width:100%;height:100%;object-fit:cover}
.engrane{width:58px;height:58px;border-radius:50%;border:9px dashed #3b2a8f;background:#fff}
.flechas{height:210px}
.destinos{display:flex;flex-direction:column;gap:8px}
.destino{display:flex;align-items:center;gap:10px;font:800 17px Inter;white-space:nowrap}
.destino img{width:74px;height:56px;object-fit:cover;border-radius:10px;border:3px solid #fff;box-shadow:0 2px 6px #0003}
.prob .destino img{filter:grayscale(.35)}
.uml{display:flex;flex-direction:column;align-items:center}
.cl{border:3px solid #3b2a8f;border-radius:10px;background:#f1edff;text-align:center;min-width:200px}
.cl .n{font:800 18px Inter;padding:6px 10px;border-bottom:2px solid #3b2a8f}.cl .n small{display:block;font:600 13px Inter;color:#5b4bb5}
.cl .m{font:600 15px "DejaVu Sans Mono",monospace;padding:6px 10px}
.hijos{display:flex;gap:8px}.hijos .cl{min-width:0;flex:1}
.hijos .cl .n{font-size:15px}.hijos .cl .m{font-size:12px}
code,pre{font-family:"DejaVu Sans Mono",monospace}
.ventana{background:#1b1f3b;border-radius:14px;overflow:hidden;border:3px solid #2b3163}
.ventana .barra{background:#2b3163;color:#cfd6ff;font:700 14px Inter;padding:7px 12px;display:flex;align-items:center;gap:7px}
.ventana .barra i{width:12px;height:12px;border-radius:50%;display:inline-block}
.ventana .barra span{margin-left:auto}
.ventana pre{color:#e8ecff;font-size:12.6px;overflow:hidden;line-height:1.5;padding:10px 12px;white-space:pre}
.ln{color:#6c74a8;display:inline-block;width:24px;text-align:right;margin-right:12px}
.kw{color:#c792ea}.cm{color:#8bd17c}.st{color:#ffcb6b}.ty{color:#82aaff}.an{color:#f78c6c}
.pasos{display:flex;flex-direction:column;gap:12px}
.paso{display:flex;gap:12px;align-items:center;font:600 15px/1.3 Inter}
.paso .num{flex:none;width:42px;height:42px;border-radius:50%;background:#ffd54a;border:3px solid #b26a00;color:#5a3a00;font:900 22px Inter;display:flex;align-items:center;justify-content:center}
.paso code{background:#efe9ff;color:#3b2a8f;padding:0 4px;border-radius:4px;font-size:13.5px}
.ejemplo .sub{font:500 16.5px Inter;margin:-4px 0 10px}
.ej-grid{display:grid;grid-template-columns:minmax(0,1fr) minmax(0,1fr);gap:14px}
.uso{background:#fffbe9;border:3px solid #f0d36b;border-radius:14px;padding:10px 12px}
.uso h4,.consola h4{font:800 18px Inter;color:#5a3a00;margin-bottom:6px}
.uso pre{font-size:11.6px;overflow:hidden;line-height:1.45;color:#1d2433;white-space:pre}
.consola{background:#eef3ff;border:3px solid #9fb6ea;border-radius:14px;padding:10px 12px;margin-top:12px}
.consola h4{color:#1f4fa8}
.consola pre{font-size:12.4px;line-height:1.6;font-weight:700;white-space:pre-wrap}
.cadena{display:flex;align-items:center;gap:14px;margin-top:12px}
.pieza{text-align:center;font:800 15px/1.2 Inter;color:#3b2a8f}
.pieza .foto{width:150px;height:106px;border-radius:14px;overflow:hidden;border:4px solid #3b2a8f;margin:0 auto 6px;position:relative}
.pieza .foto img{width:100%;height:100%;object-fit:cover}
.pieza small{display:block;font:600 12.5px Inter;color:#5b4bb5}
.pieza.choco .foto img{filter:sepia(.55) saturate(1.7) brightness(.62) hue-rotate(-12deg)}
.pieza.choco .foto{border-color:#c62828}
.flecha-grande{font:900 44px Inter;color:#3b2a8f}
.apps .app{display:grid;grid-template-columns:92px 1fr;gap:12px;align-items:center;background:#fff;border:2px solid #c9d6ee;border-radius:14px;padding:8px;margin-bottom:10px}
.apps .app img{width:92px;height:70px;object-fit:cover;border-radius:10px}
.apps .app p{font:500 15px/1.3 Inter}.apps .app b{font-weight:800}
.tabla{width:100%;border-collapse:collapse;font-size:14px;margin-top:4px}
.tabla td{padding:5px 6px;border-bottom:1px solid #e3e8f4}.tabla td:first-child{font-family:"DejaVu Sans Mono",monospace;font-size:12.5px}
.tabla .pro{color:#c62828;font-weight:800}
.resumen{display:grid;grid-template-columns:290px 1fr 48px 1fr 48px 1fr 48px 430px;align-items:center;gap:8px;background:#fff;border:3px solid #c9d6ee;border-radius:18px;padding:12px 16px;margin-top:14px}
.resumen .rt{font:900 italic 34px Inter;color:#fff;background:#3b2a8f;border-radius:14px;padding:16px 18px;display:flex;align-items:center;gap:12px}
.bandera{width:34px;height:34px;background:repeating-conic-gradient(#fff 0 25%,#1d2433 0 50%) 0 0/12px 12px;border:2px solid #fff;border-radius:4px}
.term{text-align:center;font:800 16px/1.2 Inter;color:#3b2a8f;border:3px solid #c9d6ee;border-radius:14px;padding:8px}
.term img{width:100%;height:84px;object-fit:cover;border-radius:10px;margin-bottom:6px}
.term .pila{position:relative;height:84px;margin-bottom:6px}
.term .pila img{position:absolute;width:82%;height:72px}
.op{font:900 44px Inter;color:#3b2a8f;text-align:center}
.final{background:#3b2a8f;color:#fff;font:900 24px/1.25 Inter;text-align:center;border-radius:16px;padding:18px}
.creditos{font:500 11.5px/1.4 Inter;color:#53607a;margin-top:10px;padding:0 6px}
"""

PALABRAS_CLAVE = r"\b(public|private|protected|final|abstract|class|interface|extends|implements|return|new|this|throw|if|void|static)\b"
TIPOS = r"\b(String|List|ArrayList|Map|LinkedHashMap|PanDulce|Croissant|Decoracion|Prototipo|VitrinaPrototipos|Moneda|System|IllegalArgumentException|T)\b"


def resaltar(codigo, numerar=True):
    """Resalta palabras clave, tipos, cadenas y comentarios de Java, con números de línea."""
    salida = []
    for numero, linea in enumerate(codigo.split("\n"), 1):
        comentario = ""
        if "//" in linea:
            linea, comentario = linea.split("//", 1)
            comentario = f'<span class="cm">//{html.escape(comentario)}</span>'
        partes = re.split(r'("[^"]*")', linea)
        trozos = []
        for i, parte in enumerate(partes):
            if i % 2:
                trozos.append(f'<span class="st">{html.escape(parte)}</span>')
            else:
                t = html.escape(parte)
                t = re.sub(PALABRAS_CLAVE, r'<span class="kw">\1</span>', t)
                t = re.sub(TIPOS, r'<span class="ty">\1</span>', t)
                t = t.replace("@Override", '<span class="an">@Override</span>')
                trozos.append(t)
        prefijo = f'<span class="ln">{numero}</span>' if numerar else ""
        salida.append(prefijo + "".join(trozos) + comentario)
    return "\n".join(salida)


def foto(nombre):
    """URI de archivo de una fotografía local."""
    return (CARPETA_FOTOS / nombre).as_uri()


def flechas_svg(color, n=3):
    """Dibuja las flechas que salen del origen hacia 3 destinos."""
    ys = [35, 105, 175][:n]
    rutas = "".join(f'<path d="M2,105 C20,105 18,{y} 34,{y}" stroke="{color}" stroke-width="4" fill="none" marker-end="url(#p{color[1:]})"/>' for y in ys)
    return (f'<svg class="flechas" viewBox="0 0 40 210" width="40" height="210"><defs><marker id="p{color[1:]}" markerWidth="6" markerHeight="6" refX="4" refY="3" orient="auto">'
            f'<path d="M0,0 L6,3 L0,6 Z" fill="{color}"/></marker></defs>{rutas}</svg>')


def lista(items, clase):
    """Lista con marcas de verificación (ok) o tachas (no)."""
    simbolo = "✓" if clase == "ok" else "✕"
    return '<ul class="lista">' + "".join(f'<li><span class="{clase}">{simbolo}</span><span>{t}</span></li>' for t in items) + "</ul>"


def poster():
    """Construye el HTML completo de la infografía."""
    creditos = " · ".join(f"{html.escape(c['descripcion'])}: <b>{html.escape(c['autor'])}</b> ({html.escape(c['licencia'])})"
                          for n, c in CREDITOS.items() if n in (FOTO_LOTE, FOTO_PIEZAS, FOTO_CROISSANTS))
    h = f"""<!DOCTYPE html><html lang="es"><head><meta charset="utf-8"><title>Infografía · Prototype</title><style>{CSS}</style></head><body><div class="poster">

<div class="top"><div class="fondo" style="background-image:url('{foto(FOTO_LOTE)}')"></div>
  <div class="insignia"><img src="{foto(FOTO_CROISSANTS)}"><div><div class="t1">Patrones de Diseño</div><div class="t2">GoF</div><div class="t3">Cafetería The Bear</div></div></div>
  <div class="titulo"><h1>5. Prototype</h1><div><span class="pill">Patrón Creacional</span></div></div>
  <div class="objetivo"><h3><span class="diana"></span>Objetivo:</h3><p>Crear nuevas piezas de pan <b>copiando (clonando)</b> una pieza modelo ya configurada, en lugar de configurarlas desde cero.</p></div>
</div>

<div class="fila f2">
  <div class="card morado que"><div class="cab"><span class="ic">?</span>¿Qué es?</div>
    <p>Patrón creacional que permite crear nuevos objetos a partir de un <span class="mark">objeto existente (clon)</span>, conservando su estado y configuración, sin depender de su clase concreta.</p></div>

  <div class="card prob"><h3>Problema:<br>configuración costosa y repetida</h3>
    <div class="flujo"><div class="origen"><div class="caja"><div class="engrane"></div></div>Nueva configuración<br>por cada pieza</div>
      {flechas_svg("#d32f2f")}
      <div class="destinos">{"".join(f'<div class="destino"><img src="{foto(FOTO_PIEZAS)}">Pieza {x}</div>' for x in "ABC")}</div></div>
    {lista(["Se repite receta, gramaje y decoración.", "Configurar cada pieza es lento.", "Personalizar una puede alterar a las demás."], "no")}</div>

  <div class="card sol"><h3>Solución: Prototype</h3>
    <div class="flujo"><div class="origen"><div class="caja"><img src="{foto(FOTO_PIEZAS)}"></div>Pieza modelo<br>(prototipo)</div>
      {flechas_svg("#3b2a8f")}
      <div class="destinos">{"".join(f'<div class="destino"><img src="{foto(FOTO_PIEZAS)}">Clon {x}</div>' for x in "123")}</div></div>
    {lista(["Crea copias (clones) del modelo.", "Conserva el estado del original.", "Cada clon es independiente."], "ok")}</div>

  <div class="card morado"><div class="cab"><span class="ic">◇</span>Diagrama UML (simplificado)</div>
    <div class="uml">
      <div class="cl"><div class="n"><small>«interface»</small>Prototipo&lt;T&gt;</div><div class="m">+ clonar() : T</div></div>
      <svg width="300" height="46" viewBox="0 0 300 46"><path d="M150,2 L140,18 L160,18 Z" fill="#fff" stroke="#3b2a8f" stroke-width="3"/><path d="M150,18 V30 M150,30 H40 V46 M150,30 V46 M150,30 H260 V46" stroke="#3b2a8f" stroke-width="3" fill="none"/></svg>
      <div class="cl" style="min-width:0;width:100%"><div class="n"><small>«abstract»</small>PanDulce</div><div class="m" style="font-size:12.5px"># PanDulce(original) «copia profunda»</div></div>
      <svg width="300" height="34" viewBox="0 0 300 34"><path d="M150,2 L140,16 L160,16 Z" fill="#fff" stroke="#3b2a8f" stroke-width="3"/><path d="M150,16 V22 M150,22 H50 V34 M150,22 V34 M150,22 H250 V34" stroke="#3b2a8f" stroke-width="3" fill="none"/></svg>
      <div class="hijos">{"".join(f'<div class="cl"><div class="n">{c}</div><div class="m">+ clonar() : {c}</div></div>' for c in ["Croissant", "Concha", "Dona"])}</div>
    </div></div>
</div>

<div class="fila f3">
  <div class="card verde"><div class="cab"><span class="ic">✓</span>¿Cuándo usarlo?</div>
    {lista(["Cuando crear o <b>configurar</b> un objeto es costoso o complejo.", "Cuando necesitas <b>muchas instancias</b> con una configuración similar (lotes de pan).",
            "Cuando el cliente <b>no debe conocer</b> la clase concreta.", "Cuando se agregan modelos <b>en tiempo de ejecución</b> (pan de temporada)."], "ok")}</div>

  <div class="card" style="display:grid;grid-template-columns:minmax(0,1.6fr) minmax(0,1fr);gap:14px">
    <div><div class="cab azul" style="background:#1f4fa8"><span class="ic">&lt;/&gt;</span>Implementación en Java</div>
      <div class="ventana"><div class="barra"><i style="background:#ff5f57"></i><i style="background:#febc2e"></i><i style="background:#28c840"></i><span>Prototipo.java · PanDulce.java · Croissant.java</span></div>
      <pre>{resaltar(CODIGO_IMPLEMENTACION)}</pre></div></div>
    <div class="ambar" style="border-radius:14px;padding:12px;border:3px solid #ffe082"><div class="cab" style="background:#b26a00"><span class="ic">⚙</span>Paso a paso</div>
      <div class="pasos">
        <div class="paso"><span class="num">1</span><span>Definir la interfaz <code>Prototipo&lt;T&gt;</code> con el método <code>clonar()</code>.</span></div>
        <div class="paso"><span class="num">2</span><span>Escribir en <code>PanDulce</code> un <strong>constructor de copia</strong> que copie en profundidad lo mutable.</span></div>
        <div class="paso"><span class="num">3</span><span>Sobrescribir <code>clonar()</code> en cada clase concreta: <code>new Croissant(this)</code>.</span></div>
        <div class="paso"><span class="num">4</span><span>Registrar el modelo en <code>VitrinaPrototipos</code> y pedir clones por clave.</span></div>
        <div class="paso"><span class="num">5</span><span>Personalizar cada clon sin afectar al modelo ni al resto del lote.</span></div>
      </div></div>
  </div>

  <div style="display:flex;flex-direction:column;gap:14px">
    <div class="card verde"><div class="cab"><span class="ic">+</span>Ventajas</div>
      {lista(["Reduce el tiempo y costo de configurar piezas.", "Duplica objetos con su estado actual.", "El cliente no depende de clases concretas.", "Útil para muchas instancias similares."], "ok")}</div>
    <div class="card rojo"><div class="cab"><span class="ic">!</span>Limitaciones</div>
      {lista(["La copia profunda (objetos anidados) exige cuidado.", "Cada subclase debe implementar su <code>clonar()</code>.", "Referencias circulares son difíciles de clonar.", "Si no se documenta qué se copia, los clones confunden."], "no")}</div>
  </div>
</div>

<div class="fila f4">
  <div class="card ejemplo"><div class="cab"><span class="ic">▶</span>Ejemplo práctico: clonación de un croissant en la vitrina</div>
    <p class="sub">La vitrina guarda un croissant modelo; cada pedido recibe un clon con la misma configuración y solo se personaliza lo necesario.</p>
    <div class="ej-grid">
      <div class="ventana"><div class="barra"><i style="background:#ff5f57"></i><i style="background:#febc2e"></i><i style="background:#28c840"></i><span>VitrinaPrototipos.java</span></div><pre>{resaltar(CODIGO_EJEMPLO)}</pre></div>
      <div><div class="uso"><h4>Uso en la aplicación</h4><pre>{resaltar(CODIGO_USO, numerar=False)}</pre></div>
        <div class="consola"><h4>▣ Resultado (consola):</h4><pre>{html.escape(chr(10).join(RESULTADO_CONSOLA))}</pre></div></div>
    </div>
    <div class="cadena">
      <div class="pieza"><div class="foto"><img src="{foto(FOTO_CROISSANTS)}"></div>Prototipo<small>(croissant modelo)</small></div>
      <div class="flecha-grande">➜</div>
      <div class="pieza"><div class="foto"><img src="{foto(FOTO_CROISSANTS)}"></div>Clon 1<small>(misma configuración)</small></div>
      <div class="pieza choco"><div class="foto"><img src="{foto(FOTO_CROISSANTS)}"></div>Clon 2<small>(personalizado: chocolate)</small></div>
      <div style="flex:1;margin-left:8px"><table class="tabla">
        <tr><td>nombre, precio</td><td>Superficial (inmutables)</td></tr>
        <tr><td>gramos, minutos</td><td>Por valor (int)</td></tr>
        <tr><td>ingredientes</td><td class="pro">Copia PROFUNDA</td></tr>
        <tr><td>decoracion</td><td class="pro">Copia PROFUNDA</td></tr></table></div>
    </div>
  </div>

  <div class="card azul apps"><div class="cab" style="background:#1f4fa8"><span class="ic">◎</span>Aplicaciones reales</div>
    <div class="app"><img src="{foto(FOTO_LOTE)}"><p><b>Panadería:</b> hornear lotes idénticos a partir de una pieza modelo.</p></div>
    <div class="app"><img src="{foto(FOTO_CROISSANTS)}"><p><b>Menú de temporada:</b> registrar un modelo nuevo sin cambiar el código del cliente.</p></div>
    <div class="app"><img src="{foto(FOTO_PIEZAS)}"><p><b>Pedidos frecuentes:</b> copiar el pedido habitual de un cliente y ajustarlo.</p></div>
    <p style="font:500 14px/1.35 Inter;color:#53607a;margin-top:4px">También se usa en videojuegos (clonar enemigos), plantillas de documentos y perfiles de configuración.</p>
  </div>
</div>

<div class="resumen">
  <div class="rt"><span class="bandera"></span>En resumen…</div>
  <div class="term"><img src="{foto(FOTO_CROISSANTS)}">Pieza modelo<br>(prototipo)</div>
  <div class="op">+</div>
  <div class="term"><div class="pila"><img src="{foto(FOTO_PIEZAS)}" style="left:0;top:0"><img src="{foto(FOTO_PIEZAS)}" style="left:9%;top:6px"><img src="{foto(FOTO_PIEZAS)}" style="left:18%;top:12px"></div>Copias<br>(clones)</div>
  <div class="op">+</div>
  <div class="term"><img src="{foto(FOTO_LOTE)}">Misma configuración<br>(copia profunda)</div>
  <div class="op">=</div>
  <div class="final">Creación rápida e independiente de nuevas piezas mediante clonación</div>
</div>

<p class="creditos">Fotografías reales — {creditos}. Créditos completos en docs/infografia/fotos/CREDITOS.md. Código tomado del proyecto Cafetería The Bear (paquete com.thebear.cafeteria.prototipo); el resultado de consola es la salida real del fragmento mostrado.</p>
</div></body></html>"""
    return h


def buscar_navegador():
    """Devuelve la ruta de Chrome o Chromium, o termina con un mensaje claro."""
    for nombre in ("google-chrome", "chromium", "chromium-browser", "chrome"):
        ruta = shutil.which(nombre)
        if ruta:
            return ruta
    sys.exit("No se encontró Google Chrome ni Chromium para generar el PNG.")


def capturar(navegador, archivo_html, archivo_png):
    """Toma la captura del póster y recorta el espacio vacío inferior."""
    subprocess.run([navegador, "--headless=new", "--no-sandbox", "--disable-gpu", "--hide-scrollbars",
                    "--allow-file-access-from-files", f"--window-size={ANCHO},{ALTO_MAXIMO}",
                    "--virtual-time-budget=5000", f"--screenshot={archivo_png}", archivo_html.as_uri()],
                   check=True, capture_output=True)
    imagen = Image.open(archivo_png).convert("RGB")
    pixeles = imagen.load()
    alto = imagen.height
    while alto > 1 and all(pixeles[x, alto - 1] == FONDO for x in range(0, ANCHO, 20)):
        alto -= 1
    imagen.crop((0, 0, ANCHO, min(imagen.height, alto + 6))).save(archivo_png, optimize=True)
    return ANCHO, alto


def main():
    """Genera docs/infografia_patron.png."""
    archivo_html = CARPETA_FUENTES / "infografia_patron.html"
    archivo_html.write_text(poster(), encoding="utf-8")
    ancho, alto = capturar(buscar_navegador(), archivo_html, CARPETA_DOCS / "infografia_patron.png")
    archivo_html.unlink()      # el HTML intermedio usa rutas absolutas de esta máquina
    print(f"  ✔ docs/infografia_patron.png ({ancho}×{alto})")


if __name__ == "__main__":
    main()
