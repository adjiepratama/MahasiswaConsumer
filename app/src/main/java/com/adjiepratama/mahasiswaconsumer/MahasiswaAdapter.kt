package com.adjiepratama.mahasiswaconsumer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MahasiswaAdapter(
    private var listMahasiswa: List<Mahasiswa>,
    private val onItemClick: (Mahasiswa) -> Unit,
    private val onItemLongClick: (Mahasiswa) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.MahasiswaViewHolder>() {

    class MahasiswaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNama)
        val tvNimProdi: TextView = view.findViewById(R.id.tvNimProdi)
        val tvSemesterIpk: TextView = view.findViewById(R.id.tvSemesterIpk)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MahasiswaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mahasiswa, parent, false)
        return MahasiswaViewHolder(view)
    }

    override fun onBindViewHolder(holder: MahasiswaViewHolder, position: Int) {
        val mhs = listMahasiswa[position]

        holder.tvNama.text = mhs.nama
        holder.tvNimProdi.text = "${mhs.nim} - ${mhs.prodi}"
        holder.tvSemesterIpk.text = "Semester: ${mhs.semester} | IPK: ${mhs.ipk}"


        holder.itemView.setOnClickListener {
            onItemClick(mhs)
        }


        holder.itemView.setOnLongClickListener {
            onItemLongClick(mhs)
            true
        }
    }

    override fun getItemCount() = listMahasiswa.size

    // Fungsi untuk memperbarui data saat ada filter atau data baru
    fun updateData(newList: List<Mahasiswa>) {
        listMahasiswa = newList
        notifyDataSetChanged()
    }
}