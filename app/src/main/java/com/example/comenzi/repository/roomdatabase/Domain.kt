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
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.comenzi.screens.NavEvent
import com.example.comenzi.service.ProductDTO
import com.example.comenzi.service.RestaurantDTO
import com.google.gson.Gson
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
@Entity(tableName = "restaurants")
class SavedRestaurant(@PrimaryKey val id: Long, val data: RestaurantDTO)
@Dao
interface RestaurantDao {
    @Query("SELECT * FROM restaurants")
    fun getAll(): Flow<List<SavedRestaurant>>
    @Query("SELECT * FROM restaurants WHERE id=:id")
    fun getById(id:Int) : Flow<SavedRestaurant>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(product: SavedRestaurant)
    @Delete
    suspend fun delete(product: NavEvent.Saved)
}
class Converters {
    private val gson = Gson()
    @TypeConverter
    fun toJson(r: RestaurantDTO): String = gson.toJson(r)
    @TypeConverter fun fromJson(s: String): RestaurantDTO = gson.fromJson(s, RestaurantDTO::class.java)
}
@Database(
    entities = [User::class, ProductDTO::class, SavedRestaurant::class],
    version = 2
)
@Entity(tableName = "products")
data class ProductDTO(
    @PrimaryKey val id: Long,
    val name: String,
    // restul rămâne la fel
)
@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    fun getAll(): Flow<List<ProductDTO>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(product: ProductDTO)
    @Delete
    suspend fun delete(product: ProductDTO)
}
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun restaurantDao(): RestaurantDao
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