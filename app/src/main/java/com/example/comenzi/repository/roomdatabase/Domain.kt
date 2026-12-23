package com.example.comenzi.repository.roomdatabase

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "users")
class User(
    @PrimaryKey(autoGenerate = true) val uid:Int,
    @ColumnInfo(name = "username") val username:String,
    @ColumnInfo(name = "jwt") val jwt:String
)

@Dao
interface UserDao{
    @Query("SELECT * FROM users")
    fun getAll():List<User>
    @Insert
    fun insertAll(vararg users:User)
    @Delete
    fun delete(user:User)
}
@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
class DatabaseClient{
    private var instance:AppDatabase? = null;
    public fun getInstance(context: Context): AppDatabase{
        if(instance == null){
            instance = Room.databaseBuilder<AppDatabase>(
                context.getApplicationContext(),
                AppDatabase::class.java,
                "app-database"
            )   .addMigrations(*getMigrations())
                .fallbackToDestructiveMigration().build();
        }
        return instance!!;
    }
}