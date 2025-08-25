package com.lojaonline.controller;

import com.lojaonline.model.Cliente;
import com.lojaonline.repository.ClienteRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController //---> Diz ao Spring que essa classe é um Controller REST.//
@RequestMapping("/api/clientes") //---> Define o prefixo base da URL para todos os métodos dentro dessa classe.//
public class ClienteController {
    @Autowired //---> O Spring faz a injeção de dependência automática. Isso significa que você não precisa criar new "ClienteRepository()" manualmente//
    private ClienteRepository clienteRepository;

    @GetMapping //---> Retorna a lista em formato JSON.//
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    //---> Responde a GET "/api/clientes/{id}".//
    @GetMapping("/{id}") 
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) { //---> "@PathVariable" Long id pega o id da URL.//
        return clienteRepository.findById(id) //---> "findById(id)" retorna um Optional<Cliente>.//
                .map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); //---> 200 OK. 404 Not Found.//
    }

     //Responde a "POST /api/clientes".//
    @PostMapping 
    public Cliente criar(@Valid @RequestBody Cliente cliente) { //---> "@RequestBody" diz que o cliente vem no corpo da requisição (em JSON).//
        return clienteRepository.save(cliente); //"@Valid" ativa as validações (ex: e-mail não pode ser vazio, etc).//
    } //"save(cliente)" salva no banco e retorna o cliente salvo.//

    //Responde a PUT /api/clientes/{id}//   //Busca o cliente pelo id: Se achar ele atualiza os campos com os novos dados e salva. Se não 404 NOT FOUND//
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> atualizar(@PathVariable Long id, @Valid @RequestBody Cliente novo) {
        return clienteRepository.findById(id)
                .map(cliente -> {
                    cliente.setNome(novo.getNome());
                    cliente.setEmail(novo.getEmail());
                    cliente.setTelefone(novo.getTelefone());
                    cliente.setEndereco(novo.getEndereco());
                    return ResponseEntity.ok(clienteRepository.save(cliente));
                }).orElse(ResponseEntity.notFound().build());
    }

    //Responde a DELETE /api/clientes/{id}.// //Busca o cliente pelo id: Se achar ele deleta e retorna 204 No Content (sem corpo). Se não achar ele devolve 404 Not Found.//
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        return clienteRepository.findById(id)
                .map(cliente -> {
                    clienteRepository.delete(cliente);
                    return ResponseEntity.noContent().<Void>build();
                }).orElse(ResponseEntity.notFound().build());
    }
}

//@RestController → define que é um controlador REST (responde com JSON).//

//@RequestMapping("/api/clientes") → todas as rotas começam com esse caminho.//

//@Autowired → injeta o repositório automaticamente.//

//Métodos HTTP implementados://

//GET /api/clientes → lista todos//

//GET /api/clientes/{id} → busca por ID//

//POST /api/clientes → cria cliente//

//PUT /api/clientes/{id} → atualiza cliente//

//DELETE /api/clientes/{id} → remove cliente//