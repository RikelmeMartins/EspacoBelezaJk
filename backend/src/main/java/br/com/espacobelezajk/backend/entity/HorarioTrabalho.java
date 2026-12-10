package br.com.espacobelezajk.backend.entity;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table( name = "horario_trabalho")
public class HorarioTrabalho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dia_semana", nullable = false)
    private Short diaSemana;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fim", nullable = false)
    private  LocalTime horaFim;

    protected HorarioTrabalho() {}

    public HorarioTrabalho(DayOfWeek dia, LocalTime horaInicio, LocalTime horaFim) {
        this.diaSemana = (short) dia.getValue();
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public long getId() { return id; }

    public DayOfWeek getDiaSemana() { return DayOfWeek.of(diaSemana); }
    public void setDiaSemana(DayOfWeek dia) { this.diaSemana = (short) dia.getValue(); }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }
}
