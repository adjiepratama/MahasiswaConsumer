package com.adjiepratama.mahasiswaconsumer
import android.net.Uri
import android.provider.BaseColumns
object MahasiswaContract {
    const val AUTHORITY = "com.adjiepratama.mahasiswaprovider"
    val BASE_CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY")
    const val PATH_MAHASISWA = "mahasiswa"
    object MahasiswaEntry : BaseColumns {
        val CONTENT_URI: Uri = Uri.withAppendedPath(BASE_CONTENT_URI, PATH_MAHASISWA)

        const val COLUMN_ID = BaseColumns._ID
        const val COLUMN_NAMA = "nama"
        const val COLUMN_NIM = "nim"
        const val COLUMN_PRODI = "prodi"
        const val COLUMN_SEMESTER = "semester"
        const val COLUMN_IPK = "ipk"
    }
}