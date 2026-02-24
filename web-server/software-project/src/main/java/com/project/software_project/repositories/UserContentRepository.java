package com.project.software_project.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.software_project.dtos.UserContentProjection;
import com.project.software_project.entities.User;
import com.project.software_project.entities.UserContent;


@Repository
public interface UserContentRepository extends JpaRepository<UserContent, Long> {
    @Query("SELECT c FROM UserContent c WHERE c.s3Key = :s3Key")
    Optional<UserContent> findUserContentByS3Key(@Param("s3Key") String s3Key);

    @Query("SELECT c FROM UserContent c WHERE c.s3Key = :s3Key")
    UserContent findByS3Key(@Param("s3Key") String s3Key);

    @Query("SELECT c.s3Key as s3Key, c.fileName as fileName, c.fileSize as fileSize, c.createdAt as createdAt " +
     "FROM UserContent c WHERE c.user.user_id = :userId")
    List<UserContentProjection> findByUserID(@Param("userId") Long userId);
}