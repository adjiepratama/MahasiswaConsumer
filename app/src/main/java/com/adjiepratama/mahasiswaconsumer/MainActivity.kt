package com.adjiepratama.mahasiswaconsumer

import android.content.ContentValues
import android.database.Cursor
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.loader.app.LoaderManager
import androidx.loader.content.CursorLoader
import androidx.loader.content.Loader
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.adjiepratama.mahasiswaconsumer.MahasiswaContract.MahasiswaEntry


class MainActivity : AppCompatActivity(), LoaderManager.LoaderCallbacks<Cursor> {

    private lateinit var adapter: MahasiswaAdapter
    private lateinit var spinnerFilter: Spinner
    private val LOADER_ID = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inisialisasi RecyclerView & Adapter
        val rvMahasiswa = findViewById<RecyclerView>(R.id.rvMahasiswa)
        rvMahasiswa.layoutManager = LinearLayoutManager(this)

        adapter = MahasiswaAdapter(emptyList(),
            onItemClick = { mhs ->

                Toast.makeText(this, "Detail: ${mhs.nama} (Semester ${mhs.semester}, IPK: ${mhs.ipk})", Toast.LENGTH_LONG).show()
            },
            onItemLongClick = { mhs ->

                tampilkanDialogHapus(mhs)
            }
        )
        rvMahasiswa.adapter = adapter

        // 2. Setup Spinner Filter
        spinnerFilter = findViewById(R.id.spinnerFilter)
        val listProdi = arrayOf("Semua Prodi", "Teknik Informatika", "Sistem Informasi", "Ilmu Komputer")
        spinnerFilter.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listProdi)

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                LoaderManager.getInstance(this@MainActivity).restartLoader(LOADER_ID, null, this@MainActivity)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // 3. Setup Tombol Tambah
        findViewById<Button>(R.id.btnTambahData).setOnClickListener {
            tampilkanDialogTambah()
        }

        // 4. Mulai memuat data dari Provider
        LoaderManager.getInstance(this).initLoader(LOADER_ID, null, this)
    }

    //  FUNGSI UNTUK CONTENT RESOLVER
    private fun tampilkanDialogTambah() {
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_tambah_mahasiswa, null)

        AlertDialog.Builder(this)
            .setTitle("Tambah Mahasiswa")
            .setView(view)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = view.findViewById<EditText>(R.id.etNama).text.toString()
                val nim = view.findViewById<EditText>(R.id.etNim).text.toString()
                val prodi = view.findViewById<EditText>(R.id.etProdi).text.toString()
                val smt = view.findViewById<EditText>(R.id.etSemester).text.toString().toIntOrNull() ?: 1
                val ipk = view.findViewById<EditText>(R.id.etIpk).text.toString().toDoubleOrNull() ?: 0.0

                if (nama.isNotEmpty() && nim.isNotEmpty()) {
                    //  Membungkus data dan mengirimkannya ke Provider
                    val values = ContentValues().apply {
                        put(MahasiswaEntry.COLUMN_NAMA, nama)
                        put(MahasiswaEntry.COLUMN_NIM, nim)
                        put(MahasiswaEntry.COLUMN_PRODI, prodi)
                        put(MahasiswaEntry.COLUMN_SEMESTER, smt)
                        put(MahasiswaEntry.COLUMN_IPK, ipk)
                    }
                    contentResolver.insert(MahasiswaEntry.CONTENT_URI, values)
                    Toast.makeText(this, "Data dikirim ke Provider!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun tampilkanDialogHapus(mhs: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus ${mhs.nama} dari Server Provider?")
            .setPositiveButton("Ya, Hapus") { _, _ ->

                val uriHapus = MahasiswaEntry.CONTENT_URI.buildUpon().appendPath(mhs.id.toString()).build()
                contentResolver.delete(uriHapus, null, null)
                Toast.makeText(this, "Data berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    //  FUNGSI CURSOR LOADER (BACKGROUND THREAD)

    override fun onCreateLoader(id: Int, args: Bundle?): Loader<Cursor> {
        val prodiPilihan = spinnerFilter.selectedItem.toString()
        var selection: String? = null
        var selectionArgs: Array<String>? = null


        if (prodiPilihan != "Semua Prodi") {
            selection = "${MahasiswaEntry.COLUMN_PRODI} = ?"
            selectionArgs = arrayOf(prodiPilihan)
        }


        return CursorLoader(
            this,
            MahasiswaEntry.CONTENT_URI,
            null,
            selection,
            selectionArgs,
            null
        )
    }

    override fun onLoadFinished(loader: Loader<Cursor>, data: Cursor?) {
        val list = ArrayList<Mahasiswa>()
        if (data != null && data.moveToFirst()) {
            do {
                list.add(
                    Mahasiswa(
                        id = data.getInt(data.getColumnIndexOrThrow(MahasiswaEntry.COLUMN_ID)),
                        nama = data.getString(data.getColumnIndexOrThrow(MahasiswaEntry.COLUMN_NAMA)),
                        nim = data.getString(data.getColumnIndexOrThrow(MahasiswaEntry.COLUMN_NIM)),
                        prodi = data.getString(data.getColumnIndexOrThrow(MahasiswaEntry.COLUMN_PRODI)),
                        semester = data.getInt(data.getColumnIndexOrThrow(MahasiswaEntry.COLUMN_SEMESTER)),
                        ipk = data.getDouble(data.getColumnIndexOrThrow(MahasiswaEntry.COLUMN_IPK))
                    )
                )
            } while (data.moveToNext())
        }

        adapter.updateData(list)
    }

    override fun onLoaderReset(loader: Loader<Cursor>) {
        adapter.updateData(emptyList())
    }
}