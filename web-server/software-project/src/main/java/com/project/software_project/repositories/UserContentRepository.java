package com.project.software_project.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
//import org.springframework.transaction.annotation.Transactional;

import com.project.software_project.entities.UserContent;


@Repository
public interface UserContentRepository extends JpaRepository<UserContent, Long> {
    @Query("SELECT c FROM UserContent c WHERE c.s3Key = :s3Key")
    Optional<UserContent> findUserContentByS3Key(@Param("s3Key") String s3Key);

    @Query("SELECT c FROM UserContent c WHERE c.s3Key = :s3Key")
    UserContent findByS3Key(@Param("s3Key") String s3Key);

    @Query("SELECT c FROM UserContent c WHERE c.user.userId = :userId")
    List<UserContent> findByUserID(@Param("userId") Long userId);

    @Query("SELECT c FROM UserContent c WHERE c.user.userId = :userId AND c.course.course_id = :course_id")
    List<UserContent> findByUserIDAndCourseId(@Param("userId") Long userId, @Param("course_id") Long course_id);
}