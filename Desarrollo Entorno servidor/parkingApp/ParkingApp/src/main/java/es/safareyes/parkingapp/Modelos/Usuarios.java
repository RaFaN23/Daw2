package es.safareyes.parkingapp.Modelos;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "usuario", schema = "parkingapp")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"contrasenya", "abonados"})
public class Usuarios {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "nombre", nullable = false)
    private String nombre;

    // Guarda el hash BCrypt con el prefijo {bcrypt}, nunca la contraseña en claro
    @Column(name = "contraseña", nullable = false)
    private String contrasenya;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private Rol rol;

    @Column(name = "activo", nullable = false)
    private Boolean activo;

    @Column(name = "fecha_alta", nullable = false, updatable = false)
    private LocalDateTime fechaAlta;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "abonado_usuario",
            schema = "parkingapp",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_abonado")
    )
    private List<Abonado> abonados;
}
