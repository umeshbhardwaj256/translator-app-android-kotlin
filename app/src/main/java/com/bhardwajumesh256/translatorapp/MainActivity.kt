package com.bhardwajumesh256.translatorapp

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.*
import org.w3c.dom.Text

class MainActivity : AppCompatActivity() {

    private lateinit var inputText: EditText
    private lateinit var translateButton: Button
    private lateinit var outputText: TextView
    private lateinit var translator: Translator
    private lateinit var sourceLngTextView:TextView
    private lateinit var destLngTextView:TextView
    private lateinit var exchangeLangBtn:ImageButton
    private lateinit var clearLangBtn:ImageButton
    private lateinit var copyLangBtn:ImageButton
    private lateinit var cameraImageBtn:ImageView
    private lateinit var progressBar:ProgressBar

    var sourceLang:String = ""
    var targetLang:String = ""

    @SuppressLint("MissingInflatedId", "SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Log.e("-------------------", "onCreate: --------------------------------", )
        inputText = findViewById(R.id.inputText)
        translateButton = findViewById(R.id.translateButton)
        outputText = findViewById(R.id.outputText)
        sourceLngTextView = findViewById(R.id.sourceLngTextView)
        destLngTextView = findViewById(R.id.destLngTextView)
        exchangeLangBtn = findViewById(R.id.exchangeLangBtn)
        clearLangBtn = findViewById(R.id.clearLangBtn)
        copyLangBtn = findViewById(R.id.copyLangBtn)
        cameraImageBtn = findViewById(R.id.cameraImageBtn)
        progressBar = findViewById(R.id.progressBar)

//        preDownloadTranslationModel()
        setupTranslator(sourceLang, targetLang)

        exchangeLangBtn.setOnClickListener{
            if (sourceLang == TranslateLanguage.HINDI){
                sourceLang = TranslateLanguage.ENGLISH
                targetLang = TranslateLanguage.HINDI
                sourceLngTextView.text = "English"
                destLngTextView.text = "Hindi"
                inputText.setText("")
                outputText.text = ""
//                setupTranslator(sourceLang, targetLang)

            }else{
                sourceLang = TranslateLanguage.HINDI
                targetLang = TranslateLanguage.ENGLISH
                sourceLngTextView.text = "Hindi"
                destLngTextView.text = "English"
                inputText.setText("")
                outputText.text = ""
//                setupTranslator(sourceLang, targetLang)
            }
        }

        clearLangBtn.setOnClickListener {
            inputText.setText("")
            outputText.text = ""
        }


        copyLangBtn.setOnClickListener {
            val textToCopy = outputText.text.toString()
            if (textToCopy.isNotEmpty()) {
                copyToClipboard(textToCopy)
                Toast.makeText(this, "Copied to Clipboard!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Nothing to copy!", Toast.LENGTH_SHORT).show()
            }
        }



        // Button Click Event
        translateButton.setOnClickListener {
            val text = inputText.text.toString()
            if (text.isNotEmpty()) {
                if (sourceLngTextView.text == "Hindi"){
                    sourceLang = TranslateLanguage.HINDI
                    targetLang = TranslateLanguage.ENGLISH
//                    setupTranslator(sourceLang, targetLang)
                }
                else{
                    sourceLang = TranslateLanguage.ENGLISH
                    targetLang = TranslateLanguage.HINDI
//                    setupTranslator(sourceLang, targetLang)
                }

            }
        }
        
        // Camera Button Click Event
        cameraImageBtn.setOnClickListener{
            val scanIntent = Intent(this, ScannedTextActivity::class.java)
            startActivity(scanIntent)
        }

    }

    private fun setupTranslator(sourceLang: String, targetLang: String) {
        progressBar.visibility = View.VISIBLE
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(sourceLang)
            .setTargetLanguage(targetLang)
            .build()

        translator = Translation.getClient(options)

        val conditions = DownloadConditions.Builder().build()
        translator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                translateText(inputText.text.toString())
                progressBar.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                outputText.text = "Model download failed: ${e.localizedMessage}"
                Log.e("MLKitError", "Model download failed", e)
            }
    }

    private fun translateText(text: String) {
        translator.translate(text)
            .addOnSuccessListener { translatedText ->
                outputText.text = translatedText
            }
            .addOnFailureListener { e ->
                outputText.text = "Translation failed: ${e.localizedMessage}"
                Log.e("MLKitError", "Translation Error", e)
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        translator.close() // Free ML Kit resources
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Copied Text", text)
        clipboard.setPrimaryClip(clip)
    }

    private fun preDownloadTranslationModel() {
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.HINDI)
            .setTargetLanguage(TranslateLanguage.ENGLISH)
            .build()

        val preTranslator = Translation.getClient(options)
        val conditions = DownloadConditions.Builder().build()

        preTranslator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                Log.d("MLKit", "Translation model downloaded successfully.")
            }
            .addOnFailureListener { e ->
                Log.e("MLKitError", "Pre-download failed: ${e.localizedMessage}", e)
            }
    }

}
