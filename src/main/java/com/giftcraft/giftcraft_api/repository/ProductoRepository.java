package com.giftcraft.giftcraft_api.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.giftcraft.giftcraft_api.model.Producto;
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    @Query("select p.id as id, p.nombre as nombre, p.categoria as categoria, "
            + "p.descripcion as descripcion, p.precio as precio, p.colores as colores, "
            + "p.tamanos as tamanos, p.imagen as imagen, "
            + "p.imagenesPorColor as imagenesPorColor from Producto p")
    List<ProductoCatalogoProjection> listarCatalogo();

    @Query("select p.id as id, p.nombre as nombre, p.categoria as categoria, "
            + "p.descripcion as descripcion, p.precio as precio, p.colores as colores, "
            + "p.tamanos as tamanos, p.imagen as imagen, "
            + "p.imagenesPorColor as imagenesPorColor from Producto p where p.id = :id")
    Optional<ProductoCatalogoProjection> buscarCatalogoPorId(@Param("id") Integer id);

    @Query("select p.imagen from Producto p where p.id = :id")
    Optional<String> findImagenById(@Param("id") Integer id);

    @Query("select p.imagenesPorColor from Producto p where p.id = :id")
    Optional<String> findImagenesPorColorById(@Param("id") Integer id);
}