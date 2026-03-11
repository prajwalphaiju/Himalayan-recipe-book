package com.example.himalayanrecipebook;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert
    void insertUser(UserEntity user);

    @Query("SELECT * FROM users WHERE username = :username AND password_hash = :password")
    UserEntity login(String username, String password);
}
