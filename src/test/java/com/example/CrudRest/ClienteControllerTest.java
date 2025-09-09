package com.example.CrudRest;

import com.example.CrudRest.model.Cliente;
import com.example.CrudRest.repository.ClienteRepository;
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
public class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        clienteRepository.deleteAll();
    }

    @Test
    void deveCriarUmCliente() throws Exception {
        Cliente cliente = new Cliente(null, "João Silva", "joao.silva@example.com");

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cliente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao.silva@example.com"));
    }

    @Test
    void deveListarTodosOsClientes() throws Exception {
        clienteRepository.save(new Cliente(null, "Maria Santos", "maria.santos@example.com"));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Maria Santos"));
    }

    @Test
    void deveBuscarClientePorId() throws Exception {
        Cliente cliente = clienteRepository.save(new Cliente(null, "Pedro Costa", "pedro.costa@example.com"));

        mockMvc.perform(get("/clientes/" + cliente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cliente.getId()));
    }

    @Test
    void deveAtualizarUmCliente() throws Exception {
        Cliente cliente = clienteRepository.save(new Cliente(null, "Ana Pereira", "ana.pereira@example.com"));
        Cliente clienteAtualizado = new Cliente(cliente.getId(), "Ana Pereira de Souza", "ana.souza@example.com");

        mockMvc.perform(put("/clientes/" + cliente.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteAtualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Pereira de Souza"));
    }

    @Test
    void deveDeletarUmCliente() throws Exception {
        Cliente cliente = clienteRepository.save(new Cliente(null, "Lucas Martins", "lucas.martins@example.com"));

        mockMvc.perform(delete("/clientes/" + cliente.getId()))
                .andExpect(status().isNoContent());
    }
}