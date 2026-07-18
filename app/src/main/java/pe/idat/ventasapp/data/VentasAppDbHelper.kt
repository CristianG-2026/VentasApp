package pe.idat.ventasapp.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Crea y actualiza las tablas de la base de datos SQLite
class VentasAppDbHelper(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_VENDEDORES)
        db.execSQL(SQL_CREATE_PRODUCTOS)
        db.execSQL(SQL_CREATE_ORDENES)
        db.execSQL(SQL_CREATE_RESENIAS)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS resenias")
        db.execSQL("DROP TABLE IF EXISTS ordenes")
        db.execSQL("DROP TABLE IF EXISTS productos")
        db.execSQL("DROP TABLE IF EXISTS vendedores")
        onCreate(db)
    }

    companion object {
        private const val NOMBRE_BD = "ventasapp.db"
        private const val VERSION_BD = 1

        private const val SQL_CREATE_VENDEDORES = """
            CREATE TABLE vendedores (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombres TEXT NOT NULL,
                email TEXT NOT NULL,
                password TEXT NOT NULL,
                nombre_tienda TEXT NOT NULL DEFAULT 'Mi tienda'
            )
        """

        private const val SQL_CREATE_PRODUCTOS = """
            CREATE TABLE productos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                vendedor_id INTEGER NOT NULL,
                nombre TEXT NOT NULL,
                descripcion TEXT NOT NULL DEFAULT '',
                precio REAL NOT NULL,
                stock INTEGER NOT NULL,
                FOREIGN KEY (vendedor_id) REFERENCES vendedores(id) ON DELETE CASCADE
            )
        """

        private const val SQL_CREATE_ORDENES = """
            CREATE TABLE ordenes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                vendedor_id INTEGER NOT NULL,
                cliente TEXT NOT NULL,
                total REAL NOT NULL,
                estado TEXT NOT NULL DEFAULT 'Pendiente',
                fecha TEXT NOT NULL,
                FOREIGN KEY (vendedor_id) REFERENCES vendedores(id) ON DELETE CASCADE
            )
        """

        private const val SQL_CREATE_RESENIAS = """
            CREATE TABLE resenias (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                vendedor_id INTEGER NOT NULL,
                autor TEXT NOT NULL,
                comentario TEXT NOT NULL,
                calificacion INTEGER NOT NULL,
                FOREIGN KEY (vendedor_id) REFERENCES vendedores(id) ON DELETE CASCADE
            )
        """
    }
}
