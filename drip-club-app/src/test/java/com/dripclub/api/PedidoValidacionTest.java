package com.dripclub.api;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.dripclub.api.controller.GlobalExceptionHandler;
import com.dripclub.api.controller.PedidoController;
import com.dripclub.api.model.DetallePedido;
import com.dripclub.api.model.Pedido;
import com.dripclub.api.model.Producto;
import com.dripclub.api.model.Usuario;
import com.dripclub.api.security.UsuarioPrincipal;
import com.dripclub.api.service.PedidoService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class PedidoValidacionTest {

    private MockMvc mockMvc;
    private PedidoService pedidoService;
    private Validator validator;
    private Authentication authCliente;

    @BeforeEach
    void setUp() {
        pedidoService = mock(PedidoService.class);
        LocalValidatorFactoryBean springValidator = new LocalValidatorFactoryBean();
        springValidator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(new PedidoController(pedidoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(springValidator)
                .build();

        validator = Validation.buildDefaultValidatorFactory().getValidator();

        UsuarioPrincipal principal = new UsuarioPrincipal(1L, "Carlos", "carlos@ejemplo.com", "hash", "CLIENTE", true);
        authCliente = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
    }

    @Test
    void crearPedidoValidoDesdeFacturacionResponde201() throws Exception {
        Pedido creado = new Pedido();
        creado.setIdPedido(10L);
        when(pedidoService.crearPedido(any())).thenReturn(creado);

        String bodyValido = """
                {
                  "usuarioId": 1,
                  "direccionId": null,
                  "metodoPago": "tarjeta",
                  "clienteNombres": "Carlos",
                  "clienteApellidos": "Rodríguez",
                  "clienteCorreo": "carlos@ejemplo.com",
                  "clienteTelefono": "987654321",
                  "clienteTipoDocumento": "DNI",
                  "clienteNumeroDocumento": "12345678",
                  "entregaDepartamento": "Lima",
                  "entregaCiudad": "Miraflores",
                  "entregaDireccion": "Av. Larco 123",
                  "entregaReferencia": "",
                  "detalles": [
                    { "productoId": 1, "cantidad": 2 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .principal(authCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyValido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idPedido").value(10));
    }

    @Test
    void crearPedidoConCamposVaciosYDetalleInvalidoResponde400ConMensajes() throws Exception {
        String bodyInvalido = """
                {
                  "usuarioId": 1,
                  "direccionId": null,
                  "metodoPago": "",
                  "clienteNombres": "",
                  "clienteApellidos": "Rodríguez",
                  "clienteCorreo": "correo-invalido",
                  "clienteTelefono": "987654321",
                  "clienteTipoDocumento": "DNI",
                  "clienteNumeroDocumento": "12345678",
                  "entregaDepartamento": "Lima",
                  "entregaCiudad": "Miraflores",
                  "entregaDireccion": "",
                  "entregaReferencia": "",
                  "detalles": [
                    { "productoId": 1, "cantidad": 0 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .principal(authCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodyInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.metodoPago").value("El método de pago es obligatorio"))
                .andExpect(jsonPath("$.clienteNombres").value("Los nombres del cliente son obligatorios"))
                .andExpect(jsonPath("$.clienteCorreo").value("Debe ingresar un correo válido"))
                .andExpect(jsonPath("$.entregaDireccion").value("La dirección de entrega es obligatoria"))
                .andExpect(jsonPath("$['detalles[0].cantidad']").value("La cantidad debe ser mayor a 0"));
    }

    @Test
    void crearPedidoSinDetallesResponde400() throws Exception {
        String bodySinDetalles = """
                {
                  "usuarioId": 1,
                  "direccionId": null,
                  "metodoPago": "yape",
                  "clienteNombres": "Carlos",
                  "clienteApellidos": "Rodríguez",
                  "clienteCorreo": "carlos@ejemplo.com",
                  "clienteTelefono": "987654321",
                  "clienteTipoDocumento": "DNI",
                  "clienteNumeroDocumento": "12345678",
                  "entregaDepartamento": "Lima",
                  "entregaCiudad": "Miraflores",
                  "entregaDireccion": "Av. Larco 123",
                  "entregaReferencia": null,
                  "detalles": []
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .principal(authCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bodySinDetalles))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles").value("Debe incluir al menos un producto en el pedido"));
    }

    @Test
    void entidadesPedidoYDetallePedidoValidanCorrectamente() {
        Pedido pedido = new Pedido();
        pedido.setTotal(new BigDecimal("120.00"));
        pedido.setEstado("PENDIENTE");
        pedido.setMetodoPago("yape");
        pedido.setUsuario(new Usuario());
        pedido.setClienteNombres("Carlos");
        pedido.setClienteApellidos("Rodríguez");
        pedido.setClienteCorreo("carlos@ejemplo.com");
        pedido.setClienteTelefono("987654321");
        pedido.setClienteTipoDocumento("DNI");
        pedido.setClienteNumeroDocumento("12345678");
        pedido.setEntregaDepartamento("Lima");
        pedido.setEntregaCiudad("Miraflores");
        pedido.setEntregaDireccion("Av. Larco 123");
        pedido.setEntregaReferencia("");

        assertTrue(validator.validate(pedido).isEmpty());

        pedido.setClienteCorreo("mal-correo");
        pedido.setClienteNombres("");
        Set<ConstraintViolation<Pedido>> erroresPedido = validator.validate(pedido);
        assertFalse(erroresPedido.isEmpty());

        DetallePedido detalle = new DetallePedido();
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(new BigDecimal("60.00"));
        detalle.setPedido(pedido);
        detalle.setProducto(new Producto());

        assertTrue(validator.validate(detalle).isEmpty());

        detalle.setCantidad(0);
        Set<ConstraintViolation<DetallePedido>> erroresDetalle = validator.validate(detalle);
        assertFalse(erroresDetalle.isEmpty());
    }
}
