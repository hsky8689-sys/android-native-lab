package com.example.comenzi.repository.roomdatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val FIRST_MIGRATION : Migration = object : Migration(1,2){
    override fun migrate(db: SupportSQLiteDatabase) {
        //db.execSQL("CREATE TABLE IF NOT EXISTS users(uid int primary key,username varchar(255),jwt varchar(255))");
        //db.execSQL("CREATE TABLE IF NOT EXISTS `products` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, " +
        //        "`price` INTEGER NOT NULL, `image` TEXT, `quantity` INTEGER, `restaurant` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `products` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `price` INTEGER NOT NULL, `image` TEXT DEFAULT 'no-image', `quantity` INTEGER DEFAULT 1, `restaurant` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `restaurants` (`id` INTEGER NOT NULL, `data` TEXT NOT NULL, PRIMARY KEY(`id`))")
    }
}
val SECOND_MIGRATION: Migration = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `pendingOrders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `data` TEXT NOT NULL, `ownerUsername` TEXT NOT NULL, FOREIGN KEY(`ownerUsername`) REFERENCES `users`(`username`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_pendingOrders_ownerUsername` ON `pendingOrders` (`ownerUsername`)")
    }
}
val THIRD_MIGRATION : Migration = object : Migration(3,4){
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `Users` ADD COLUMN `showAtLogin` BOOLEAN DEFAULT TRUE")
    }
}
val FOURTH_MIGRATION : Migration = object : Migration(4,5){
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `users` ADD COLUMN `userId` INTEGER")
    }
}
fun getMigrations(): Array<Migration> {
    //si cate os mai pune idk
    return listOf(FIRST_MIGRATION,SECOND_MIGRATION,FOURTH_MIGRATION).map { it }
                                  .toTypedArray();
}