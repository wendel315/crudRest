package com.example.CrudRest;

import com.example.CrudRest.model.Produto;
import com.example.CrudRest.repository.ProdutoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        produtoRepository.deleteAll();
    }

    @Test
    void deveCriarUmProduto() throws Exception {
        Produto produto = new Produto(null, "Notebook", 4500.00, 10);

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Notebook"))
                .andExpect(jsonPath("$.preco").value(4500.00));
    }

    @Test
    void deveListarTodosOsProdutos() throws Exception {
        produtoRepository.save(new Produto(null, "Mouse", 80.00, 50));

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Mouse"));
    }

    @Test
    void deveBuscarProdutoPorId() throws Exception {
        Produto produto = produtoRepository.save(new Produto(null, "Teclado", 250.00, 30));

        mockMvc.perform(get("/produtos/" + produto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(produto.getId()));
    }

    @Test
    void deveAtualizarUmProduto() throws Exception {
        Produto produto = produtoRepository.save(new Produto(null, "Monitor", 1200.00, 15));
        Produto produtoAtualizado = new Produto(produto.getId(), "Monitor Ultrawide", 1800.00, 10);

        mockMvc.perform(put("/produtos/" + produto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(produtoAtualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Monitor Ultrawide"));
    }

    @Test
    void deveDeletarUmProduto() throws Exception {
        Produto produto = produtoRepository.save(new Produto(null, "Webcam", 350.00, 25));

        mockMvc.perform(delete("/produtos/" + produto.getId()))
                .andExpect(status().isNoContent());
    }
}