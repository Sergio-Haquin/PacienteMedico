package jpa;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "consultas")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder
public class Consulta extends Base {

    private LocalDate fecha;
    private String diagnostico;

}
