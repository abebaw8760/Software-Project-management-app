package com.example.spmmanager.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Room database migrations for ProjectFlow.
 *
 * MIGRATION_1_2: Adds scheduling and cost tracking capabilities.
 *
 * Changes:
 * - Adds new columns to 'tasks' table for PERT, CPM, and EVM calculations
 * - Creates 'project_baselines' table for EVM baseline tracking
 * - Creates 'cost_snapshots' table for EVM progress snapshots
 * - Creates 'task_dependencies' table for normalized dependency relationships
 */
object Migrations {

    /**
     * Migration from version 1 to version 2.
     *
     * Adds scheduling/cost fields to tasks and creates new support tables.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // =====================================================
            // 1. ALTER tasks table: Add new columns
            // =====================================================
            
            // Duration fields for scheduling
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN duration_days INTEGER DEFAULT NULL"
            )
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN optimistic_days INTEGER DEFAULT NULL"
            )
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN most_likely_days INTEGER DEFAULT NULL"
            )
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN pessimistic_days INTEGER DEFAULT NULL"
            )
            
            // Cost tracking fields for EVM
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN cost_estimate REAL NOT NULL DEFAULT 0.0"
            )
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN actual_cost REAL NOT NULL DEFAULT 0.0"
            )
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN percent_complete REAL NOT NULL DEFAULT 0.0"
            )
            
            // Dependency and resource tracking (comma-separated IDs)
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN predecessor_ids TEXT DEFAULT NULL"
            )
            database.execSQL(
                "ALTER TABLE tasks ADD COLUMN resource_ids TEXT DEFAULT NULL"
            )

            // =====================================================
            // 2. CREATE project_baselines table
            // =====================================================
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS project_baselines (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    project_id INTEGER NOT NULL,
                    bac REAL NOT NULL DEFAULT 0.0,
                    baseline_start INTEGER,
                    baseline_finish INTEGER,
                    created_at INTEGER NOT NULL,
                    last_snapshot_at INTEGER,
                    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_project_baselines_project_id ON project_baselines(project_id)"
            )

            // =====================================================
            // 3. CREATE cost_snapshots table
            // =====================================================
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS cost_snapshots (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    project_id INTEGER NOT NULL,
                    timestamp INTEGER NOT NULL,
                    planned_percent_complete REAL NOT NULL DEFAULT 0.0,
                    actual_percent_complete REAL NOT NULL DEFAULT 0.0,
                    actual_cost_to_date REAL NOT NULL DEFAULT 0.0,
                    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_cost_snapshots_project_id ON cost_snapshots(project_id)"
            )

            // =====================================================
            // 4. CREATE task_dependencies table
            // =====================================================
            database.execSQL(
                """
                CREATE TABLE IF NOT EXISTS task_dependencies (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    task_id INTEGER NOT NULL,
                    predecessor_task_id INTEGER NOT NULL,
                    FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE,
                    FOREIGN KEY (predecessor_task_id) REFERENCES tasks(id) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_task_dependencies_task_id ON task_dependencies(task_id)"
            )
            database.execSQL(
                "CREATE INDEX IF NOT EXISTS index_task_dependencies_predecessor_task_id ON task_dependencies(predecessor_task_id)"
            )
        }
    }
}

