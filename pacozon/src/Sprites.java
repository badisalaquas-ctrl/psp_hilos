import java.io.*;
import java.util.*;
import java.util.zip.*;
import com.badlogic.gdx.graphics.*;

// Reconoce las barras por sus zonas coloreadas y recorta el margen transparente.
final class Sprites {
    static Map<String,Texture> leer() {
        Map<String,Texture> sprites = new HashMap<>();
        File archivo = new File("sprites.zip");
        if (!archivo.isFile()) return sprites;
        try (ZipInputStream zip = new ZipInputStream(new FileInputStream(archivo))) {
            ZipEntry entrada;
            while ((entrada = zip.getNextEntry()) != null) {
                String ruta = entrada.getName().toLowerCase(Locale.ROOT);
                if (!ruta.endsWith(".png") || ruta.contains("__macosx") || ruta.contains("._")) continue;
                byte[] datos = zip.readNBytes(16000000);
                Pixmap p = new Pixmap(datos,0,datos.length);
                try { clasificar(p,sprites); }
                finally { p.dispose(); }
            }
        } catch (Exception e) {
            System.err.println("Error al leer sprites.zip " + e);
        }
        System.out.println("Sprites importados " + sprites.keySet());
        return sprites;
    }

    private static void clasificar(Pixmap p, Map<String,Texture> sprites) {
        int w=p.getWidth(), h=p.getHeight();
        int izq=w, der=-1, arriba=h, abajo=-1, azul=0, oro=0, total=0;
        int[] zonas = new int[h==32 ? 3 : 5];
        for (int y=0;y<h;y++) for (int x=0;x<w;x++) {
            int color=p.getPixel(x,y);
            if ((color&255)<100) continue;
            int r=color>>>24, g=color>>>16&255, b=color>>>8&255;
            izq=Math.min(izq,x);
            der=Math.max(der,x);
            arriba=Math.min(arriba,y);
            abajo=Math.max(abajo,y);
            total++;
            if (b>r+30) azul++;
            if (r>210 && g>155 && b<90) oro++;
            if (r>160 && b<100 && (h==32 ? g<85 : g>75))
                zonas[x*zonas.length/w]++;
        }
        if (total==0) return;
        String nombre;
        Texture textura;
        if (w==128 && (h==32 || h==24)) {
            long llenos=Arrays.stream(zonas).filter(n -> n>=6).count();
            nombre=(h==32 ? "vida" : "almacen")+llenos;
            textura=new Texture(p);
        } else if (w>=256 && h>=256) {
            nombre=azul>total/8 ? "camioneta" : oro>total/5 ? "amarillo" : "paquete";
            Pixmap recorte=new Pixmap(der-izq+1,abajo-arriba+1,Pixmap.Format.RGBA8888);
            recorte.drawPixmap(p,-izq,-arriba);
            textura=new Texture(recorte);
            recorte.dispose();
            textura.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
        } else return;
        Texture anterior=sprites.put(nombre,textura);
        if (anterior!=null) anterior.dispose();
    }
}
