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

fun getMigrations(): Array<Migration> {
    //si cate os mai pune idk
    return listOf(FIRST_MIGRATION).map { it }
                                  .toTypedArray();
}