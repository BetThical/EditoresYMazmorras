package usc.etse.editoresymazmorras.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usc.etse.editoresymazmorras.dto.*;
import usc.etse.editoresymazmorras.model.*;
import usc.etse.editoresymazmorras.repository.*;
import usc.etse.editoresymazmorras.service.MazmorraService;
import usc.etse.editoresymazmorras.exception.NoAutenticadoException;
import usc.etse.editoresymazmorras.exception.NoEncontradoException;
import usc.etse.editoresymazmorras.exception.PeticionInvalidaException;

@Service
public class JuegoService {
    private final JuegoRepository juegos;
    private final ElementoJuegoRepository elementosjuegos;
    private final CofreJuegoRepository cofresjuegos;
    private final JugadorRepository jugadores;
    private final MazmorraService mazmorraService;
    public JuegoService(JuegoRepository juegos, ElementoJuegoRepository elementosjuegos, CofreJuegoRepository cofresjuegos, JugadorRepository jugadores, MazmorraService mazmorraService){
        this.juegos=juegos;
        this.elementosjuegos=elementosjuegos;
        this.cofresjuegos=cofresjuegos;
        this.jugadores=jugadores;
        this.mazmorraService=mazmorraService;
    }
    @Transactional
    public JuegoDetalleDTO anadirJuego(JuegoInicioDTO body) {
        Juego j = new Juego();
        j.setMazmorra(body.mazmorra());
        j=juegos.save(j);
        MazmorraDetalleDTO detalle=mazmorraService.detalle(j.getMazmorra());
        List<CeldaJuegoDTO> dtoceldas=new ArrayList<>();
        for (CeldaDTO celda:detalle.celdas()){
            ElementoJuego e =new ElementoJuego();
            e.setJuego(j.getId());
            e.setPlanta(celda.planta());
            e.setTipo(celda.tipo());
            e.setPosx(celda.x());
            e.setPosy(celda.y());
            if(celda.tipo().equals(TipoElemento.ZOMBI)){
                e.setSalud(Integer.valueOf(5));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINA)){
                e.setSalud(Integer.valueOf(10));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJO)){
                e.setSalud(Integer.valueOf(3));
            }
            else if(celda.tipo().equals(TipoElemento.ZOMBIBRONCE)){
                e.setSalud(Integer.valueOf(10));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINABRONCE)){
                e.setSalud(Integer.valueOf(20));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJOBRONCE)){
                e.setSalud(Integer.valueOf(6));
            }
            else if(celda.tipo().equals(TipoElemento.ZOMBIPLATA)){
                e.setSalud(Integer.valueOf(20));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINAPLATA)){
                e.setSalud(Integer.valueOf(40));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJOPLATA)){
                e.setSalud(Integer.valueOf(12));
            }
            else if(celda.tipo().equals(TipoElemento.ZOMBIORO)){
                e.setSalud(Integer.valueOf(40));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINAORO)){
                e.setSalud(Integer.valueOf(80));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJOORO)){
                e.setSalud(Integer.valueOf(24));
            }
            else{
                e.setSalud(Integer.valueOf(1000000));
            }
            e=elementosjuegos.save(e);
            List<String> objetos=new ArrayList<>();
            if((celda.tipo().equals(TipoElemento.COFRE))){
                Cofre cofre= mazmorraService.cofreElemento(new ElementoMazmorraId(j.getMazmorra(),celda.x(),celda.y(),celda.planta()));
                CofreJuego cofrejuego=new CofreJuego();
                cofrejuego.setObjetos(cofre.getObjetos().clone());
                cofrejuego.setId(e.getId());
                cofrejuego.setJuego(e.getJuego());
                cofrejuego=cofresjuegos.save(cofrejuego);
                objetos=List.of(cofrejuego.getObjetos());
            }
            dtoceldas.add(new CeldaJuegoDTO(e.getId(),e.getSalud(),e.getPosx(),e.getPosy(),e.getPlanta(),e.getTipo(),objetos));
        }
        Jugador jugador=new Jugador();
        JugadorId jugadorid=new JugadorId();
        jugadorid.setUsuario(body.usuario());
        jugadorid.setJuego(j.getId());
        jugador.setSalud(20);
        jugador.setPosx(0);
        jugador.setPosy(0);
        jugador.setPlanta(0);
        jugador.setSaludmax(20);
        jugador.setAtaque(1);
        jugador.setUltimaaccionintentada(TipoAccion.NADA);
        jugador=jugadores.save(jugador);
        return new JuegoDetalleDTO(j.getId(),j.getMazmorra(),jugador.getId().getUsuario(),dtoceldas);
    }

    @Transactional
    public JuegoDetalleDTO detalleJuego(Long idjuego) {
        Juego j=juegos.findById(idjuego);
        for (CeldaDTO celda:detalle.celdas()){
            ElementoJuego e =new ElementoJuego();
            e.setJuego(j.getId());
            e.setPlanta(celda.planta());
            e.setTipo(celda.tipo());
            e.setPosx(celda.x());
            e.setPosy(celda.y());
            if(celda.tipo().equals(TipoElemento.ZOMBI)){
                e.setSalud(Integer.valueOf(5));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINA)){
                e.setSalud(Integer.valueOf(10));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJO)){
                e.setSalud(Integer.valueOf(3));
            }
            else if(celda.tipo().equals(TipoElemento.ZOMBIBRONCE)){
                e.setSalud(Integer.valueOf(10));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINABRONCE)){
                e.setSalud(Integer.valueOf(20));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJOBRONCE)){
                e.setSalud(Integer.valueOf(6));
            }
            else if(celda.tipo().equals(TipoElemento.ZOMBIPLATA)){
                e.setSalud(Integer.valueOf(20));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINAPLATA)){
                e.setSalud(Integer.valueOf(40));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJOPLATA)){
                e.setSalud(Integer.valueOf(12));
            }
            else if(celda.tipo().equals(TipoElemento.ZOMBIORO)){
                e.setSalud(Integer.valueOf(40));
            }
            else if(celda.tipo().equals(TipoElemento.GELATINAORO)){
                e.setSalud(Integer.valueOf(80));
            }
            else if(celda.tipo().equals(TipoElemento.BRUJOORO)){
                e.setSalud(Integer.valueOf(24));
            }
            else{
                e.setSalud(Integer.valueOf(1000000));
            }
            e=elementosjuegos.save(e);
            List<String> objetos=new ArrayList<>();
            if((celda.tipo().equals(TipoElemento.COFRE))){
                Cofre cofre= mazmorraService.cofreElemento(new ElementoMazmorraId(j.getMazmorra(),celda.x(),celda.y(),celda.planta()));
                CofreJuego cofrejuego=new CofreJuego();
                cofrejuego.setObjetos(cofre.getObjetos().clone());
                cofrejuego.setId(e.getId());
                cofrejuego.setJuego(e.getJuego());
                cofrejuego=cofresjuegos.save(cofrejuego);
                objetos=List.of(cofrejuego.getObjetos());
            }
            dtoceldas.add(new CeldaJuegoDTO(e.getId(),e.getSalud(),e.getPosx(),e.getPosy(),e.getPlanta(),e.getTipo(),objetos));
        }
        Jugador jugador=new Jugador();
        JugadorId jugadorid=new JugadorId();
        jugadorid.setUsuario(body.usuario());
        jugadorid.setJuego(j.getId());
        jugador.setSalud(20);
        jugador.setPosx(0);
        jugador.setPosy(0);
        jugador.setPlanta(0);
        jugador.setSaludmax(20);
        jugador.setAtaque(1);
        jugador.setUltimaaccionintentada(TipoAccion.NADA);
        jugador=jugadores.save(jugador);
        return new JuegoDetalleDTO(j.getId(),j.getMazmorra(),jugador.getId().getUsuario(),dtoceldas);
    }
}
