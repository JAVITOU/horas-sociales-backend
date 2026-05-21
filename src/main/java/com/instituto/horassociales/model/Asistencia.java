package com.instituto.horassociales.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "asistencias")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Usuario estudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proyecto_id", nullable = false)
    private Proyecto proyecto;

    @Column(name = "hora_entrada")
    private LocalDateTime horaEntrada;

    @Column(name = "hora_salida")
    private LocalDateTime horaSalida;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_marcaje", length = 20)
    private TipoMarcaje tipoMarcaje;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_entrada_id")
    private CodigoQR qrEntrada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "qr_salida_id")
    private CodigoQR qrSalida;

    public enum TipoMarcaje {
        QR, MANUAL
    }
}