package com.example.New_fetchto.repository;

import com.example.New_fetchto.model.Seller;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface SellerRepository extends JpaRepository<Seller, Long> {
    Optional<Seller> findByEmail(String email);

    @Query("SELECT s FROM Seller s WHERE s.company_name = :companyName")
    Optional<Seller> findByCompanyName(String companyName);

    @Query("SELECT a FROM Seller a WHERE a.id =:id")
    Optional<Seller> findById(Long id);
}