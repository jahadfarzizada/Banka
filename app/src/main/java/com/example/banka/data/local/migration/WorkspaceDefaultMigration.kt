package com.example.banka.data.local.migration

import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

class WorkspaceDefaultMigration : AutoMigrationSpec {

    override suspend fun onPostMigrate(connection: SQLiteConnection) {
        connection.execSQL(
            "UPDATE workspaces SET is_default = 1 WHERE id = (SELECT MIN(id) FROM workspaces)"
        )
    }
}