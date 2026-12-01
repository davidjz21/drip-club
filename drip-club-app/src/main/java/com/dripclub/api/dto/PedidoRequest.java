package com.dripclub.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PedidoRequest(
    @NotNull(message = "El usuario es obligatorio")
    Long usuarioId,

    Long direccionId,

    @NotBlank(message = "El método de pago es obligatorio")
    @Size(max = 20, message = "El método de pago no puede superar los 20 caracteres")
    String metodoPago,

    @NotBlank(message = "Los nombres del cliente son obligatorios")
    @Size(max = 100, message = "Los nombres no pueden superar los 100 caracteres")
    String clienteNombres,

    @NotBlank(message = "Los apellidos del cliente son obligatorios")
    @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
    String clienteApellidos,

    @NotBlank(message = "El correo del cliente es obligatorio")
    @Email(message = "Debe ingresar un correo válido")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
    String clienteCorreo,

    @NotBlank(message = "El teléfono del cliente es obligatorio")
    @Size(max = 15, message = "El teléfono no puede superar los 15 caracteres")
    String clienteTelefono,

    @NotBlank(message = "El tipo de documento es obligatorio")
    @Size(max = 10, message = "El tipo de documento no puede superar los 10 caracteres")
    String clienteTipoDocumento,

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 20, message = "El número de documento no puede superar los 20 caracteres")
    String clienteNumeroDocumento,

    @NotBlank(message = "El departamento de entrega es obligatorio")
    @Size(max = 50, message = "El departamento no puede superar los 50 caracteres")
    String entregaDepartamento,

    @NotBlank(message = "La ciudad de entrega es obligatoria")
    @Size(max = 80, message = "La ciudad no puede superar los 80 caracteres")
    String entregaCiudad,

    @NotBlank(message = "La dirección de entrega es obligatoria")
    @Size(max = 200, message = "La dirección no puede superar los 200 caracteres")
    String entregaDireccion,

    @Size(max = 200, message = "La referencia no puede superar los 200 caracteres")
    String entregaReferencia,

    @NotEmpty(message = "Debe incluir al menos un producto en el pedido")
    List<@Valid DetallePedidoRequest> detalles
) {}
