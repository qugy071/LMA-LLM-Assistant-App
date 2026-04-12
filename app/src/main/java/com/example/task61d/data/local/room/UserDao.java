package com.example.task61d.data.local.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {

    @Query("SELECT * FROM users WHERE normalizedUsername = :normalizedUsername LIMIT 1")
    UserEntity getUserByNormalizedUsername(String normalizedUsername);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    void insertUser(UserEntity userEntity);

    @Update
    void updateUser(UserEntity userEntity);

    @Query("SELECT COUNT(*) FROM users WHERE normalizedUsername = :normalizedUsername")
    int countByNormalizedUsername(String normalizedUsername);
}
