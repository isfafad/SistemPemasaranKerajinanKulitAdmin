package com.isfa.sistempemasarankerajinankulitadmin.ui.addproduct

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
import com.isfa.sistempemasarankerajinankulitadmin.MainActivity
import com.isfa.sistempemasarankerajinankulitadmin.R
import com.isfa.sistempemasarankerajinankulitadmin.data.repository.DataRepository
import com.isfa.sistempemasarankerajinankulitadmin.data.response.ResultsItemGetCategory
import com.isfa.sistempemasarankerajinankulitadmin.data.retrofit.ApiConfig
import com.isfa.sistempemasarankerajinankulitadmin.databinding.ActivityAddProductBinding
import com.isfa.sistempemasarankerajinankulitadmin.ui.ViewModelFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddProductActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddProductBinding
    private lateinit var addProductViewModel: AddProductViewModel
    private var spinner_category: Spinner? = null
    private var category: String? = null
    private var idCategory: Int? = null
    private var quantity = 1
    private var currentImageUri: Uri? = null
    private var isImageSelected = false

    private val launcherGallery = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            currentImageUri = uri
            isImageSelected = true
            showImage()
        } else {
            showToast("Tidak ada gambar yang dipilih")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        spinner_category = binding.spinnerKategoriAdd

        setupViewModel()
        getCategory()
        observeViewModel()
        setupListeners()

        binding.addProductSection2.tvJumlah.text = quantity.toString()
    }

    private fun setupViewModel() {
        val apiService = ApiConfig.getApiService()
        val repository = DataRepository.getInstance(apiService)
        val factory = ViewModelFactory(repository)
        addProductViewModel = ViewModelProvider(this, factory).get(AddProductViewModel::class.java)
    }

    private fun setupListeners() {
        // Klik gambar untuk membuka galeri
        binding.addProductSection2.ibAddFotoProduk.setOnClickListener {
            startGallery()
        }

        // Plus minus quantity
        binding.addProductSection2.btnPlusAdd.setOnClickListener {
            quantity++
            binding.addProductSection2.tvJumlah.text = quantity.toString()
        }

        binding.addProductSection2.btnMinusAdd.setOnClickListener {
            if (quantity > 1) {
                quantity--
                binding.addProductSection2.tvJumlah.text = quantity.toString()
            }
        }

        // Tombol tambahkan produk
        binding.addProductSection2.btnTambahkanProduk.setOnClickListener {
            addProduct()
        }
    }

    private fun getCategory() {
        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)
        if (token != null) {
            addProductViewModel.getCategory("Bearer $token")
        } else {
            showToast("Token tidak ditemukan")
        }
    }

    private fun observeViewModel() {
        addProductViewModel.loading.observe(this) { isLoading ->
            showLoading(isLoading)
        }

        addProductViewModel.dataCategory.observe(this) { results ->
            if (results != null) {
                setSpinnerCategoryProduct(results)
            }
        }

        addProductViewModel.message.observe(this) { message ->
            showToast(message)
        }

        addProductViewModel.error.observe(this) { errorMsg ->
            Log.e("AddProductActivity", "Error: $errorMsg")
        }

        addProductViewModel.messageAddProduct.observe(this) { message ->
            if (message != null) {
                showToast(message)

                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(this@AddProductActivity, MainActivity::class.java)
                    intent.putExtra(MainActivity.EXTRA_TARGET_FRAGMENT, MainActivity.FRAGMENT_KELOLA_PRODUK)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }, 1500)
            }
        }
    }

    private fun setSpinnerCategoryProduct(items: List<ResultsItemGetCategory?>) {
        val itemProductCategory = items.map { "${it?.nama}" }
        val adapterCategory = ArrayAdapter(
            this@AddProductActivity, R.layout.spinner_item, itemProductCategory
        )
        adapterCategory.setDropDownViewResource(R.layout.spinner_item)
        spinner_category?.adapter = adapterCategory
        spinner_category?.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedItemCategory = parent.getItemAtPosition(position).toString()
                category = selectedItemCategory
                idCategory = items[position]?.iD
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }
    }

    private fun startGallery() {
        launcherGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun showImage() {
        currentImageUri?.let { uri ->
            binding.addProductSection2.ibAddFotoProduk.apply {
                setImageURI(uri)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }
    }

    private fun addProduct() {
        val namaProduk = binding.etNamaAdd.text.toString().trim()
        val hargaProdukStr = binding.etHargaAdd.text.toString().trim()
        val beratProdukStr = binding.etBeratAdd.text.toString().trim()
        val detailProduk = binding.etDetailProdukAdd.text.toString().trim()

        // Validasi input
        when {
            namaProduk.isEmpty() -> {
                showToast("Nama produk tidak boleh kosong")
                binding.etNamaAdd.requestFocus()
            }
            hargaProdukStr.isEmpty() -> {
                showToast("Harga produk tidak boleh kosong")
                binding.etHargaAdd.requestFocus()
            }
            beratProdukStr.isEmpty() -> {
                showToast("Berat produk tidak boleh kosong")
                binding.etBeratAdd.requestFocus()
            }
            idCategory == null -> {
                showToast("Pilih kategori produk terlebih dahulu")
            }
            detailProduk.isEmpty() -> {
                showToast("Detail produk tidak boleh kosong")
                binding.etDetailProdukAdd.requestFocus()
            }
            !isImageSelected || currentImageUri == null -> {
                showToast("Pilih gambar produk terlebih dahulu")
            }
            quantity < 1 -> {
                showToast("Stok produk minimal 1")
            }
            else -> {
                // Semua validasi lolos, lakukan upload
                uploadProduct(namaProduk, hargaProdukStr.toInt(), beratProdukStr.toInt(), detailProduk)
            }
        }
    }

    private fun uploadProduct(nama: String, harga: Int, berat: Int, detail: String) {
        val uri = currentImageUri ?: return

        if (!isValidImageExtension(this, uri)) {
            showToast("Format file tidak didukung. Gunakan JPG, JPEG, PNG, atau GIF")
            return
        }

        val namaBody = nama.toRequestBody("text/plain".toMediaType())
        val deskripsiBody = detail.toRequestBody("text/plain".toMediaType())
        val stokBody = quantity.toString().toRequestBody("text/plain".toMediaType())
        val beratBody = berat.toString().toRequestBody("text/plain".toMediaType())
        val hargaBody = harga.toString().toRequestBody("text/plain".toMediaType())
        val kategoriBody = idCategory.toString().toRequestBody("text/plain".toMediaType())

        val sharedPrefToken = getSharedPreferences("TokenAdminPref", Context.MODE_PRIVATE)
        val token = sharedPrefToken.getString("token", null)

        if (token == null) {
            showToast("Token tidak ditemukan")
            return
        }

        val imageFile = uriToFile(uri, this)
        val extension = getFileExtension(this, uri)
        val mimeType = getMimeType(extension)

        val requestImageFile = imageFile.asRequestBody(mimeType.toMediaType())
        val multipartBody = MultipartBody.Part.createFormData(
            "gambar",
            imageFile.name,
            requestImageFile
        )

        // Panggil ViewModel untuk add product
        addProductViewModel.addProduct(
            "Bearer $token",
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

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            // Tampilkan overlay blur
            binding.loadingOverlay.visibility = View.VISIBLE

            // Disable semua input
            binding.addProductSection2.btnTambahkanProduk.isEnabled = false
            binding.addProductSection2.ibAddFotoProduk.isEnabled = false
            binding.etNamaAdd.isEnabled = false
            binding.etHargaAdd.isEnabled = false
            binding.etBeratAdd.isEnabled = false
            binding.etDetailProdukAdd.isEnabled = false
            binding.spinnerKategoriAdd.isEnabled = false
        } else {
            // Sembunyikan overlay
            binding.loadingOverlay.visibility = View.GONE

            // Enable semua input
            binding.addProductSection2.btnTambahkanProduk.isEnabled = true
            binding.addProductSection2.ibAddFotoProduk.isEnabled = true
            binding.etNamaAdd.isEnabled = true
            binding.etHargaAdd.isEnabled = true
            binding.etBeratAdd.isEnabled = true
            binding.etDetailProdukAdd.isEnabled = true
            binding.spinnerKategoriAdd.isEnabled = true
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}