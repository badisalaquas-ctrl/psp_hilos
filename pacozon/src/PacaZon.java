import com.badlogic.gdx.*;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class PacaZon extends ApplicationAdapter {
    static final int SUELO = 66, ANCHO = 192, ALTO = 100, CAJA = 52;
    static class Caida {
        final Almacen.Tipo tipo;
        final int x = ThreadLocalRandom.current().nextInt(8, 901);
        float y = 540;
        Caida(Almacen.Tipo tipo) { this.tipo = tipo; }
    }

    final Almacen almacen = new Almacen();
    final ArrayList<Caida> paquetes = new ArrayList<>();
    final FitViewport vista = new FitViewport(960, 540);
    final Texture[] vidas = new Texture[4], carga = new Texture[6];
    final ArrayList<Texture> recursos = new ArrayList<>();
    Texture fondo, camioneta, normal, amarillo;
    SpriteBatch batch;
    BitmapFont letra;
    float x = 384, fin;
    int vida = 3, puntos;
    boolean jugando;

    java.util.Map<String,Texture> originales;
    Texture textura(String nombre) {
        if (originales.containsKey(nombre)) return originales.get(nombre);
        Texture t = new Texture(Gdx.files.internal("assets/" + nombre + ".png"));
        recursos.add(t);
        return t;
    }

    public void create() {
        batch = new SpriteBatch();
        originales = Sprites.leer();
        recursos.addAll(originales.values());
        letra = new BitmapFont();
        fondo = textura("ciudad");
        camioneta = textura("camioneta");
        normal = textura("paquete");
        amarillo = textura("amarillo");
        for (int i=0; i<4; i++) vidas[i] = textura("vida"+i);
        for (int i=0; i<6; i++) carga[i] = textura("almacen"+i);
    }

    public void resize(int w, int h) { vista.update(w,h,true); }

    void actualizar(float dt) {
        int dir = 0;
        if (Gdx.input.isKeyPressed(Keys.LEFT) || Gdx.input.isKeyPressed(Keys.A)) dir--;
        if (Gdx.input.isKeyPressed(Keys.RIGHT) || Gdx.input.isKeyPressed(Keys.D)) dir++;
        x = Math.max(0, Math.min(960-ANCHO, x + dir*730*dt));
        Almacen.Tipo nuevo = almacen.siguiente();
        if (nuevo != null) paquetes.add(new Caida(nuevo));
        var it = paquetes.iterator();
        while (it.hasNext()) {
            Caida p = it.next();
            p.y -= 184*dt;
            // El parabrisas queda por debajo del techo de la zona de carga.
            float techo = SUELO + (p.x + CAJA > x+68 ? ALTO : 52);
            if (p.y <= techo && p.x < x+ANCHO && p.x+CAJA > x) {
                puntos++;
                it.remove();
            } else if (p.y <= SUELO) {
                it.remove();
                if (--vida == 0) {
                    almacen.close();
                    System.out.println("Hilos terminados. Recogidos = "+puntos);
                    break;
                }
            }
        }
    }

    void texto(String s, float px, float py, float escala) {
        letra.getData().setScale(escala);
        letra.setColor(0.05f,0.07f,0.18f,1);
        letra.draw(batch,s,px+2,py-3);
        letra.setColor(1,0.94f,0.78f,1);
        letra.draw(batch,s,px,py);
    }

    public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), .05f);
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) { Gdx.app.exit(); return; }
        if (!jugando && Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            jugando = true;
            almacen.iniciar();
        }
        if (jugando && vida>0) actualizar(dt);
        ScreenUtils.clear(0.04f,0.05f,0.13f,1);
        vista.apply();
        batch.setProjectionMatrix(vista.getCamera().combined);
        batch.begin();
        batch.draw(fondo,0,0,960,540);
        for (Caida p : paquetes)
            batch.draw(p.tipo == Almacen.Tipo.NORMAL ? normal : amarillo,p.x,p.y,CAJA,CAJA);
        batch.draw(camioneta,Math.round(x),SUELO,ANCHO,ALTO);
        batch.draw(fondo,0,472,960,68,0,0,480,34,false,false);
        batch.draw(vidas[vida],12,474,256,64);
        texto("RECOGIDOS   "+puntos,303,518,2);
        texto("ALMACEN",597,513,1.3f);
        batch.draw(carga[almacen.cantidad()],692,482,256,48);
        if (!jugando) {
            texto("PacaZon",355,378,4);
            texto("ESPACIO para empezar",324,300,2);
            texto("Mueve la camioneta con A y D o las flechas",266,254,1.5f);
        } else if (vida==0) {
            texto("FIN DE PARTIDA",305,318,3);
            fin += dt;
            if (fin >= 1.6f) Gdx.app.exit();
        }
        batch.end();
    }

    public void dispose() {
        almacen.close();
        System.out.println("Vidas restantes = "+vida);
        recursos.forEach(Texture::dispose);
        letra.dispose();
        batch.dispose();
        System.out.println("Recursos liberados");
    }

    public static void main(String[] args) {
        var config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("PacaZon");
        config.setWindowedMode(960,540);
        config.disableAudio(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new PacaZon(),config);
    }
}
