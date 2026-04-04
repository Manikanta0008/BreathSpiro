package com.simats.lungsapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TrainingSessionDao {

    @Insert
    void insert(TrainingSessionEntity session);

    @Query("SELECT * FROM training_sessions WHERE username = :username ORDER BY timestamp DESC")
    List<TrainingSessionEntity> getAllSessions(String username);

    @Query("SELECT * FROM training_sessions WHERE username = :username ORDER BY timestamp DESC LIMIT :limit")
    List<TrainingSessionEntity> getRecentSessions(String username, int limit);

    @Query("SELECT COUNT(*) FROM training_sessions WHERE username = :username")
    int getSessionCount(String username);

    @androidx.room.Update
    void update(TrainingSessionEntity session);
}
