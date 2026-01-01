package com.isfa.sistempemasarankerajinankulitadmin.ui.receipt_shipping

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsReceiptShipping
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityReceiptShippingBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.MainActivity
import okhttp3.RequestBody
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReceiptShippingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReceiptShippingBinding
    private lateinit var receiptUploadViewModel: ReceiptShippingViewModel
    private var idOrder: Int? = null
    private var currentImageUri: Uri? = null
    private var noResi: RequestBody? = null
    private var multipartBody: MultipartBody.Part? = null

    private val launcherGallery = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            currentImageUri = uri
            showImage()
        } else {
            showToast("Tidak ada gambar yang dipilih")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReceiptShippingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        setupViewModel()
        getReceiptShipping()
        observeViewModel()
        setupListeners()
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        receiptUploadViewModel = ViewModelProvider(this, factory).get(ReceiptShippingViewModel::class.java)
    }

    private fun setupListeners() {
        binding.ibProofFotoReceiptShipping.setOnClickListener {
            startGallery()
        }

        binding.btnUploadReceiptShipping.setOnClickListener {
            handleUploadButtonClick()
        }
    }

    private fun observeViewModel() {
        receiptUploadViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        receiptUploadViewModel.data.observe(this) { results ->
            if (results != null) {
                setData(results)
            }
        }

        receiptUploadViewModel.message.observe(this) { message ->
            showToast(message)
        }

        receiptUploadViewModel.error.observe(this) { errorMsg ->
            Log.e("ProofUploadActivity", "Error: $errorMsg")
        }

        receiptUploadViewModel.dataReceiptShippingUpload.observe(this) { results ->
            if (results != null) {
                displayUploadedImage(results.fotoResi)

                showToast("Resi Pengirimam berhasil diupload!")

                // Optional: Kembali ke halaman sebelumnya setelah delay
                Handler(Looper.getMainLooper()).postDelayed({
                    finish()
                }, 2000)
            }
        }
    }

    private fun getReceiptShipping() {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)

        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idOrder != 0) {
            receiptUploadViewModel.getReceiptShipping("Bearer $token", idOrder!!)
        } else {
            showToast("Token atau ID pesanan tidak ditemukan")
            finish()
        }
    }

    private fun setData(data: ResultsReceiptShipping?) {
        idOrder = intent.getIntExtra(EXTRAIDORDER, 0)
        binding.ivContentResiPengirimanIdPesanan.text = getString(R.string.id_order_default, idOrder.toString())
        binding.ivContentResiPengirimanTanggal.text = data?.tanggal
        binding.ivContentResiPengirimanNamaUser.text = data?.fullname

        if(!data?.noResi.isNullOrEmpty()) {
            binding.etResiPengiriman.setText(data?.noResi)
        } else {
            binding.etResiPengiriman.setText("")
        }

        if (!data?.fotoResi.isNullOrEmpty()) {
            // Sudah ada gambar → tampilkan dari server
            displayUploadedImage(data?.fotoResi)
            binding.btnUploadReceiptShipping.text = "Ganti Resi Pengiriman"
        } else {
            // Belum ada gambar → tampilkan placeholder
            binding.ibProofFotoReceiptShipping.setImageResource(R.drawable.default_foto)
            binding.btnUploadReceiptShipping.text = "Upload Resi Pengiriman"
            binding.btnUploadReceiptShipping.isEnabled = false
        }
    }

    private fun startGallery() {
        launcherGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun handleUploadButtonClick() {
        // Validasi input
        if (!validateInputs()) {
            return
        }

        // Persiapkan data untuk upload
        prepareUploadData()

        // Upload ke server
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token == null || idOrder == null || idOrder == 0) {
            showToast("Token atau ID pesanan tidak ditemukan")
            return
        }

        if (noResi == null || multipartBody == null) {
            showToast("Data tidak lengkap")
            return
        }

        receiptUploadViewModel.uploadProofOfPayment("Bearer $token", idOrder!!, noResi!!, multipartBody!!)

        // Navigasi setelah upload
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this@ReceiptShippingActivity, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_PESANAN_MASUK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            finish()
        }, 1500)
    }

    private fun validateInputs(): Boolean {
        val resiText = binding.etResiPengiriman.text.toString().trim()

        when {
            resiText.isEmpty() -> {
                showToast("Isi No Resi terlebih dahulu")
                return false
            }
            currentImageUri == null -> {
                showToast("Pilih gambar terlebih dahulu")
                return false
            }
            else -> return true
        }
    }

    private fun prepareUploadData() {
        val resiText = binding.etResiPengiriman.text.toString().trim()
        noResi = RequestBody.create("text/plain".toMediaType(), resiText)

        Log.d("ReceiptShipping", "No Resi yang akan dikirim: $resiText")
        Log.d("ReceiptShipping", "RequestBody created: ${noResi != null}")

        uploadProofPayment()
    }

    private fun showImage() {
        currentImageUri?.let { uri ->
            binding.ibProofFotoReceiptShipping.setImageURI(uri)
        }
        binding.btnUploadReceiptShipping.isEnabled = true
    }

    private fun uploadProofPayment() {
        val uri = currentImageUri
        if (uri == null) {
            showToast("Silakan pilih gambar terlebih dahulu")
            return
        }

        if (!isValidImageExtension(this, uri)) {
            showToast("Format file tidak didukung. Gunakan JPG, JPEG, PNG, atau GIF")
            return
        }

        val imageFile = uriToFile(uri, this)
        val extension = getFileExtension(this, uri)
        val mimeType = getMimeType(extension)

        val requestImageFile = imageFile.asRequestBody(mimeType.toMediaType())
        multipartBody = MultipartBody.Part.createFormData(
            "foto_resi",
            imageFile.name,
            requestImageFile
        )

        Log.d("ReceiptShipping", "File name: ${imageFile.name}")
        Log.d("ReceiptShipping", "MIME type: $mimeType")
        Log.d("ReceiptShipping", "MultipartBody created: ${multipartBody != null}")
    }

    private fun getFileExtension(context: Context, uri: Uri): String {
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)

        return when (mimeType) {
            "image/jpeg" -> ".jpg"
            "image/jpg" -> ".jpg"
            "image/png" -> ".png"
            "image/gif" -> ".gif"
            else -> ".jpg"
        }
    }

    private fun getMimeType(extension: String): String {
        return when (extension.lowercase()) {
            ".jpg", ".jpeg" -> "image/jpeg"
            ".png" -> "image/png"
            ".gif" -> "image/gif"
            else -> "image/jpeg"
        }
    }

    private fun createCustomTempFile(context: Context, extension: String = ".jpg"): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val filesDir = context.externalCacheDir
        return File.createTempFile(timeStamp, extension, filesDir)
    }

    private fun uriToFile(imageUri: Uri, context: Context): File {
        val extension = getFileExtension(context, imageUri)
        val myFile = createCustomTempFile(context, extension)
        val inputStream = context.contentResolver.openInputStream(imageUri) as InputStream
        val outputStream = FileOutputStream(myFile)
        val buffer = ByteArray(1024)
        var length: Int
        while (inputStream.read(buffer).also { length = it } > 0) {
            outputStream.write(buffer, 0, length)
        }
        outputStream.close()
        inputStream.close()
        return myFile
    }

    private fun displayUploadedImage(imageUrl: String?) {
        if (imageUrl.isNullOrEmpty()) {
            showToast("URL gambar tidak ditemukan")
            return
        }

        binding.ibProofFotoReceiptShipping.load(BASE_URL + "images/" + imageUrl) {
            placeholder(R.drawable.default_foto)
            error(R.drawable.error_image)
            crossfade(true)
        }

        Log.d("ProofUploadActivity", "Image URL: $imageUrl")
    }

    private fun isValidImageExtension(context: Context, uri: Uri): Boolean {
        val allowedExtensions = setOf(".jpg", ".jpeg", ".png", ".gif")
        val extension = getFileExtension(context, uri)
        return allowedExtensions.contains(extension.lowercase())
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnUploadReceiptShipping.isEnabled = !isLoading
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRAIDORDER = "extra_id_order"
    }
}