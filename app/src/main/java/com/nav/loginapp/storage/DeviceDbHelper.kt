package com.nav.loginapp.storage

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.nav.loginapp.models.Device

class DeviceDbHelper(context: Context) : SQLiteOpenHelper(context, "Devices.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE devices (id INTEGER PRIMARY KEY, name TEXT, ip TEXT UNIQUE, status TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {}

    fun saveOrUpdateDevice(device: Device) {
        val values = ContentValues().apply {
            put("name", device.name)
            put("ip", device.ip)
            put("status", device.status)
        }
        writableDatabase.insertWithOnConflict("devices", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllDevices(): MutableList<Device> {
        val list = mutableListOf<Device>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM devices", null)
        while (cursor.moveToNext()) {
            list.add(Device(cursor.getString(1), cursor.getString(2), cursor.getString(3)))
        }
        cursor.close()
        return list
    }
}