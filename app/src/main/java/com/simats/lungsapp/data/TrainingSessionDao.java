package com.simats.lungsapp.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TrainingSessionDao {

    @Insert
    void insert(TrainingSessionEntity session);

    @Query("SELECT * FROM training_sessions ORDER BY timestamp DESC")
    List<TrainingSessionEntity> getAllSessions();

    @Query("SELECT * FROM training_sessions ORDER BY timestamp DESC LIMIT :limit")
    List<TrainingSessionEntity> getRecentSessions(int limit);

    @Query("SELECT COUNT(*) FROM training_sessions")
    int getSessionCount();

    @androidx.room.Update
    void update(TrainingSessionEntity session);
}
