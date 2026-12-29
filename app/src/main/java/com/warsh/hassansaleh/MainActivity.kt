package com.warsh.hassansaleh

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.request.ImageRequest

class MainActivity : AppCompatActivity() {
    private lateinit var player: ExoPlayer
    private lateinit var pageView: ImageView
    private var currentPage = 1

    private val surahStartPages = listOf(1, 2, 50, 77, 106, 128, 151, 177, 187, 208)
    private val surahNames = listOf("1. الفاتحة", "2. البقرة", "3. آل عمران", "4. النساء", "5. المائدة", "6. الأنعام", "7. الأعراف", "8. الأنفال", "9. التوبة", "10. يونس")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        pageView = findViewById(R.id.pageView)
        val spinner: Spinner = findViewById(R.id.surahSpinner)
        val btnPlay: Button = findViewById(R.id.btnPlay)
        val btnNext: Button = findViewById(R.id.btnNext)
        val btnPrev: Button = findViewById(R.id.btnPrev)

        player = ExoPlayer.Builder(this).build()
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, surahNames)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                currentPage = surahStartPages[pos]
                loadPage(currentPage)
                playSurah(pos + 1)
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        btnPlay.setOnClickListener {
            if (player.isPlaying) { player.pause(); btnPlay.text = "تشغيل" }
            else { player.play(); btnPlay.text = "إيقاف" }
        }
        btnNext.setOnClickListener { if (currentPage < 604) loadPage(++currentPage) }
        btnPrev.setOnClickListener { if (currentPage > 1) loadPage(--currentPage) }
    }

    private fun loadPage(page: Int) {
        val code = String.format("%03d", page)
        val url = "https://quran.ws"
        val loader = ImageLoader.Builder(this).components { add(SvgDecoder.Factory()) }.build()
        loader.enqueue(ImageRequest.Builder(this).data(url).target(pageView).build())
    }

    private fun playSurah(surahNum: Int) {
        val code = String.format("%03d", surahNum)
        val audioUrl = "https://archive.org"
        player.setMediaItem(MediaItem.fromUri(audioUrl))
        player.prepare()
    }

    override fun onDestroy() { super.onDestroy(); player.release() }
}
