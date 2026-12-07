package com.example.camerahomework

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private var button: Button? = null
    private var imageView: ImageView? = null
    private var imageFilePath: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        button = findViewById(R.id.button)
        imageView = findViewById(R.id.image)

        // Восстанавливаем путь к файлу после пересоздания Activity
        imageFilePath = savedInstanceState?.getString(STATE_IMAGE_PATH) ?: ""

        requestStoragePermissionIfNeeded()

        button?.setOnClickListener { openCameraIntent() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_IMAGE_PATH, imageFilePath)
    }

    private fun requestStoragePermissionIfNeeded() {
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                    REQUEST_PERMISSION
                )
            }
        }
    }

    private fun openCameraIntent() {
        val pictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (pictureIntent.resolveActivity(packageManager) == null) {
            Toast.makeText(this, "Приложение камеры не найдено", Toast.LENGTH_SHORT).show()
            return
        }

        val photoFile: File = try {
            createImageFile()
        } catch (e: IOException) {
            Log.e("MAIN_LOG", "Ошибка создания файла", e)
            return
        }

        val photoUri: Uri = FileProvider.getUriForFile(
            this,
            "$packageName.provider",
            photoFile
        )
        pictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        startActivityForResult(pictureIntent, REQUEST_IMAGE)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSION && grantResults.isNotEmpty()) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Спасибо за разрешение", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Без разрешения съёмка может не работать", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMAGE) {
            when (resultCode) {
                Activity.RESULT_OK -> {
                    if (imageFilePath.isNotEmpty()) {
                        imageView?.setImageURI(Uri.parse(imageFilePath))
                    }
                }
                Activity.RESULT_CANCELED -> {
                    Toast.makeText(this, "Вы отменили операцию", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "IMG_" + timeStamp + "_"
        val storageDir: File? = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: throw IOException("Внешнее хранилище недоступно")
        val image: File = File.createTempFile(imageFileName, ".jpg", storageDir)
        imageFilePath = image.absolutePath
        return image
    }

    companion object {
        const val REQUEST_IMAGE = 100
        const val REQUEST_PERMISSION = 200
        private const val STATE_IMAGE_PATH = "state_image_path"
    }
}