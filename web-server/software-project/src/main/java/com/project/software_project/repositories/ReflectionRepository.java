package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.software_project.entities.Reflection;

@Repository
public interface ReflectionRepository extends JpaRepository<Reflection, Long> {

    List<Reflection> findByUserUserIdOrderByCreatedAtDesc(Long userId);
}