package com.project.software_project.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.software_project.entities.UserContent;
import java.util.List;


@Repository
public interface UserContentRepository extends JpaRepository<UserContent, Long> {
    @Query("SELECT c FROM UserContent c WHERE c.s3Key = :s3Key")
    Optional<UserContent> findUserContentByS3Key(@Param("s3Key") String s3Key);

    // Optional<UserContent> findByS3Key(String s3Key);
}