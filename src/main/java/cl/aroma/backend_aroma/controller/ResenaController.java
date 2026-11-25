package cl.aroma.backend_aroma.controller;

import cl.aroma.backend_aroma.entity.Pedido;
import cl.aroma.backend_aroma.entity.Resena;
import cl.aroma.backend_aroma.repository.PedidoRepository;
import cl.aroma.backend_aroma.repository.ResenaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {

    private final ResenaRepository resenaRepository;
    private final PedidoRepository pedidoRepository;

    public ResenaController(ResenaRepository resenaRepository, PedidoRepository pedidoRepository) {
        this.resenaRepository = resenaRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @GetMapping("/producto/{productoId}")
    public List<Resena> listarPorProducto(@PathVariable Long productoId) {
        return resenaRepository.findByProductoIdOrderByIdDesc(productoId);
    }

    @PostMapping
    public ResponseEntity<?> crearResena(@RequestBody Map<String, Object> body) {
        Object prodObj = body.get("productoId");
        Long productoId = prodObj instanceof Number ? ((Number) prodObj).longValue() : null;
        String email = String.valueOf(body.getOrDefault("email", "")).trim().toLowerCase();
        String comentario = String.valueOf(body.getOrDefault("comentario", "")).trim();

        if (productoId == null || email.isBlank() || comentario.length() < 10) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Datos de reseña incompletos."));
        }

        if (resenaRepository.existsByProductoIdAndEmailIgnoreCase(productoId, email)) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Ya publicaste una reseña para este perfume."));
        }

        List<Pedido> todosPedidos = pedidoRepository.findAllByOrderByIdDesc();
        boolean comproProducto = todosPedidos.stream().anyMatch(p ->
                p.getEmailCliente() != null &&
                p.getEmailCliente().equalsIgnoreCase(email) &&
                p.getProductos().stream().anyMatch(d -> productoId.equals(d.getProductoId()))
        );

        Resena resena = new Resena();
        resena.setProductoId(productoId);
        resena.setAutor(String.valueOf(body.getOrDefault("autor", "Cliente")));
        resena.setEmail(email);
        resena.setCalificacion(body.get("calificacion") instanceof Number ? ((Number) body.get("calificacion")).intValue() : 5);
        resena.setDuracion(String.valueOf(body.getOrDefault("duracion", "Moderada")));
        resena.setEstela(String.valueOf(body.getOrDefault("estela", "Moderada")));
        resena.setComentario(comentario);
        resena.setCompraVerificada(comproProducto);
        resena.setFecha(String.valueOf(body.getOrDefault("fecha", "")));

        Resena guardada = resenaRepository.save(resena);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarResena(@PathVariable Long id, @RequestParam String email) {
        return resenaRepository.findById(id)
                .<ResponseEntity<?>>map(r -> {
                    if (!r.getEmail().equalsIgnoreCase(email.trim())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("mensaje", "No autorizado."));
                    }
                    resenaRepository.delete(r);
                    return ResponseEntity.ok(Map.of("mensaje", "Reseña eliminada."));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}