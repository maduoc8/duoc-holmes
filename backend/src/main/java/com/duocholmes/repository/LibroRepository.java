package com.duocholmes.repository;

import com.duocholmes.entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

	@Query("""
			select l from Libro l
			where (:soloPublicados = false or l.publicado = true)
			  and (:categoria is null or l.categoria.codigo = :categoria)
			  and (:paisId is null or l.pais.id = :paisId)
			  and (:idiomaId is null or l.idioma.id = :idiomaId)
			  and (:autor is null or lower(l.autor) = :autor)
			  and (:texto is null or lower(l.titulo) like :texto or lower(l.autor) like :texto or lower(l.editorial) like :texto)
			order by l.id asc
			""")
	List<Libro> buscar(@Param("soloPublicados") boolean soloPublicados,
			@Param("categoria") String categoria,
			@Param("paisId") Long paisId,
			@Param("idiomaId") Long idiomaId,
			@Param("autor") String autor,
			@Param("texto") String texto);

	@Query("""
			select distinct l.autor from Libro l
			where (:soloPublicados = false or l.publicado = true)
			order by l.autor asc
			""")
	List<String> listarAutores(@Param("soloPublicados") boolean soloPublicados);

	boolean existsByCodigoIgnoreCase(String codigo);

	boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

	boolean existsByCategoriaId(Long categoriaId);

	boolean existsByPaisId(Long paisId);

	boolean existsByIdiomaId(Long idiomaId);
}
