package com.barmajaa.munazzimmeemalef.platform

import com.barmajaa.munazzimmeemalef.data.database.applicationDatabaseFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.sql.DriverManager
import java.util.Locale
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import javax.swing.JFileChooser
import javax.swing.JOptionPane
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileNameExtensionFilter

actual suspend fun exportDatabaseBackup(): Boolean = withContext(Dispatchers.IO) {
    val destination = runOnSwingThread { chooseBackupFile() } ?: return@withContext false
    createDatabaseBackup(applicationDatabaseFile(), destination)
    true
}

actual suspend fun restoreDatabaseBackup(): Boolean = withContext(Dispatchers.IO) {
    val source = runOnSwingThread { chooseRestoreFile() } ?: return@withContext false
    restoreDatabaseBackupFrom(source, applicationDatabaseFile())
    true
}

actual fun setPlatformLocale(languageTag: String) {
    java.util.Locale.setDefault(java.util.Locale.forLanguageTag(languageTag))
}

internal fun createDatabaseBackup(databaseFile: File, destination: File) {
    require(destination.canonicalFile != databaseFile.canonicalFile) {
        "لا يمكن استبدال قاعدة البيانات الحالية بنسخة احتياطية."
    }
    check(databaseFile.isFile) { "لم يتم العثور على قاعدة بيانات التطبيق." }
    val destinationDirectory = checkNotNull(destination.absoluteFile.parentFile) {
        "تعذّر تحديد مجلد النسخة الاحتياطية."
    }
    check(destinationDirectory.isDirectory) { "مجلد النسخة الاحتياطية غير موجود." }
    val temporaryDirectory = Files.createTempDirectory(
        destinationDirectory.toPath(),
        ".munazzim-backup-",
    ).toFile()
    val temporaryBackup = File(temporaryDirectory, "backup.db")
    try {
        DriverManager.getConnection(databaseUrl(databaseFile)).use { connection ->
            connection.createStatement().use { statement ->
                statement.execute("VACUUM INTO '${temporaryBackup.absolutePath.sqlQuoted()}'")
            }
        }
        validateBackup(temporaryBackup)
        try {
            Files.move(
                temporaryBackup.toPath(),
                destination.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING,
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(
                temporaryBackup.toPath(),
                destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
            )
        }
    } finally {
        Files.deleteIfExists(temporaryBackup.toPath())
        Files.deleteIfExists(temporaryDirectory.toPath())
    }
}

internal fun restoreDatabaseBackupFrom(source: File, databaseFile: File) {
    require(source.canonicalFile != databaseFile.canonicalFile) {
        "اختر ملف نسخة احتياطية، وليس قاعدة البيانات المستخدمة حاليًا."
    }
    check(source.isFile) { "لم يتم العثور على ملف النسخة الاحتياطية." }
    validateBackup(source)
    DriverManager.getConnection(databaseUrl(databaseFile)).use { connection ->
        connection.createStatement().use { statement ->
            statement.execute("PRAGMA busy_timeout = 5000")
            statement.execute("PRAGMA foreign_keys = OFF")
            statement.execute("ATTACH DATABASE '${source.absolutePath.sqlQuoted()}' AS imported")
        }
        try {
            connection.autoCommit = false
            connection.createStatement().use { statement ->
                listOf("time_entry", "task", "task_project", "job", "idea", "company", "notification", "app_setting")
                    .forEach { table -> statement.executeUpdate("DELETE FROM main.$table") }
                listOf("company", "idea", "task_project", "task", "job", "time_entry", "notification", "app_setting")
                    .forEach { table ->
                        statement.executeUpdate("INSERT INTO main.$table SELECT * FROM imported.$table")
                    }
            }
            connection.commit()
        } catch (exception: Exception) {
            connection.rollback()
            throw exception
        } finally {
            connection.autoCommit = true
            connection.createStatement().use { statement ->
                statement.execute("PRAGMA foreign_keys = ON")
                statement.execute("DETACH DATABASE imported")
            }
        }
    }
}

private fun chooseBackupFile(): File? {
    val chooser = JFileChooser().apply {
        locale = Locale.getDefault()
        updateUI()
        dialogTitle = if (isEnglish()) "Save backup" else "حفظ نسخة احتياطية"
        fileFilter = FileNameExtensionFilter(
            if (isEnglish()) "SQLite database (*.db)" else "قاعدة بيانات SQLite (*.db)",
            "db",
        )
        selectedFile = File("MunazzimMeemAlef-backup.db")
    }
    if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) return null
    val selected = chooser.selectedFile
    val destination = if (selected.extension.equals("db", ignoreCase = true)) {
        selected
    } else {
        File(selected.parentFile, "${selected.nameWithoutExtension}.db")
    }
    val isEnglish = isEnglish()
    val replaceOptions = if (isEnglish) arrayOf("Replace", "Cancel") else arrayOf("استبدال", "إلغاء")
    if (destination.exists() && JOptionPane.showOptionDialog(
            chooser,
            if (isEnglish) "This file already exists. Replace it?" else "الملف موجود بالفعل. هل تريد استبداله؟",
            if (isEnglish) "Confirm replacement" else "تأكيد الاستبدال",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            replaceOptions,
            replaceOptions[0],
        ) != 0
    ) {
        return null
    }
    return destination
}

private fun chooseRestoreFile(): File? {
    val chooser = JFileChooser().apply {
        locale = Locale.getDefault()
        updateUI()
        dialogTitle = if (isEnglish()) "Restore backup" else "استعادة نسخة احتياطية"
        fileFilter = FileNameExtensionFilter(
            if (isEnglish()) "SQLite database (*.db)" else "قاعدة بيانات SQLite (*.db)",
            "db",
        )
    }
    if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return null
    return chooser.selectedFile
}

private fun isEnglish(): Boolean = Locale.getDefault().language == "en"

internal fun <T> runOnSwingThread(action: () -> T): T {
    if (SwingUtilities.isEventDispatchThread()) return action()
    val task = FutureTask(action)
    SwingUtilities.invokeAndWait(task)
    return try {
        task.get()
    } catch (exception: ExecutionException) {
        throw exception.cause ?: exception
    }
}

private fun validateBackup(file: File) {
    DriverManager.getConnection(databaseUrl(file)).use { connection ->
        connection.createStatement().use { statement ->
            statement.executeQuery("PRAGMA integrity_check").use { result ->
                check(result.next() && result.getString(1) == "ok") { "ملف النسخة الاحتياطية غير صالح." }
            }
            val expectedTables = setOf(
                "company",
                "task_project",
                "task",
                "idea",
                "job",
                "time_entry",
                "notification",
                "app_setting",
            )
            statement.executeQuery(
                "SELECT name FROM sqlite_master WHERE type = 'table'",
            ).use { result ->
                val foundTables = buildSet {
                    while (result.next()) add(result.getString(1))
                }
                check(foundTables.containsAll(expectedTables)) { "الملف لا يحتوي على نسخة بيانات متوافقة." }
            }
            statement.executeQuery("PRAGMA foreign_key_check").use { result ->
                check(!result.next()) { "ملف النسخة الاحتياطية يحتوي على علاقات غير صالحة." }
            }
        }
    }
}

private fun databaseUrl(file: File): String = "jdbc:sqlite:${file.absolutePath.replace(File.separatorChar, '/')}"

private fun String.sqlQuoted(): String = replace("'", "''")