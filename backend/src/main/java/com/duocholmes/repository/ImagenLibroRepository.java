package com.duocholmes.repository;

import com.duocholmes.entity.ImagenLibro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ImagenLibroRepository extends JpaRepository<ImagenLibro, Long> {
}
