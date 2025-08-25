package com.lojaonline.controller;

import com.lojaonline.model.Pedido;
import com.lojaonline.model.Produto;
import com.lojaonline.repository.PedidoRepository;
import com.lojaonline.repository.ProdutoRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @GetMapping
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Pedido criar(@Valid @RequestBody Pedido pedido) {
        // calcula valor total
        double total = pedido.getProdutos().stream()
                .mapToDouble(Produto::getPreco).sum();
        pedido.setValorTotal(total);
        return pedidoRepository.save(pedido);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pedido> atualizar(@PathVariable Long id, @Valid @RequestBody Pedido novo) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    pedido.setCliente(novo.getCliente());
                    pedido.setProdutos(novo.getProdutos());
                    double total = novo.getProdutos().stream().mapToDouble(Produto::getPreco).sum();
                    pedido.setValorTotal(total);
                    return ResponseEntity.ok(pedidoRepository.save(pedido));
                }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        return pedidoRepository.findById(id)
                .map(pedido -> {
                    pedidoRepository.delete(pedido);
                    return ResponseEntity.noContent().<Void>build();
                }).orElse(ResponseEntity.notFound().build());
    }
}