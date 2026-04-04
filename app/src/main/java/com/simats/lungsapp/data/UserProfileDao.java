package com.simats.lungsapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(UserProfileEntity profile);

    @Query("SELECT * FROM user_profile LIMIT 1")
    UserProfileEntity getProfile();

    @Query("SELECT * FROM user_profile WHERE username = :username LIMIT 1")
    UserProfileEntity getProfileByUsername(String username);

    @Query("UPDATE user_profile SET age = :age, gender = :gender, height = :height, weight = :weight, updatedAt = :updatedAt WHERE id = :id")
    void updateBasicProfile(int id, int age, String gender, float height, float weight, long updatedAt);

    @Query("UPDATE user_profile SET condition = :condition, updatedAt = :updatedAt WHERE id = :id")
    void updateCondition(int id, String condition, long updatedAt);

    @Query("UPDATE user_profile SET smokingStatus = :smokingStatus, packYears = :packYears, updatedAt = :updatedAt WHERE id = :id")
    void updateSmokingHistory(int id, String smokingStatus, String packYears, long updatedAt);

    @Query("UPDATE user_profile SET respiratoryRate = :rate, updatedAt = :updatedAt WHERE id = :id")
    void updateRespiratoryRate(int id, int rate, long updatedAt);

    @Query("UPDATE user_profile SET spo2Level = :spo2, updatedAt = :updatedAt WHERE id = :id")
    void updateSpO2(int id, int spo2, long updatedAt);

    @Query("UPDATE user_profile SET dyspneaScore = :score, dyspneaDescription = :description, updatedAt = :updatedAt WHERE id = :id")
    void updateDyspneaScore(int id, String score, String description, long updatedAt);

    @Query("UPDATE user_profile SET muscleStrengthLevel = :level, muscleStrengthTitle = :title, mipValue = :mip, mepValue = :mep, updatedAt = :updatedAt WHERE id = :id")
    void updateMuscleStrength(int id, String level, String title, float mip, float mep, long updatedAt);

    @Query("UPDATE user_profile SET baselineHoldTimeSec = :holdTime, updatedAt = :updatedAt WHERE id = :id")
    void updateBaselineAssessment(int id, int holdTime, long updatedAt);

    @Query("SELECT * FROM user_profile WHERE username = :username LIMIT 1")
    UserProfileEntity findByUsername(String username);

    @Query("SELECT COUNT(*) FROM user_profile")
    int getUserCount();
}
