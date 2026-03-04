package com.project.software_project.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.software_project.entities.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findByGoogleSub(String googleSub);

}
