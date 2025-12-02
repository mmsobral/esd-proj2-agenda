package webrun;

import app.Evento;
import esd.ListaSequencial;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.InvalidParameterException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import app.App;

@RestController
@RequestMapping("agenda")
public class EsdController {

    private App app = new App();
    record EventoId(int id) {}

    @PostMapping("/{usuario}")
    ResponseEntity<EventoId> novo_evento(@PathVariable("usuario") String usuario, @RequestBody Evento evento) {
        ResponseEntity<EventoId> result;

        try {
            int id = app.adiciona_evento(usuario, evento);
            result = new ResponseEntity<>(new EventoId(id), HttpStatus.OK);
        } catch (Exception e) {
            result = new ResponseEntity<>(new EventoId(-1), HttpStatus.BAD_REQUEST);
        }

        return result;
    }

    @GetMapping("/{usuario}")
    List<Evento> todos_eventos(@PathVariable("usuario") String usuario,
                               @RequestParam(name="inicio", required=false)
                               @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
                               @RequestParam(name="fim", required=false)
                               @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        ListaSequencial<Evento> l_ev;
        if (inicio == null && fim == null) {
            l_ev = app.eventos(usuario);
        } else if (inicio == null){
            l_ev = app.lista_eventos_anteriores(usuario, fim);
        } else if (fim == null) {
            l_ev = app.lista_eventos_posteriores(usuario, inicio);
        } else {
            l_ev = app.lista_eventos(usuario, inicio, fim);
        }
        ArrayList<Evento> result = new ArrayList<>();

        for (int j=0; j < l_ev.comprimento(); j++) {
            result.add(l_ev.obtem(j));
        }

        return result;
    }

    @GetMapping("/{usuario}/{id:\\d+}")
    ResponseEntity<Evento> obtem_evento(@PathVariable("usuario") String usuario, @PathVariable("id") int id) {
        ResponseEntity<Evento> r;

        try {
            r = new ResponseEntity<>(app.obtem_evento(usuario, id), HttpStatus.OK);
        }catch (InvalidParameterException e) {
            r = new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return r;
    }

    @PutMapping("/{usuario}/{id:\\d+}")
    void edita_evento(@PathVariable("usuario") String usuario, @PathVariable("id") int id, @RequestBody Evento evento) {

        app.edita_evento(usuario, evento);
    }

    @DeleteMapping("/{usuario}/{id:\\d+}")
    ResponseEntity<Evento> remove_evento(@PathVariable("usuario") String usuario, @PathVariable("id") int id) {
        ResponseEntity<Evento> r;

        try {
            r = new ResponseEntity<>(app.remove_evento(usuario, id), HttpStatus.OK);
        }catch (InvalidParameterException e) {
            r = new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return r;
    }

    record Horario(String data_horario) {

    }
    @GetMapping("/{usuario}/sugestao")
    ResponseEntity<Horario> procura_horario(@PathVariable("usuario") String usuario,
                                            @RequestParam(name="inicio")
                                           @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
                                           @RequestParam(name="fim")
                                           @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
                                           @RequestParam int duracao) {
        ResponseEntity<Horario> result;

        LocalDateTime data_horario = app.procura_horario(usuario, inicio, fim, duracao);
        if (data_horario == null) {
            result = new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } else {
            result = new ResponseEntity<>(new Horario(data_horario.toString()), HttpStatus.OK);
        }

        return result;
    }
}
