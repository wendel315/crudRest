package com.example.CrudRest;

import com.example.CrudRest.model.Funcionario;
import com.example.CrudRest.repository.FuncionarioRepository;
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
public class FuncionarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        funcionarioRepository.deleteAll();
    }

    @Test
    void deveCriarUmFuncionario() throws Exception {
        Funcionario funcionario = new Funcionario(null, "Carlos", "Gerente");

        mockMvc.perform(post("/funcionarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(funcionario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Carlos"))
                .andExpect(jsonPath("$.cargo").value("Gerente"));
    }

    @Test
    void deveListarTodosOsFuncionarios() throws Exception {
        funcionarioRepository.save(new Funcionario(null, "Bia", "Analista"));

        mockMvc.perform(get("/funcionarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Bia"));
    }

    @Test
    void deveBuscarFuncionarioPorId() throws Exception {
        Funcionario funcionario = funcionarioRepository.save(new Funcionario(null, "Daniel", "Estagiário"));

        mockMvc.perform(get("/funcionarios/" + funcionario.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(funcionario.getId()));
    }

    @Test
    void deveAtualizarUmFuncionario() throws Exception {
        Funcionario funcionario = funcionarioRepository.save(new Funcionario(null, "Eduardo", "Líder Técnico"));
        Funcionario funcionarioAtualizado = new Funcionario(funcionario.getId(), "Eduardo Silva", "Arquiteto");

        mockMvc.perform(put("/funcionarios/" + funcionario.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(funcionarioAtualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Eduardo Silva"));
    }

    @Test
    void deveDeletarUmFuncionario() throws Exception {
        Funcionario funcionario = funcionarioRepository.save(new Funcionario(null, "Fernanda", "PO"));

        mockMvc.perform(delete("/funcionarios/" + funcionario.getId()))
                .andExpect(status().isNoContent());
    }
}