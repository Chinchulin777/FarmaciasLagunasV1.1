package com.example.farmacialagunas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FarmaciaDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "farmacia_lagunas.db";
    private static final int DATABASE_VERSION = 2;

    // TABLA PROVEEDORES
    public static final String TABLA_PROVEEDORES = "proveedores";
    public static final String KEY_PROV_ID = "id";
    public static final String KEY_PROV_NOMBRE = "nombre";
    public static final String KEY_PROV_TIPO = "tipo";
    public static final String KEY_PROV_TELEFONO = "telefono";
    public static final String KEY_PROV_CORREO = "correo";
    public static final String KEY_PROV_UBICACION = "ubicacion";
    public static final String KEY_PROV_ESTADO = "estado";

    // TABLA MEDICAMENTOS (INVENTARIO)
    public static final String TABLA_MEDICAMENTOS = "medicamentos";
    public static final String KEY_MED_ID = "id";
    public static final String KEY_MED_NOMBRE = "nombre";
    public static final String KEY_MED_PRINCIPIO = "principio_activo";
    public static final String KEY_MED_STOCK = "stock";
    public static final String KEY_MED_LOTE = "lote";
    public static final String KEY_MED_VENCIMIENTO = "fecha_vencimiento";

    // TABLA MOVIMIENTOS (ENTRADAS / SALIDAS)
    public static final String TABLA_MOVIMIENTOS = "movimientos";
    public static final String KEY_MOV_ID = "id";
    public static final String KEY_MOV_MED_ID = "medicamento_id";
    public static final String KEY_MOV_TIPO = "tipo"; // "Entrada" o "Salida"
    public static final String KEY_MOV_CANTIDAD = "cantidad";
    public static final String KEY_MOV_LOTE = "lote";
    public static final String KEY_MOV_FECHA = "fecha";

    public static final String KEY_MOV_PROVEEDOR = "proveedor";
    public FarmaciaDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Crear tabla Proveedores
        String CREATE_PROVEEDORES_TABLE = "CREATE TABLE " + TABLA_PROVEEDORES + "("
                + KEY_PROV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_PROV_NOMBRE + " TEXT,"
                + KEY_PROV_TIPO + " TEXT,"
                + KEY_PROV_TELEFONO + " TEXT,"
                + KEY_PROV_CORREO + " TEXT,"
                + KEY_PROV_UBICACION + " TEXT,"
                + KEY_PROV_ESTADO + " TEXT" + ")";
        db.execSQL(CREATE_PROVEEDORES_TABLE);

        // Crear tabla Medicamentos
        String CREATE_MEDICAMENTOS_TABLE = "CREATE TABLE " + TABLA_MEDICAMENTOS + "("
                + KEY_MED_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_MED_NOMBRE + " TEXT,"
                + KEY_MED_PRINCIPIO + " TEXT,"
                + KEY_MED_STOCK + " INTEGER,"
                + KEY_MED_LOTE + " TEXT,"
                + KEY_MED_VENCIMIENTO + " TEXT" + ")";
        db.execSQL(CREATE_MEDICAMENTOS_TABLE);

        // Crear tabla Movimientos
        String CREATE_MOVIMIENTOS_TABLE = "CREATE TABLE " + TABLA_MOVIMIENTOS + "("
                + KEY_MOV_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_MOV_MED_ID + " INTEGER,"
                + KEY_MOV_TIPO + " TEXT,"
                + KEY_MOV_CANTIDAD + " INTEGER,"
                + KEY_MOV_LOTE + " TEXT,"
                + KEY_MOV_FECHA + " TEXT,"
                + KEY_MOV_PROVEEDOR + " TEXT" + ")";
        db.execSQL(CREATE_MOVIMIENTOS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_MOVIMIENTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_MEDICAMENTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_PROVEEDORES);
        onCreate(db);
    }

    // MÉTODOS CRUD PARA MEDICAMENTOS / INVENTARIO


    public boolean actualizarMedicamentoCompleto(int id, String nombre, String principio, int stock, String lote, String vencimiento) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(KEY_MED_NOMBRE, nombre);
        values.put(KEY_MED_PRINCIPIO, principio);
        values.put(KEY_MED_STOCK, stock);
        values.put(KEY_MED_LOTE, lote);
        values.put(KEY_MED_VENCIMIENTO, vencimiento);

        // Actualizamos filtrando estrictamente por el ID único del medicamento
        int filasAfectadas = db.update(TABLA_MEDICAMENTOS, values, KEY_MED_ID + " = ?", new String[]{String.valueOf(id)});
        return filasAfectadas > 0;
    }
    public long insertarMedicamento(String nombre, String principio, int stock, String lote, String vencimiento) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_MED_NOMBRE, nombre);
        values.put(KEY_MED_PRINCIPIO, principio);
        values.put(KEY_MED_STOCK, stock);
        values.put(KEY_MED_LOTE, lote);
        values.put(KEY_MED_VENCIMIENTO, vencimiento);
        return db.insert(TABLA_MEDICAMENTOS, null, values);
    }

    public Cursor obtenerTodosLosMedicamentos() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_MEDICAMENTOS, null);
    }

    public Cursor buscarMedicamentos(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + TABLA_MEDICAMENTOS + " WHERE " +
                KEY_MED_NOMBRE + " LIKE ? OR " + KEY_MED_PRINCIPIO + " LIKE ?";
        return db.rawQuery(sql, new String[]{"%" + query + "%", "%" + query + "%"});
    }

    public Cursor obtenerMedicamentoPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + TABLA_MEDICAMENTOS + " WHERE " + KEY_MED_ID + " = ?";
        return db.rawQuery(sql, new String[]{String.valueOf(id)});
    }

    public boolean actualizarStock(String nombreMedicamento, int cantidad, String tipoMovimiento) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Buscar el medicamento actual para saber su stock actual
        Cursor cursor = db.rawQuery("SELECT " + KEY_MED_STOCK + " FROM " + TABLA_MEDICAMENTOS + " WHERE " + KEY_MED_NOMBRE + " = ?", new String[]{nombreMedicamento});
        if (cursor.moveToFirst()) {
            int stockActual = cursor.getInt(0);
            cursor.close();

            int nuevoStock = tipoMovimiento.equalsIgnoreCase("Entrada") ? (stockActual + cantidad) : (stockActual - cantidad);
            if (nuevoStock < 0) nuevoStock = 0; // Prevenir stocks negativos

            ContentValues values = new ContentValues();
            values.put(KEY_MED_STOCK, nuevoStock);

            int filasAfectadas = db.update(TABLA_MEDICAMENTOS, values, KEY_MED_NOMBRE + " = ?", new String[]{nombreMedicamento});
            return filasAfectadas > 0;
        }
        cursor.close();
        return false;
    }

    // Reemplaza el método viejo por este nuevo:
    public long registrarMovimiento(String nombreMed, String tipo, int cantidad, String lote, String fecha, String proveedor) { // <-- Agregamos el parámetro al final
        SQLiteDatabase db = this.getWritableDatabase();

        // Primero actualizamos el stock en el inventario
        actualizarStock(nombreMed, cantidad, tipo);

        // Guardamos el registro histórico del movimiento
        ContentValues values = new ContentValues();
        values.put(KEY_MOV_TIPO, tipo);
        values.put(KEY_MOV_CANTIDAD, cantidad);
        values.put(KEY_MOV_LOTE, lote);
        values.put(KEY_MOV_FECHA, fecha);
        values.put(KEY_MOV_PROVEEDOR, proveedor); // <-- AGREGA ESTA LÍNEA PARA GUARDARLO

        // Para simplificar, guardamos el nombre del medicamento directo o buscamos su ID
        Cursor cursor = db.rawQuery("SELECT " + KEY_MED_ID + " FROM " + TABLA_MEDICAMENTOS + " WHERE " + KEY_MED_NOMBRE + " = ?", new String[]{nombreMed});
        int medId = -1;
        if (cursor.moveToFirst()) {
            medId = cursor.getInt(0);
        }
        cursor.close();

        values.put(KEY_MOV_MED_ID, medId);
        return db.insert(TABLA_MOVIMIENTOS, null, values);
    }


    public long insertarProveedor(String nombre, String tipo, String telefono, String correo, String ubicacion, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_PROV_NOMBRE, nombre);
        values.put(KEY_PROV_TIPO, tipo);
        values.put(KEY_PROV_TELEFONO, telefono);
        values.put(KEY_PROV_CORREO, correo);
        values.put(KEY_PROV_UBICACION, ubicacion);
        values.put(KEY_PROV_ESTADO, estado);
        return db.insert(TABLA_PROVEEDORES, null, values);
    }

    public Cursor obtenerTodosLosProveedores() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_PROVEEDORES, null);
    }


    public String obtenerUltimoProveedor(int medicamentoId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String proveedor = "No asignado";

        // Buscamos en la tabla de movimientos el último registro de tipo "Entrada" para este medicamento
        String sql = "SELECT " + KEY_MOV_PROVEEDOR + " FROM " + TABLA_MOVIMIENTOS +
                " WHERE " + KEY_MOV_MED_ID + " = ? AND " + KEY_MOV_TIPO + " = 'Entrada'" +
                " ORDER BY " + KEY_MOV_ID + " DESC LIMIT 1";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(medicamentoId)});
        if (cursor.moveToFirst()) {
            proveedor = cursor.getString(0);
        }
        cursor.close();
        return proveedor;
    }

    // 1. Cuenta todos los medicamentos registrados en el inventario
    public int obtenerTotalMedicamentos() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLA_MEDICAMENTOS, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    public int obtenerContadorStockBajo(int limiteCritico) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLA_MEDICAMENTOS +
                " WHERE " + KEY_MED_STOCK + " <= ?", new String[]{String.valueOf(limiteCritico)});
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }
    // METODO PARA ELIMINAR PROVEEDORES
    public int eliminarProveedor(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLA_PROVEEDORES, KEY_PROV_ID + " = ?", new String[]{String.valueOf(id)});
    }
    // AGREGA ESTO AL FINAL DE TU FarmaciaDbHelper.java
    public boolean actualizarUltimoProveedor(int medicamentoId, String nuevoProveedor) {
        SQLiteDatabase db = this.getWritableDatabase();

        // 1. Buscamos el ID del último movimiento de 'Entrada' para este medicamento
        String sql = "SELECT " + KEY_MOV_ID + " FROM " + TABLA_MOVIMIENTOS +
                " WHERE " + KEY_MOV_MED_ID + " = ? AND " + KEY_MOV_TIPO + " = 'Entrada'" +
                " ORDER BY " + KEY_MOV_ID + " DESC LIMIT 1";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(medicamentoId)});
        int idMovimiento = -1;

        if (cursor.moveToFirst()) {
            idMovimiento = cursor.getInt(0);
        }
        cursor.close();

        // 2. Si encontramos el movimiento, actualizamos su proveedor
        if (idMovimiento != -1) {
            ContentValues values = new ContentValues();
            values.put(KEY_MOV_PROVEEDOR, nuevoProveedor);

            int filasAfectadas = db.update(TABLA_MOVIMIENTOS, values, KEY_MOV_ID + " = ?", new String[]{String.valueOf(idMovimiento)});
            return filasAfectadas > 0;
        }

        return false;
    }
}