package cl.aroma.backend_aroma.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "resenas")
public class Resena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long productoId;

    private String autor;
    private String email;
    private Integer calificacion;
    private String duracion;
    private String estela;

    @Column(length = 400)
    private String comentario;

    private Boolean compraVerificada = false;
    private String fecha;

    public Resena() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getCalificacion() { return calificacion; }
    public void setCalificacion(Integer calificacion) { this.calificacion = calificacion; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }

    public String getEstela() { return estela; }
    public void setEstela(String estela) { this.estela = estela; }

    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }

    public Boolean getCompraVerificada() { return compraVerificada; }
    public void setCompraVerificada(Boolean compraVerificada) { this.compraVerificada = compraVerificada; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}