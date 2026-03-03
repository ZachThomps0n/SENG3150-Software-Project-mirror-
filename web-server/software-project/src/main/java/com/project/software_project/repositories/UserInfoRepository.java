package com.project.software_project.repositories;

// import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.software_project.entities.User_info;

@Repository
public interface UserInfoRepository extends JpaRepository <User_info, Integer> {
    User_info findByEmail(String email);
}
