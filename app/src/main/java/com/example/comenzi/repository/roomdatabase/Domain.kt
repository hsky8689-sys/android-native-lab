package com.example.comenzi.repository.roomdatabase

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users", indices = [Index("username", unique = true)])
class User(
    @PrimaryKey(autoGenerate = true) val uid:Int,
    @ColumnInfo(name = "username") val username:String,
    @ColumnInfo(name = "jwt") val jwt:String
)

@Dao
interface UserDao{
    @Query("SELECT * FROM users")
    fun getAll(): Flow<List<User>>
    @Query("SELECT * FROM users WHERE uid=:uid")
    suspend fun getByUid(uid:Int): User
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg users:User)
    @Delete
    suspend fun delete(user:User)
}
@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
object DatabaseClient{
    private var instance:AppDatabase? = null;
    fun getInstance(context: Context): AppDatabase{
        if(instance == null){
            instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "app-database"
            )   .addMigrations(*getMigrations())
                .fallbackToDestructiveMigration(false).build();
        }
        return instance!!;
    }
}