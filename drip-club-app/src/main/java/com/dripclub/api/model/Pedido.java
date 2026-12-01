package com.dripclub.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Long idPedido;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @NotNull(message = "El total es obligatorio")
    @DecimalMin(value = "0.01", message = "El total debe ser mayor a 0")
    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @NotBlank(message = "El estado es obligatorio")
    @Size(max = 20, message = "El estado no puede superar los 20 caracteres")
    @Column(name = "estado", nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @NotBlank(message = "El método de pago es obligatorio")
    @Size(max = 20, message = "El método de pago no puede superar los 20 caracteres")
    @Column(name = "metodo_pago", nullable = false, length = 20)
    private String metodoPago;

    @NotNull(message = "Debe asignar un usuario")
    @ManyToOne(optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;


    @NotBlank(message = "Los nombres del cliente son obligatorios")
    @Size(max = 100, message = "Los nombres no pueden superar los 100 caracteres")
    @Column(name = "cliente_nombres", nullable = false, length = 100)
    private String clienteNombres;

    @NotBlank(message = "Los apellidos del cliente son obligatorios")
    @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
    @Column(name = "cliente_apellidos", nullable = false, length = 100)
    private String clienteApellidos;

    @NotBlank(message = "El correo del cliente es obligatorio")
    @Email(message = "Debe ingresar un correo válido")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres")
    @Column(name = "cliente_correo", nullable = false, length = 100)
    private String clienteCorreo;

    @NotBlank(message = "El teléfono del cliente es obligatorio")
    @Size(max = 15, message = "El teléfono no puede superar los 15 caracteres")
    @Column(name = "cliente_telefono", nullable = false, length = 15)
    private String clienteTelefono;

    @NotBlank(message = "El tipo de documento es obligatorio")
    @Size(max = 10, message = "El tipo de documento no puede superar los 10 caracteres")
    @Column(name = "cliente_tipo_documento", nullable = false, length = 10)
    private String clienteTipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 20, message = "El número de documento no puede superar los 20 caracteres")
    @Column(name = "cliente_numero_documento", nullable = false, length = 20)
    private String clienteNumeroDocumento;


    @NotBlank(message = "El departamento de entrega es obligatorio")
    @Size(max = 50, message = "El departamento no puede superar los 50 caracteres")
    @Column(name = "entrega_departamento", nullable = false, length = 50)
    private String entregaDepartamento;

    @NotBlank(message = "La ciudad de entrega es obligatoria")
    @Size(max = 80, message = "La ciudad no puede superar los 80 caracteres")
    @Column(name = "entrega_ciudad", nullable = false, length = 80)
    private String entregaCiudad;

    @NotBlank(message = "La dirección de entrega es obligatoria")
    @Size(max = 200, message = "La dirección no puede superar los 200 caracteres")
    @Column(name = "entrega_direccion", nullable = false, length = 200)
    private String entregaDireccion;

    @Size(max = 200, message = "La referencia no puede superar los 200 caracteres")
    @Column(name = "entrega_referencia", length = 200)
    private String entregaReferencia;

    @PrePersist
    void antesDeGuardar() {
        if (fecha == null) fecha = LocalDateTime.now();
    }
}
