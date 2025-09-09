package com.example.CrudRest;

import com.example.CrudRest.model.Cliente;
import com.example.CrudRest.model.Funcionario;
import com.example.CrudRest.model.Venda;
import com.example.CrudRest.repository.ClienteRepository;
import com.example.CrudRest.repository.FuncionarioRepository;
import com.example.CrudRest.repository.VendaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class VendaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Cliente cliente;
    private Funcionario funcionario;

    @BeforeEach
    void setUp() {
        vendaRepository.deleteAll();
        clienteRepository.deleteAll();
        funcionarioRepository.deleteAll();

        cliente = clienteRepository.save(new Cliente(null, "Cliente Teste", "cliente@teste.com"));
        funcionario = funcionarioRepository.save(new Funcionario(null, "Funcionario Teste", "Vendedor"));
    }

    @Test
    void deveCriarUmaVenda() throws Exception {
        Venda venda = new Venda(null, cliente, funcionario, LocalDate.now(), 100.0);

        mockMvc.perform(post("/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(venda)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valorTotal").value(100.0))
                .andExpect(jsonPath("$.cliente.id").value(cliente.getId()));
    }

    @Test
    void deveListarTodasAsVendas() throws Exception {
        vendaRepository.save(new Venda(null, cliente, funcionario, LocalDate.now(), 250.0));

        mockMvc.perform(get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].valorTotal").value(250.0));
    }

    @Test
    void deveBuscarVendaPorId() throws Exception {
        Venda venda = vendaRepository.save(new Venda(null, cliente, funcionario, LocalDate.now(), 500.0));

        mockMvc.perform(get("/vendas/" + venda.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(venda.getId()));
    }

    @Test
    void deveAtualizarUmaVenda() throws Exception {
        Venda venda = vendaRepository.save(new Venda(null, cliente, funcionario, LocalDate.now(), 700.0));
        Venda vendaAtualizada = new Venda(venda.getId(), cliente, funcionario, LocalDate.now(), 850.0);

        mockMvc.perform(put("/vendas/" + venda.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vendaAtualizada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorTotal").value(850.0));
    }

    @Test
    void deveDeletarUmaVenda() throws Exception {
        Venda venda = vendaRepository.save(new Venda(null, cliente, funcionario, LocalDate.now(), 1000.0));

        mockMvc.perform(delete("/vendas/" + venda.getId()))
                .andExpect(status().isNoContent());
    }
}