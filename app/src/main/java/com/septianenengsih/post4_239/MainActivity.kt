package com.septianenengsih.post4_239

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnSimpanData: Button
    private lateinit var btnResetData: Button
    private lateinit var etNamaLengkap: EditText
    private lateinit var etNIK: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRT: EditText
    private lateinit var etRW: EditText
    private lateinit var rgJenisKelamin: RadioGroup
    private lateinit var spinnerStatusPernikahan: Spinner
    private lateinit var tvDaftarWarga: TextView

    private lateinit var db: WargaDatabase
    private lateinit var dao: WargaDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnSimpanData = findViewById(R.id.btnSimpanData)
        btnResetData = findViewById(R.id.btnResetData)
        etNamaLengkap = findViewById(R.id.etNamaLengkap)
        etNIK = findViewById(R.id.etNIK)
        etKabupaten = findViewById(R.id.etKabupaten)
        etKecamatan = findViewById(R.id.etKecamatan)
        etDesa = findViewById(R.id.etDesa)
        etRT = findViewById(R.id.etRT)
        etRW = findViewById(R.id.etRW)
        rgJenisKelamin = findViewById(R.id.rgJenisKelamin)
        spinnerStatusPernikahan = findViewById(R.id.spinnerStatusPernikahan)
        tvDaftarWarga = findViewById(R.id.tvDaftarWarga)

        db = WargaDatabase.getDatabase(applicationContext)
        dao = db.wargaDao()

        loadDataWarga()

        btnSimpanData.setOnClickListener {
            simpanData()
        }

        btnResetData.setOnClickListener {
            resetData()
        }
    }

    private fun clearForm() {
        etNamaLengkap.text?.clear()
        etNIK.text?.clear()
        etKabupaten.text?.clear()
        etKecamatan.text?.clear()
        etDesa.text?.clear()
        etRT.text?.clear()
        etRW.text?.clear()
        rgJenisKelamin.check(R.id.rbLakiLaki)
        spinnerStatusPernikahan.setSelection(0)
    }

    private fun loadDataWarga() {
        val wargaList = dao.getAllWarga()
        if (wargaList.isEmpty()) {
            tvDaftarWarga.text = "Belum ada data warga yang tersimpan."
        } else {
            val stringBuilder = StringBuilder()
            wargaList.forEachIndexed { index, warga ->
                stringBuilder.append("${index + 1}. ${warga.nama} (${warga.jenisKelamin}) - ${warga.statusPernikahan}\n")
                stringBuilder.append("   NIK: ${warga.nik}\n")
                stringBuilder.append("   Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}\n\n")
            }
            tvDaftarWarga.text = stringBuilder.toString()
        }
    }

    private fun simpanData() {
        val nama = etNamaLengkap.text?.toString()?.trim().orEmpty()
        val nik = etNIK.text?.toString()?.trim().orEmpty()
        val kabupaten = etKabupaten.text?.toString()?.trim().orEmpty()
        val kecamatan = etKecamatan.text?.toString()?.trim().orEmpty()
        val desa = etDesa.text?.toString()?.trim().orEmpty()
        val rt = etRT.text?.toString()?.trim().orEmpty()
        val rw = etRW.text?.toString()?.trim().orEmpty()
        val selectedJenisKelaminId = rgJenisKelamin.checkedRadioButtonId
        val jenisKelamin = if (selectedJenisKelaminId == R.id.rbLakiLaki) "Laki-Laki" else "Perempuan"
        val statusPernikahan = spinnerStatusPernikahan.selectedItem?.toString().orEmpty()

        if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() ||
            desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        if (nik.length != 16) {
            Toast.makeText(this, "NIK harus terdiri dari 16 digit!", Toast.LENGTH_SHORT).show()
            return
        }

        val warga = Warga(
            nama = nama, nik = nik, kabupaten = kabupaten, kecamatan = kecamatan,
            desa = desa, rt = rt, rw = rw, jenisKelamin = jenisKelamin,
            statusPernikahan = statusPernikahan
        )

        dao.insert(warga)
        Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
        loadDataWarga()
        clearForm()
    }

    private fun resetData() {
        dao.clearAndResetAllData()
        Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
        clearForm()
        loadDataWarga()
    }
}