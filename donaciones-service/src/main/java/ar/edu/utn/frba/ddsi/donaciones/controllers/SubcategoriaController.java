package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.subcategorias.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/donaciones-service/categorias/{categoriaId}/subcategorias")
public class SubcategoriaController {

    private final SubcategoriaService subcategoriaService;

    public SubcategoriaController(SubcategoriaService subcategoriaService) {
        this.subcategoriaService = subcategoriaService;
    }

    // GET /donaciones-service/categorias/{categoriaId}/subcategorias
    @GetMapping
    public ResponseEntity<?> obtenerTodasPorCategoria(@PathVariable Long categoriaId) {
        try {
            List<Subcategoria> subcategorias = subcategoriaService.obtenerPorCategoria(categoriaId);
            return ResponseEntity.ok(subcategorias);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /donaciones-service/categorias/{categoriaId}/subcategorias/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorIdYCategoria(@PathVariable Long categoriaId, @PathVariable Long id) {
        try {
            Subcategoria subcategoria = subcategoriaService.obtenerPorIdYCategoria(id, categoriaId);
            return ResponseEntity.ok(subcategoria);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // POST /donaciones-service/categorias/{categoriaId}/subcategorias
    @PostMapping
    public ResponseEntity<?> crear(@PathVariable Long categoriaId, @RequestBody Subcategoria subcategoria) {
        try {
            Subcategoria nuevaSubcategoria = subcategoriaService.crear(categoriaId, subcategoria);
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevaSubcategoria);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PUT /donaciones-service/categorias/{categoriaId}/subcategorias/{id}
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long categoriaId, @PathVariable Long id, @RequestBody Subcategoria subcategoria) {
        try {
            Subcategoria subcategoriaActualizada = subcategoriaService.actualizar(id, categoriaId, subcategoria);
            return ResponseEntity.ok(subcategoriaActualizada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // DELETE /donaciones-service/categorias/{categoriaId}/subcategorias/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long categoriaId, @PathVariable Long id) {
        try {
            subcategoriaService.eliminar(id, categoriaId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IllegalStateException e) {
            // La usan donaciones o necesidades: 409 con el motivo en lugar del 500 de la base de datos
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}

