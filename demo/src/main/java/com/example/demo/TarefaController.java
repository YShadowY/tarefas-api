package com.example.demo;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tarefas")
public class TarefaController {

  private final TarefaRepository repo;

  public TarefaController(TarefaRepository repo) { this.repo = repo; }

  // CREATE
  @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Tarefa> criar(@Valid @RequestBody Tarefa body) {
    Tarefa salvo = repo.save(body);
    return ResponseEntity.created(URI.create("/api/tarefas/" + salvo.getId())).body(salvo);
  }

  // READ ALL
  @GetMapping
  public List<Tarefa> listar() { return repo.findAll(); }

  // READ ONE
@GetMapping("/{id}")
public ResponseEntity<Tarefa> buscar(@PathVariable Long id) {
  return repo.findById(id)
      .map(ResponseEntity::ok)
      .orElseGet(() -> ResponseEntity.notFound().<Tarefa>build()); // 👈
}

  // UPDATE
@PutMapping(value="/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
public ResponseEntity<Tarefa> atualizar(@PathVariable Long id, @Valid @RequestBody Tarefa body) {
  return repo.findById(id).map(t -> {
    t.setNome(body.getNome());
    t.setDataEntrega(body.getDataEntrega());
    t.setResponsavel(body.getResponsavel());
    return ResponseEntity.ok(repo.save(t));
  }).orElseGet(() -> ResponseEntity.notFound().<Tarefa>build());   // 👈
}

  // DELETE
@DeleteMapping("/{id}")
public ResponseEntity<Void> remover(@PathVariable Long id) {
  return repo.findById(id)
      .map(t -> {
        repo.delete(t);
        return ResponseEntity.noContent().<Void>build();   // força Void aqui
      })
      .orElseGet(() -> ResponseEntity.notFound().<Void>build()); // e aqui também
}


  // DEBUG: eco p/ confirmar que o JSON chega
  @PostMapping("/echo")
  public Map<String,Object> echo(@RequestBody Map<String,Object> body) { return body; }
}
