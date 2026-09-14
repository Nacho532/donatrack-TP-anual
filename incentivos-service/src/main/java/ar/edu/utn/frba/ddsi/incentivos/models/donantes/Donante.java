package ar.edu.utn.frba.ddsi.incentivos.models.donantes;


import ar.edu.utn.frba.ddsi.incentivos.models.categorias.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.misiones.ProgresoMision;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.DatosObservador;
import ar.edu.utn.frba.ddsi.incentivos.models.observers.ObservadorInsignia;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "donante")
public class Donante {
    @Id
    private UUID idDonante;

    @Column(name = "nombre",nullable = false)
    private String nombreDonante;

    @Column(name = "medio_de_contacto",nullable = false)
    private String medioContacto;

    @Column(name = "contacto",nullable = false)
    private String contacto;

    @Embedded
    private ProgresoMision progresoActual;

    @ManyToOne
    @JoinColumn(name = "id_categoria_actual")
    private Categoria categoriaActual;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    private List<Insignia> insignias;

    @Column(name = "misiones_completadas_en_categoria")
    private int misionesCompletadasEnCategoria;

    @Transient
    private List<ObservadorInsignia> observadores;


    private Donante(UUID idDonante, String nombreDonante, Categoria categoriaActual,
                    int misionesCompletadasEnCategoria,
                    ProgresoMision progresoActual,
                    List<Insignia> insignias,
                    List<ObservadorInsignia> observadores,
                    String contacto,
                    String medio) {
        this.idDonante = idDonante;
        this.nombreDonante = nombreDonante;
        this.categoriaActual = categoriaActual;
        this.misionesCompletadasEnCategoria = misionesCompletadasEnCategoria;
        this.progresoActual = progresoActual;
        this.insignias = insignias;
        this.observadores = new ArrayList<>(observadores);
        this.contacto = contacto;
        this.medioContacto = medio;
    }

    public static Donante nuevo(UUID id, String nombreDonante, String contacto, String medio, Categoria primerCategoria) {
        return new Donante(id, nombreDonante, primerCategoria, 0, new ProgresoMision(),
                new ArrayList<>(), new ArrayList<>(), contacto, medio);
    }
    public Mision getMisionActual(){
        return categoriaActual.getMisiones().get(misionesCompletadasEnCategoria);
    }

    public void completarMisionActual(){
        Insignia nuevaInsignia = new Insignia(getMisionActual());
        insignias.add(nuevaInsignia);
        misionesCompletadasEnCategoria++;
        progresoActual = new ProgresoMision();

        DatosObservador datos = new DatosObservador(idDonante, nombreDonante, nuevaInsignia, contacto, medioContacto);
        this.observadores.forEach(obs -> obs.serNotificadoDe(datos));
    }

    public void subirCategoria(Categoria nuevaCategoria){
        categoriaActual = nuevaCategoria;
        misionesCompletadasEnCategoria = 0;
    }

    public boolean completoTodasLasMisiones() {
        return misionesCompletadasEnCategoria >= categoriaActual.getMisiones().size();
    }

    public void agregarObservador(ObservadorInsignia observador) {
        this.observadores.add(observador);
    }

}
