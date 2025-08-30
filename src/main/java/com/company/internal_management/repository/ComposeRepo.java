package com.company.internal_management.repository;

import com.company.internal_management.model.Compose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComposeRepo extends JpaRepository<Compose,Integer> {

    public List<Compose> findByparentid(Integer parentid);
    long countByStatus(String status);

    @Query("SELECT COUNT(c) FROM Compose c")
    long countAll();
}
