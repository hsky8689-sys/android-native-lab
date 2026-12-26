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
import java.lang.reflect.Constructor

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
    suspend fun getById(id:Long) : SavedRestaurant?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(product: SavedRestaurant)
    @Delete
    suspend fun delete(product: SavedRestaurant)
}
class Converters {
    private val gson = Gson()
    @TypeConverter
    fun toJson(r: RestaurantDTO): String = gson.toJson(r)
    @TypeConverter fun fromJson(s: String): RestaurantDTO = gson.fromJson(s, RestaurantDTO::class.java)
}
@Entity(tableName = "products")
data class Product(
    @PrimaryKey var id: Long,
    @ColumnInfo(name="name")val name: String,
    @ColumnInfo(name="price")val price:Long,
    @ColumnInfo(name="image", defaultValue = "no-image")val image:String?,
    @ColumnInfo(name="quantity", defaultValue = "1")val quantity:Int?,
    @ColumnInfo(name = "restaurant") val restaurant:Long
)
fun fromRestaurantDTO(restaurant: RestaurantDTO): SavedRestaurant{
    return SavedRestaurant(id=restaurant.id,data=restaurant)
}
fun fromProductDTO(prod: ProductDTO): Product{
    return Product(id=prod.id,name=prod.name,price=prod.price,image=prod.image,quantity=prod.quantity,restaurant=prod.restaurant)
}
fun DTOfromProduct(prod:Product): ProductDTO{
    return ProductDTO(id=prod.id,name=prod.name,price=prod.price,image=prod.image,quantity=prod.quantity,restaurant=prod.restaurant)
}
@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    fun getAll(): Flow<List<Product>>
    @Query("SELECT * FROM products WHERE id=:id")
    suspend fun getById(id:Long): Product?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(product: Product)
    @Delete
    suspend fun delete(product: Product)
}
@Database(
    entities = [User::class, Product::class, SavedRestaurant::class],
    version = 2
)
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