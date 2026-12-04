package co.com.crediya.auth.infrastructure.drivenadapters.r2dbc.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Table("usuarios")
public class UsuarioEntity {
    @Id private Long id;
    private String nombres;
    private String apellidos;
    @Column("documento_identidad") private String documentoIdentidad;
    @Column("fecha_nacimiento") private LocalDate fechaNacimiento;
    private String direccion;
    private String telefono;
    @Column("correo_electronico") private String correoElectronico;
    @Column("salario_base") private BigDecimal salarioBase;
    @Column("id_rol") private Long idRol;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombres() { return nombres; }
    public void setNombres(String v) { this.nombres = v; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String v) { this.apellidos = v; }
    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public void setDocumentoIdentidad(String v) { this.documentoIdentidad = v; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate v) { this.fechaNacimiento = v; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String v) { this.direccion = v; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { this.telefono = v; }
    public String getCorreoElectronico() { return correoElectronico; }
    public void setCorreoElectronico(String v) { this.correoElectronico = v; }
    public BigDecimal getSalarioBase() { return salarioBase; }
    public void setSalarioBase(BigDecimal v) { this.salarioBase = v; }
    public Long getIdRol() { return idRol; }
    public void setIdRol(Long v) { this.idRol = v; }
}
