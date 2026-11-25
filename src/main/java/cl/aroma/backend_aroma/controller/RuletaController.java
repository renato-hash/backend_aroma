package cl.aroma.backend_aroma.controller;

import cl.aroma.backend_aroma.entity.CuponRuleta;
import cl.aroma.backend_aroma.repository.CuponRuletaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/ruleta")
public class RuletaController {

    private final CuponRuletaRepository cuponRepository;

    public RuletaController(CuponRuletaRepository cuponRepository) {
        this.cuponRepository = cuponRepository;
    }

    @GetMapping("/estado")
    public ResponseEntity<?> obtenerEstado(@RequestParam String email) {
        return cuponRepository.findByUsuarioEmailIgnoreCase(email.trim())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok(Map.of("participo", false)));
    }

    @PostMapping("/girar")
    public ResponseEntity<?> registrarGiro(@RequestBody Map<String, Object> body) {
        String email = String.valueOf(body.getOrDefault("email", "")).trim().toLowerCase();
        if (email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El correo es obligatorio."));
        }

        Optional<CuponRuleta> existente = cuponRepository.findByUsuarioEmailIgnoreCase(email);
        if (existente.isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Este correo ya participó en la ruleta."));
        }

        CuponRuleta cupon = new CuponRuleta();
        cupon.setUsuarioEmail(email);
        cupon.setCodigo(body.get("codigo") != null ? String.valueOf(body.get("codigo")).toUpperCase() : null);
        cupon.setTexto(String.valueOf(body.getOrDefault("texto", "")));
        cupon.setTipo(String.valueOf(body.getOrDefault("tipo", "nada")));
        cupon.setValor(body.get("valor") instanceof Number ? ((Number) body.get("valor")).intValue() : 0);
        cupon.setUsado(false);

        CuponRuleta guardado = cuponRepository.save(cupon);
        return ResponseEntity.ok(guardado);
    }

    @PostMapping("/validar")
    public ResponseEntity<?> validarCupon(@RequestBody Map<String, String> body) {
        String codigo = body.getOrDefault("codigo", "").trim().toUpperCase();
        String email = body.getOrDefault("email", "").trim().toLowerCase();

        Optional<CuponRuleta> opt = cuponRepository.findByCodigoIgnoreCase(codigo);
        if (opt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "El código ingresado no existe."));
        }

        CuponRuleta cupon = opt.get();
        if (!cupon.getUsuarioEmail().equalsIgnoreCase(email)) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Este cupón pertenece a otra cuenta."));
        }

        if (Boolean.TRUE.equals(cupon.getUsado())) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Este cupón ya fue utilizado."));
        }

        return ResponseEntity.ok(cupon);
    }
}