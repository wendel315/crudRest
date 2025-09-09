package com.example.CrudRest.controller;

import com.example.CrudRest.model.Venda;
import com.example.CrudRest.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/vendas")
public class VendaController {

    @Autowired
    private VendaRepository vendaRepository;

    @GetMapping
    public List<Venda> listar() {
        return vendaRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venda> buscarPorId(@PathVariable Long id) {
        return vendaRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Venda> criar(@RequestBody Venda venda) {
        Venda novaVenda = vendaRepository.save(venda);
        return new ResponseEntity<>(novaVenda, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Venda> atualizar(@PathVariable Long id, @RequestBody Venda venda) {
        return vendaRepository.findById(id)
                .map(record -> {
                    record.setCliente(venda.getCliente());
                    record.setFuncionario(venda.getFuncionario());
                    record.setDataVenda(venda.getDataVenda());
                    record.setValorTotal(venda.getValorTotal());
                    Venda atualizada = vendaRepository.save(record);
                    return ResponseEntity.ok(atualizada);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletar(@PathVariable Long id) {
        return vendaRepository.findById(id)
                .map(record -> {
                    vendaRepository.deleteById(id);
                    return ResponseEntity.noContent().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}