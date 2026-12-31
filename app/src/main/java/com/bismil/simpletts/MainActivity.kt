
package com.bismil.simpletts

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.view.ViewGroup
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ready = false

    private lateinit var input: EditText
    private lateinit var status: TextView
    private lateinit var speedLabel: TextView
    private lateinit var pitchLabel: TextView

    private var speed = 1.0f
    private var pitch = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(20))
            setBackgroundColor(Color.rgb(15, 18, 28))
        }

        val heading = TextView(this).apply {
            text = "TEXT TO SPEECH"
            textSize = 25f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        page.addView(heading, matchWrap())

        // Creator Credit
        val creator = TextView(this).apply {
            text = "Created & Developed by BISMIL"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(12))
        }
        page.addView(creator, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Type something and let your phone speak."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val subParams = matchWrap().apply {
            topMargin = dp(8)
            bottomMargin = dp(20)
        }
        page.addView(subtitle, subParams)

        input = EditText(this).apply {
            hint = "Write your text here..."
            textSize = 17f
            gravity = Gravity.TOP or Gravity.START
            minLines = 5
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(Color.rgb(35, 40, 55))
        }
        page.addView(input, matchWrap())

        speedLabel = label("Speech speed: 1.0x")
        page.addView(speedLabel, topParams())

        page.addView(SeekBar(this).apply {
            max = 19
            progress = 9

            setOnSeekBarChangeListener(listener { value ->
                speed = 0.1f + value / 10f
                speedLabel.text = "Speech speed: %.1fx".format(speed)
            })
        }, matchWrap())

        pitchLabel = label("Voice pitch: 1.0x")
        page.addView(pitchLabel, topParams())

        page.addView(SeekBar(this).apply {
            max = 19
            progress = 9

            setOnSeekBarChangeListener(listener { value ->
                pitch = 0.1f + value / 10f
                pitchLabel.text = "Voice pitch: %.1fx".format(pitch)
            })
        }, matchWrap())

        val speak = Button(this).apply {
            text = "▶  SPEAK"

            setOnClickListener {
                val text = input.text.toString().trim()

                if (!ready) {
                    status.text = "Voice engine is still loading. Please wait."

                } else if (text.isEmpty()) {
                    input.error = "Please enter some text"

                } else {
                    tts?.setSpeechRate(speed)
                    tts?.setPitch(pitch)

                    val result = tts?.speak(
                        text,
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "simple_tts"
                    )

                    status.text =
                        if (result == TextToSpeech.SUCCESS)
                            "Speaking..."
                        else
                            "Could not start speech."
                }
            }
        }
        page.addView(speak, topParams())

        val stop = Button(this).apply {
            text = "■  STOP"

            setOnClickListener {
                tts?.stop()
                status.text = "Speech stopped."
            }
        }
        page.addView(stop, topParams())

        status = TextView(this).apply {
            text = "Preparing voice engine..."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        page.addView(status, topParams())

        setContentView(
            ScrollView(this).apply {
                addView(page)
            }
        )
    }

    override fun onInit(result: Int) {
        ready = result == TextToSpeech.SUCCESS

        runOnUiThread {
            status.text =
                if (ready)
                    "Ready. Your phone's installed voices will be used."
                else
                    "Text-to-speech engine unavailable. Check Android TTS settings."
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 15f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
    }

    private fun topParams() = matchWrap().apply {
        topMargin = dp(12)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int) =
        (value * resources.displayMetrics.density).toInt()

    private fun listener(
        onChange: (Int) -> Unit
    ): SeekBar.OnSeekBarChangeListener {

        return object : SeekBar.OnSeekBarChangeListener {

            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                onChange(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                // No action needed.
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                // No action needed.
            }
        }
    }
}
