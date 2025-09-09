package com.example.CrudRest;

import com.example.CrudRest.model.Fornecedor;
import com.example.CrudRest.repository.FornecedorRepository;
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
public class FornecedorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        fornecedorRepository.deleteAll();
    }

    @Test
    void deveCriarUmFornecedor() throws Exception {
        Fornecedor fornecedor = new Fornecedor(null, "Fornecedor A", "12345678000199");

        mockMvc.perform(post("/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fornecedor)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Fornecedor A"))
                .andExpect(jsonPath("$.cnpj").value("12345678000199"));
    }

    @Test
    void deveListarTodosOsFornecedores() throws Exception {
        fornecedorRepository.save(new Fornecedor(null, "Fornecedor B", "98765432000199"));

        mockMvc.perform(get("/fornecedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Fornecedor B"));
    }

    @Test
    void deveBuscarFornecedorPorId() throws Exception {
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(null, "Fornecedor C", "11223344000199"));

        mockMvc.perform(get("/fornecedores/" + fornecedor.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(fornecedor.getId()));
    }

    @Test
    void deveAtualizarUmFornecedor() throws Exception {
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(null, "Fornecedor D", "55667788000199"));
        Fornecedor fornecedorAtualizado = new Fornecedor(fornecedor.getId(), "Fornecedor D Ltda", "55667788000199");

        mockMvc.perform(put("/fornecedores/" + fornecedor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(fornecedorAtualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Fornecedor D Ltda"));
    }

    @Test
    void deveDeletarUmFornecedor() throws Exception {
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(null, "Fornecedor E", "99887766000199"));

        mockMvc.perform(delete("/fornecedores/" + fornecedor.getId()))
                .andExpect(status().isNoContent());
    }
}