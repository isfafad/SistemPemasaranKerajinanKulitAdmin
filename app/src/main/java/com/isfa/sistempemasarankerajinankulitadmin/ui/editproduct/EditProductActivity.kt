package com.isfa.sistempemasarankerajinankulitadmin.ui.editproduct

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import coil.load
import com.isfa.sistempemasarankerajinankulitadmin.MainActivity
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsGetUpdateProduct
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetCategory
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig.Companion.BASE_URL
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityEditProductBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.Locale
import java.io.FileOutputStream
import java.io.InputStream
import java.text.SimpleDateFormat
import java.util.Date


class EditProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditProductBinding
    private lateinit var editProductViewModel: EditProductViewModel
    private var idProduct: Int? = null
    private var quantity: Int = 1
    private var spinner_category: Spinner? = null
    private var idCategory: Int? = null

    private var currentImageUri: Uri? = null
    private var existingImageUrl: String? = null // URL gambar existing dari server
    private var isImageChanged = false // apakah user mengganti gambar

    private val launcherGallery = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            currentImageUri = uri
            isImageChanged = true
            showImage()
        } else {
            showToast("Tidak ada gambar yang dipilih")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        supportActionBar?.hide()

        spinner_category = binding.spinnerKategori

        setupViewModel()
        getUpdateProduct()
        observeViewModel()
        setupListeners()
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        editProductViewModel = ViewModelProvider(this, factory).get(EditProductViewModel::class.java)
    }

    private fun setupListeners() {
        // Klik gambar untuk mengganti
        binding.editProductSection2.ibEditFotoProduk.setOnClickListener {
            startGallery()
        }

        // Plus minus quantity
        binding.editProductSection2.btnPlus.setOnClickListener {
            quantity++
            binding.editProductSection2.tvJumlah.text = quantity.toString()
        }

        binding.editProductSection2.btnMinus.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.editProductSection2.tvJumlah.text = quantity.toString()
            }
        }

        // Button update produk
        binding.editProductSection2.btnEditProduk.setOnClickListener {
            updateProduct()
        }

        binding.editProductSection2.btnHapusProduk.setOnClickListener {
            deleteProduct()
        }
    }

    private fun getUpdateProduct() {
        idProduct = intent.getIntExtra(EXTRAIDPRODUCT, 0)

        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token != null && idProduct != 0) {
            editProductViewModel.getUpdateProduct("Bearer $token", idProduct!!)
        } else {
            showToast("Token atau ID produk tidak ditemukan")
            finish()
        }
    }

    private fun observeViewModel() {
        editProductViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        editProductViewModel.dataGetUpdate.observe(this) { results ->
            if (results != null) {
                setData(results)
            }
        }

        editProductViewModel.dataCategory.observe(this) { results ->
            if (results != null) {
                setSpinnerCategoryProduct(results)
            }
        }

        editProductViewModel.message.observe(this) { message ->
            showToast(message)
        }

        editProductViewModel.error.observe(this) { errorMsg ->
            Log.e("EditProductActivity", "Error: $errorMsg")
        }

        editProductViewModel.messageUpdateProduct.observe(this) { message ->
            if (message != null) {
                showToast("Produk berhasil diupdate!")

                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(this@EditProductActivity, MainActivity::class.java)
                    intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_KELOLA_PRODUK)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }, 1500)
            }
        }

        editProductViewModel.messageDeleteProduct.observe(this) { message ->
            if (message != null) {
                showToast("Produk berhasil dihapus!")

                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(this@EditProductActivity, MainActivity::class.java)
                    intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_KELOLA_PRODUK)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }, 1500)
            }
        }
    }

    private fun setData(data: ResultsGetUpdateProduct?) {
        binding.etNama.setText(data?.nama ?: "")
        binding.etHarga.setText(data?.harga?.toString() ?: "")
        binding.etBerat.setText(data?.beratGram?.toString() ?: "")
        binding.etDetailProduk.setText(data?.deskripsi ?: "")

        quantity = data?.stok ?: 1
        binding.editProductSection2.tvJumlah.text = quantity.toString()

        idCategory = data?.kategoriId
        getCategory()

        existingImageUrl = data?.gambar
        if (!existingImageUrl.isNullOrEmpty()) {
            displayExistingImage(existingImageUrl!!)
        } else {
            binding.editProductSection2.ibEditFotoProduk.setImageResource(R.drawable.default_foto)
        }
    }

    private fun getCategory() {
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
            editProductViewModel.getCategory("Bearer $token")
        } else {
            showToast("Token tidak ditemukan")
        }
    }

    private fun setSpinnerCategoryProduct(items: List<ResultsItemGetCategory?>) {
        val itemProductCategory = items.map { "${it?.nama}" }
        val adapterCategory = ArrayAdapter(
            this@EditProductActivity, R.layout.spinner_item, itemProductCategory
        )
        adapterCategory.setDropDownViewResource(R.layout.spinner_item)
        spinner_category?.adapter = adapterCategory

        // Set spinner sesuai id category
        idCategory?.let { categoryId ->
            val position = items.indexOfFirst { it?.iD == categoryId }
            if (position != -1) {
                spinner_category?.setSelection(position)
            }
        }

        spinner_category?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                idCategory = items[position]?.iD
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    private fun startGallery() {
        launcherGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun showImage() {
        currentImageUri?.let { uri ->
            binding.editProductSection2.ibEditFotoProduk.apply {
                setImageURI(uri)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }
    }

    private fun displayExistingImage(imageUrl: String) {
        binding.editProductSection2.ibEditFotoProduk.load(BASE_URL + "images/" + imageUrl) {
            placeholder(R.drawable.default_foto)
            error(R.drawable.default_foto)
            crossfade(true)
            listener(
                onSuccess = { _, _ ->
                    binding.editProductSection2.ibEditFotoProduk.scaleType = ImageView.ScaleType.CENTER_CROP
                }
            )
        }

        Log.d("EditProductActivity", "Existing Image URL: ${BASE_URL}images/$imageUrl")
    }

    private fun updateProduct() {
        val namaProduk = binding.etNama.text.toString().trim()
        val hargaProdukStr = binding.etHarga.text.toString().trim()
        val beratProdukStr = binding.etBerat.text.toString().trim()
        val detailProduk = binding.etDetailProduk.text.toString().trim()

        // Validasi input
        when {
            namaProduk.isEmpty() -> {
                showToast("Nama produk tidak boleh kosong")
                binding.etNama.requestFocus()
            }
            hargaProdukStr.isEmpty() -> {
                showToast("Harga produk tidak boleh kosong")
                binding.etHarga.requestFocus()
            }
            beratProdukStr.isEmpty() -> {
                showToast("Berat produk tidak boleh kosong")
                binding.etBerat.requestFocus()
            }
            idCategory == null -> {
                showToast("Pilih kategori produk terlebih dahulu")
            }
            detailProduk.isEmpty() -> {
                showToast("Detail produk tidak boleh kosong")
                binding.etDetailProduk.requestFocus()
            }
            quantity < 1 -> {
                showToast("Stok produk minimal 1")
            }
            else -> {
                // Semua validasi lolos, lakukan update
                uploadUpdateProduct(
                    namaProduk,
                    hargaProdukStr.toInt(),
                    beratProdukStr.toInt(),
                    detailProduk
                )
            }
        }
    }

    private fun uploadUpdateProduct(nama: String, harga: Int, berat: Int, detail: String) {
        idProduct = intent.getIntExtra(EXTRAIDPRODUCT, 0)

        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token == null || idProduct == null) {
            showToast("Token atau ID produk tidak ditemukan")
            return
        }

        val namaBody = nama.toRequestBody("text/plain".toMediaType())
        val deskripsiBody = detail.toRequestBody("text/plain".toMediaType())
        val stokBody = quantity.toString().toRequestBody("text/plain".toMediaType())
        val beratBody = berat.toString().toRequestBody("text/plain".toMediaType())
        val hargaBody = harga.toString().toRequestBody("text/plain".toMediaType())
        val kategoriBody = idCategory.toString().toRequestBody("text/plain".toMediaType())

        val multipartBody = if (isImageChanged && currentImageUri != null) {
            // User mengganti gambar, buat MultipartBody
            val uri = currentImageUri!!

            if (!isValidImageExtension(this, uri)) {
                showToast("Format file tidak didukung. Gunakan JPG, JPEG, PNG, atau GIF")
                return
            }

            val imageFile = uriToFile(uri, this)
            val extension = getFileExtension(this, uri)
            val mimeType = getMimeType(extension)

            val requestImageFile = imageFile.asRequestBody(mimeType.toMediaType())
            MultipartBody.Part.createFormData(
                "gambar",
                imageFile.name,
                requestImageFile
            )
        } else {
            null
        }

        editProductViewModel.updateProduct(
            "Bearer $token",
            idProduct!!,
            namaBody,
            deskripsiBody,
            stokBody,
            beratBody,
            multipartBody,
            hargaBody,
            kategoriBody
        )
    }


    // Helper Functions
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

    private fun isValidImageExtension(context: Context, uri: Uri): Boolean {
        val allowedExtensions = setOf(".jpg", ".jpeg", ".png", ".gif")
        val extension = getFileExtension(context, uri)
        return allowedExtensions.contains(extension.lowercase())
    }

    private fun deleteProduct(){
        idProduct = intent.getIntExtra(EXTRAIDPRODUCT, 0)

        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
            editProductViewModel.deleteProduct("Bearer $token", idProduct!!)
        } else {
            showToast("Token tidak ditemukan")
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            // Tampilkan overlay blur
            binding.loadingOverlay.visibility = View.VISIBLE

            // Disable semua input
            binding.editProductSection2.btnEditProduk.isEnabled = false
            binding.editProductSection2.ibEditFotoProduk.isEnabled = false
            binding.etNama.isEnabled = false
            binding.etHarga.isEnabled = false
            binding.etBerat.isEnabled = false
            binding.etDetailProduk.isEnabled = false
            binding.spinnerKategori.isEnabled = false
            binding.editProductSection2.btnPlus.isEnabled = false
            binding.editProductSection2.btnMinus.isEnabled = false
        } else {
            // Sembunyikan overlay
            binding.loadingOverlay.visibility = View.GONE

            // Enable semua input
            binding.editProductSection2.btnEditProduk.isEnabled = true
            binding.editProductSection2.ibEditFotoProduk.isEnabled = true
            binding.etNama.isEnabled = true
            binding.etHarga.isEnabled = true
            binding.etBerat.isEnabled = true
            binding.etDetailProduk.isEnabled = true
            binding.spinnerKategori.isEnabled = true
            binding.editProductSection2.btnPlus.isEnabled = true
            binding.editProductSection2.btnMinus.isEnabled = true
        }
    }


    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRAIDPRODUCT = "extra_id_product"
    }
}